"""TASK-0004: safe smoke/regression runner for an EXISTING dev world.

python -I -B scripts/server_smoke.py --suite --dry-run
python -I -B scripts/server_smoke.py --suite

Never creates worlds, copies datapacks, stops someone else's server, or uploads reports.
Legacy --cmd/--expect/--after-cmd/--interactive remain available in a dev world.
"""
import argparse
import base64
from contextlib import contextmanager
from datetime import datetime, timezone
import hashlib
import importlib.util
import json
import os
from pathlib import Path
import re
import socket
import subprocess
import sys
import tempfile
import threading
import time

ROOT = Path(__file__).resolve().parent.parent
CASES = (
    ('TEST-0004', 'bard', 'tldb dev bard_verify', r'\bBARD COMPLETE\b'),
    ('TEST-0016', 'combat', 'tldb dev combat_verify', r'\bCOMBAT COMPLETE\b'),
    ('TEST-0007', 'attributes', 'tldb dev attributes_verify', r'ATTRIBUTES AUDIT COMPLETE cases=\d+ failures=0\b'),
    ('TEST-0005', 'diving', 'tldb dev diving_verify', r'DIVING COMPLETE comparisons=\d+ failures=0\b'),
    ('TEST-0006', 'underwater_light', 'tldb dev underwater_light_verify', r'UNDERWATER LIGHT COMPLETE cases=\d+ failures=0\b'),
    ('TEST-0008', 'realm', 'tldb dev realm_verify', r'REALM COMPLETE tags=17 trials=\d+ failures=0 world-writes=0\b'),
)
FAIL = re.compile(r'\[TLDB CHECK\] FAIL|\b(?:BARD|COMBAT|DIVING|UNDERWATER LIGHT|REALM) FAIL(?:ED)?\b|\bfailures=[1-9]\d*\b|Unknown or incomplete command|Incorrect argument')


class SmokeError(RuntimeError):
    pass


def digest(data):
    return hashlib.sha256(data).hexdigest()


def properties(data):
    return {m[1]: m[2].rstrip('\r') for m in re.finditer(r'^([^#!\s][^=\r\n]*)=(.*)$', data.decode('utf-8-sig'), re.M)}


def change_properties(data, values):
    text = data.decode('utf-8-sig')
    for key, value in values.items():
        text, count = re.subn(r'^' + re.escape(key) + r'=[^\r\n]*', lambda _: key + '=' + value, text, flags=re.M)
        if count != 1:
            raise SmokeError('Missing or duplicate server property: ' + key)
    return (b'\xef\xbb\xbf' if data.startswith(b'\xef\xbb\xbf') else b'') + text.encode('utf-8')


def atomic_write(path, data):
    with tempfile.NamedTemporaryFile(dir=path.parent, prefix='.' + path.name + '-', delete=False) as f:
        temp = Path(f.name)
        f.write(data)
    try:
        os.replace(temp, path)
    finally:
        temp.unlink(missing_ok=True)


@contextmanager
def file_lock(path, create=False):
    try:
        handle = path.open('a+b' if create else 'r+b')
    except OSError as ex:
        raise SmokeError('Cannot inspect lock: ' + str(path)) from ex
    held = False
    try:
        handle.seek(0)
        if os.name == 'nt':
            import msvcrt
            msvcrt.locking(handle.fileno(), msvcrt.LK_NBLCK, 1)
        else:
            import fcntl
            fcntl.lockf(handle, fcntl.LOCK_EX | fcntl.LOCK_NB, 1)
        held = True
    except OSError as ex:
        handle.close()
        raise SmokeError('Server/world is locked: ' + str(path)) from ex
    try:
        yield
    finally:
        if held:
            handle.seek(0)
            if os.name == 'nt':
                import msvcrt
                msvcrt.locking(handle.fileno(), msvcrt.LK_UNLCK, 1)
            else:
                import fcntl
                fcntl.lockf(handle, fcntl.LOCK_UN, 1)
        handle.close()


def port_free(port):
    # Probe both local wildcard families; never send data to a server.
    for family, address in ((socket.AF_INET, '0.0.0.0'), (socket.AF_INET6, '::')):
        try:
            with socket.socket(family, socket.SOCK_STREAM) as probe:
                if hasattr(socket, 'SO_EXCLUSIVEADDRUSE'):
                    probe.setsockopt(socket.SOL_SOCKET, socket.SO_EXCLUSIVEADDRUSE, 1)
                if family == socket.AF_INET6:
                    probe.setsockopt(socket.IPPROTO_IPV6, socket.IPV6_V6ONLY, 1)
                probe.bind((address, port))
        except OSError as ex:
            if family == socket.AF_INET6 and ex.errno in {47, 97, 10047, 10049}:
                continue
            raise SmokeError(f'Port {port} unavailable; server not started') from ex


def world_path(server, name):
    if not name or name in {'.', '..'} or re.search(r'[\x00-\x1f<>:"/\\|?*]', name) or name.endswith(('.', ' ')):
        raise SmokeError('World must be one plain directory name')
    path = (server / name).resolve()
    if path.parent != server or not (path / 'level.dat').is_file():
        raise SmokeError('Existing local world required: ' + name)
    return path


def tree_hash(path):
    return {p.relative_to(path).as_posix(): digest(p.read_bytes()) for p in path.rglob('*') if p.is_file()}


def inventory(path):
    return {p.relative_to(path).as_posix(): [p.stat().st_size, p.stat().st_mtime_ns]
            for p in path.rglob('*') if p.is_file()}


def preflight(server, level, pack, suite=False, root=ROOT):
    server = server.resolve()
    if (server / '.tldb-smoke-recovery.json').exists():
        raise SmokeError('Unfinished previous run: inspect .tldb-smoke-recovery.json before proceeding')
    raw = (server / 'server.properties').read_bytes()
    values = {k: v.rstrip('\r') for k, v in properties(raw).items()}
    main = world_path(server, values.get('level-name', 'world'))
    target = world_path(server, level)
    if target == main or level.casefold() == 'world':
        raise SmokeError('Refusing primary world; choose existing smoke_skel')
    for world in (main, target):
        with file_lock(world / 'session.lock'):
            pass
    port_free(int(values.get('server-port', '25565')))
    for name in ('tldb_core', 'tldb_testkit'):
        a, b = main / 'datapacks' / name, target / 'datapacks' / name
        if not (b / 'pack.mcmeta').is_file():
            raise SmokeError('Missing dev datapack: ' + name)
        if suite and (not a.is_dir() or tree_hash(a) != tree_hash(b)):
            raise SmokeError('Dev/main datapacks differ: ' + name + '; no automatic copying performed')
    java = Path(pack['java'])
    argfile = server / 'libraries/net/neoforged/neoforge' / pack['loader_version'] / 'win_args.txt'
    for file in (java, argfile, server / 'user_jvm_args.txt'):
        if not file.is_file():
            raise SmokeError('Missing runtime file: ' + str(file))
    if suite:
        if not pack.get('dev'):
            raise SmokeError('Regression suite requires dev=true')
        if values.get('difficulty') in {'peaceful', '0'}:
            raise SmokeError('Combat suite needs non-peaceful difficulty; no setting changed')
        own = list((root / 'mods_local').glob('tldb_fixes-*.jar'))
        if len(own) != 1 or not (server / 'mods' / own[0].name).is_file():
            raise SmokeError('Exactly one source fixes JAR and matching installed JAR required')
        if digest(own[0].read_bytes()) != digest((server / 'mods' / own[0].name).read_bytes()):
            raise SmokeError('Installed fixes JAR differs from source; no deployment performed')
    return dict(server=server, main=main, target=target, original=raw, values=values,
                java=java, argfile=argfile)


@contextmanager
def configured(plan, output, no_watchdog=False):
    server = plan['server']
    journal = server / '.tldb-smoke-recovery.json'
    with file_lock(server / '.tldb-smoke.lock', create=True):
        # Preflight was read-only. Detect edits/races before first settings write.
        if (server / 'server.properties').read_bytes() != plan['original'] or journal.exists():
            raise SmokeError('Settings changed since preflight')
        for world in (plan['main'], plan['target']):
            with file_lock(world / 'session.lock'):
                pass
        port_free(int(plan['values'].get('server-port', '25565')))
        changes = {'level-name': plan['target'].name}
        if no_watchdog:
            changes['max-tick-time'] = '-1'
        patched = change_properties(plan['original'], changes)
        plan['patched'] = patched
        record = dict(pid=os.getpid(), original_b64=base64.b64encode(plan['original']).decode(),
                      patched_sha256=digest(patched), log_directory=str(output))
        # Crash before/after patch remains recoverable; never silently reuse a journal.
        atomic_write(journal, json.dumps(record, indent=2).encode())
        try:
            atomic_write(server / 'server.properties', patched)
            yield
        finally:
            if not plan.get('restore_allowed', True):
                raise SmokeError('Owned server still alive; settings/journal retained for recovery')
            current = (server / 'server.properties').read_bytes()
            if current not in (patched, plan['original'], plan.get('accepted_properties')):
                raise SmokeError('Settings edited externally; recovery journal retained, not overwritten')
            if current != plan['original']:
                atomic_write(server / 'server.properties', plan['original'])
            journal.unlink()


def capture_properties(plan):
    """Minecraft stores Properties on startup (date/order/line endings can change)."""
    current = (plan['server'] / 'server.properties').read_bytes()
    if properties(current) != properties(plan['patched']):
        raise SmokeError('Server properties values changed unexpectedly; journal retained')
    plan['accepted_properties'] = current


def recover(server):
    """Explicit recovery only when journal hash, values, port and world locks agree."""
    server = server.resolve()
    journal = server / '.tldb-smoke-recovery.json'
    with file_lock(server / '.tldb-smoke.lock', create=True):
        record = json.loads(journal.read_text(encoding='utf-8'))
        original = base64.b64decode(record['original_b64'], validate=True)
        current = (server / 'server.properties').read_bytes()
        values = {k: v.rstrip('\r') for k,v in properties(current).items()}
        target = world_path(server, values.get('level-name', ''))
        main = world_path(server, properties(original).get('level-name', '').rstrip('\r'))
        if main == target or target.name.casefold() == 'world':
            raise SmokeError('Recovery world names do not match a dev switch')
        candidates = [change_properties(original, {'level-name': target.name}),
                      change_properties(original, {'level-name': target.name, 'max-tick-time': '-1'})]
        expected = next((b for b in candidates if digest(b) == record['patched_sha256']), None)
        if expected is None or properties(current) != properties(expected):
            raise SmokeError('Recovery values differ from journal; manual review required')
        port_free(int(values.get('server-port', '25565')))
        for world in (main, target):
            with file_lock(world / 'session.lock'): pass
        # Keep the exact pre-recovery file locally; never overwrite an unrelated path.
        atomic_write(server / '.tldb-smoke-properties-before-recovery', current)
        atomic_write(server / 'server.properties', original)
        journal.unlink()
    print('RECOVERY OK: original server.properties restored; no server started', flush=True)


class Console:
    def __init__(self, proc):
        self.proc, self.lines = proc, []
        self.condition = threading.Condition()
        self.thread = threading.Thread(target=self.read, daemon=True)
        self.thread.start()

    def read(self):
        try:
            for line in self.proc.stdout:
                with self.condition:
                    self.lines.append(line.rstrip('\n'))
                    self.condition.notify_all()
        finally:
            with self.condition:
                self.condition.notify_all()

    def send(self, command):
        self.proc.stdin.write(command + '\n')
        self.proc.stdin.flush()

    def wait(self, start, expression, timeout):
        deadline = time.monotonic() + timeout
        while True:
            with self.condition:
                for line in self.lines[start:]:
                    if FAIL.search(line):
                        raise SmokeError('Native check failed: ' + line[:300])
                for line in self.lines[start:]:
                    if re.search(expression, line):
                        return line
                if self.proc.poll() is not None:
                    raise SmokeError('Server exited before expected result: ' + expression)
                remaining = deadline - time.monotonic()
                if remaining <= 0:
                    raise SmokeError('Timeout waiting for: ' + expression)
                self.condition.wait(min(.2, remaining))


def stop_owned(proc, shutdown_timeout):
    forced = False
    if proc.poll() is None:
        try:
            proc.stdin.write('stop\n')
            proc.stdin.flush()
        except (BrokenPipeError, OSError):
            pass
        try:
            proc.wait(timeout=shutdown_timeout)
        except subprocess.TimeoutExpired:
            forced = True
            proc.kill()  # Only this Popen child, never discovered external Java processes.
            proc.wait(timeout=10)
    return forced


def parser():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--suite', action='store_true')
    ap.add_argument('--profile-idle', action='store_true', help='TASK-0005: local Spark idle captures, no uploads')
    ap.add_argument('--profile-seconds', type=float, default=120)
    ap.add_argument('--profile-warmup', type=float, default=120)
    ap.add_argument('--profile-repeats', type=int, default=3)
    ap.add_argument('--profile-client-load', default='unknown; comparisons require an explicit declaration')
    ap.add_argument('--profile-background-load', default='unknown; comparisons require an explicit declaration')
    ap.add_argument('--dry-run', action='store_true')
    ap.add_argument('--recover', action='store_true', help='explicit guarded recovery of a stopped previous run')
    ap.add_argument('--level', default='smoke_skel')
    ap.add_argument('--server', type=Path)
    ap.add_argument('--log', type=Path)
    ap.add_argument('--timeout', type=float, default=600)
    ap.add_argument('--expect-timeout', type=float, default=90)
    ap.add_argument('--shutdown-timeout', type=float, default=90)
    ap.add_argument('--wait', type=float, default=5)
    ap.add_argument('--cmd', action='append', default=[])
    ap.add_argument('--expect', action='append', default=[])
    ap.add_argument('--after-cmd', action='append', default=[])
    ap.add_argument('--no-watchdog', action='store_true')
    ap.add_argument('--interactive', action='store_true')
    ap.add_argument('--seed', help='legacy option; new worlds are no longer created')
    return ap


def run(args, root=ROOT, pack=None, launch=subprocess.Popen):
    pack = pack or json.loads((root / 'modpack.json').read_text(encoding='utf-8'))
    if args.seed is not None:
        raise SmokeError('Seed changes/new worlds require a separate approved generation test')
    if args.suite and (args.cmd or args.expect or args.after_cmd or args.interactive):
        raise SmokeError('Use suite OR legacy custom commands, not both')
    if args.profile_idle and (args.suite or args.cmd or args.expect or args.after_cmd or args.interactive or args.recover):
        raise SmokeError('Use profile-idle separately from suite/custom commands/recovery')
    if args.recover and (args.suite or args.dry_run or args.cmd or args.expect or args.after_cmd or args.interactive):
        raise SmokeError('Use recovery separately; it does not run tests or preflight')
    if args.interactive and not sys.stdin.isatty():
        raise SmokeError('--interactive requires a terminal')
    if min(args.timeout, args.expect_timeout, args.shutdown_timeout) <= 0 or args.wait < 0:
        raise SmokeError('Timeouts must be positive, wait non-negative')
    server = (args.server or root / pack['paths']['server']).resolve()
    if args.recover:
        recover(server)
        return {'success': True, 'recovered': True}
    plan = preflight(server, args.level, pack, args.suite or args.profile_idle, root)
    profile = None
    if args.profile_idle:
        spec = importlib.util.spec_from_file_location('profile_report', Path(__file__).with_name('profile_report.py'))
        profile_report = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(profile_report)
        try:
            profile = profile_report.prepare(plan, pack, args, root)
        except (ValueError, OSError, subprocess.SubprocessError) as ex:
            raise SmokeError(str(ex)) from ex
    if args.dry_run:
        print('PREFLIGHT OK:', plan['target'], '; no files/settings changed', flush=True)
        return {'success': True, 'dry_run': True}
    run_id = datetime.now(timezone.utc).strftime('%Y%m%dT%H%M%S.%fZ')
    log = (args.log or root / 'scratch/qa' / run_id / 'server.log').resolve()
    if args.profile_idle and (log.exists() or (log.parent / 'profile-session.json').exists()):
        raise SmokeError('Profiling output already exists; choose a fresh report directory')
    log.parent.mkdir(parents=True, exist_ok=True)
    report_path = log.with_suffix('.json')
    report = dict(task='TASK-0005' if args.profile_idle else 'TASK-0004', run_id=run_id, success=False, cases=[], errors=[],
                  level=plan['target'].name, server=str(server), properties_before=digest(plan['original']),
                  minecraft=pack['minecraft'], loader=pack['loader_version'], java=str(plan['java']),
                  source_dirty=bool(subprocess.check_output(['git', 'status', '--porcelain'], cwd=root)),
                  mod_sha256={p.name: digest(p.read_bytes()) for p in (server / 'mods').glob('*.jar')})
    # Only metadata is read from the primary world, which never opens in our JVM.
    before = inventory(plan['main'])
    console = proc = None
    started = False
    atomic_write(log.parent / 'server.properties.before', plan['original'])
    try:
        with configured(plan, log.parent, args.no_watchdog):
            try:
                proc = launch([str(plan['java']), '@user_jvm_args.txt', '@' + str(plan['argfile']), 'nogui'],
                              cwd=server, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                              text=True, encoding='utf-8', errors='replace', bufsize=1)
                console = Console(proc)
                console.wait(0, r'Done \([\d.,]+s\)!', args.timeout)
                started = True
                capture_properties(plan)
                print('SERVER READY; dev world=' + plan['target'].name, flush=True)
                if args.profile_idle:
                    try:
                        profile_report.capture(console, plan, args, log.parent, profile)
                    except (ValueError, subprocess.SubprocessError) as ex:
                        raise SmokeError(str(ex)) from ex
                elif args.suite:
                    for identifier, name, command, expect in CASES:
                        entry = dict(id=identifier, name=name, status='running', command=command)
                        report['cases'].append(entry)
                        offset, t0 = len(console.lines), time.monotonic()
                        try:
                            console.send(command)
                            result = console.wait(offset, expect, args.expect_timeout)
                            entry.update(status='pass', result=result, seconds=round(time.monotonic() - t0, 3))
                            print(identifier + ' ' + name + ': PASS ' + result.split(']:')[-1], flush=True)
                        except (SmokeError, OSError) as ex:
                            entry.update(status='fail', error=str(ex))
                            raise
                else:
                    offset = len(console.lines)
                    for command in args.cmd:
                        console.send(command)
                        time.sleep(args.wait)
                    for expect in args.expect:
                        console.wait(offset, re.escape(expect), args.expect_timeout)
                    if args.interactive:
                        for command in sys.stdin:
                            console.send(command.rstrip('\n'))
                            if command.strip() == 'stop': break
            finally:
                if proc is not None:
                    # Cleanup is attempted on both success and failure, before owned shutdown.
                    if console and started and proc.poll() is None:
                        for command in args.after_cmd:
                            try: console.send(command)
                            except OSError: break
                        if args.after_cmd: time.sleep(args.wait)
                    try:
                        report['forced_shutdown'] = stop_owned(proc, args.shutdown_timeout)
                        report['exit_code'] = proc.returncode
                        if not started and 'accepted_properties' not in plan:
                            capture_properties(plan)
                        if console:
                            console.thread.join(timeout=5)
                            if console.thread.is_alive():
                                raise SmokeError('Console reader did not drain')
                    finally:
                        plan['restore_allowed'] = proc.poll() is not None
                        for stream in (proc.stdin, proc.stdout):
                            if stream: stream.close()
    except (SmokeError, OSError, subprocess.SubprocessError, KeyboardInterrupt) as ex:
        report['errors'].append(str(ex) or type(ex).__name__)
    finally:
        lines = console.lines if console else []
        report['started'] = started
        report['properties_restored'] = (server / 'server.properties').read_bytes() == plan['original']
        report['primary_world_unchanged'] = before == inventory(plan['main'])
        report['diagnostics'] = [l for l in lines if re.search(r'/(?:WARN|ERROR|FATAL)\]|Exception|Caused by', l)]
        if any(FAIL.search(l) for l in lines): report['errors'].append('Native failure in log')
        if any(re.search(r'/(?:ERROR|FATAL)\]', l) for l in lines): report['errors'].append('Server emitted ERROR/FATAL; see local log')
        if report.get('forced_shutdown'): report['errors'].append('Forced shutdown after timeout')
        if not report['properties_restored'] or not report['primary_world_unchanged']:
            report['errors'].append('Preservation check failed')
        if report.get('exit_code') != 0: report['errors'].append('Nonzero/missing server exit code')
        if profile is not None:
            try:
                profile['success'] = not report['errors']
                if not report['errors']:
                    profile_report.finish(profile, plan, log.parent)
                else:
                    profile_report.write_json(log.parent / 'profile-session.json', profile)
                if len(profile['records']) != args.profile_repeats:
                    report['errors'].append('Incomplete profile captures')
            except (ValueError, OSError, subprocess.SubprocessError) as ex:
                report['errors'].append(str(ex))
                profile['success'] = False
                profile_report.write_json(log.parent / 'profile-session.json', profile)
        completed = not args.suite or len(report['cases']) == len(CASES) and all(c['status']=='pass' for c in report['cases'])
        report['success'] = started and completed and not report['errors']
        if args.suite:
            seen = {c['id'] for c in report['cases']}
            report['cases'] += [dict(id=i, name=n, status='skipped') for i,n,_,_ in CASES if i not in seen]
        log.write_text('\n'.join(lines) + '\n', encoding='utf-8')
        atomic_write(report_path, json.dumps(report, ensure_ascii=False, indent=2).encode('utf-8'))
        print('REPORT:', report_path, '; success=' + str(report['success']), flush=True)
    return report


def main(argv=None):
    try:
        return 0 if run(parser().parse_args(argv))['success'] else 1
    except (SmokeError, OSError, ValueError, KeyError, subprocess.SubprocessError) as ex:
        print('SMOKE REFUSED:', ex, flush=True)
        return 1


if __name__ == '__main__':
    sys.stdout.reconfigure(encoding='utf-8')
    raise SystemExit(main())
