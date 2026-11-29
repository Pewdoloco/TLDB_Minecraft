"""TASK-0005: pinned offline Spark reader, idle protocol and conservative A/B comparison.

Recording uses server_smoke.py --profile-idle and its existing guarded lifecycle.
python -I -B scripts/profile_report.py read path.sparkprofile
python -I -B scripts/profile_report.py compare a.json b.json
Only local files; this module never contacts a viewer/upload service.
"""
import argparse
from datetime import datetime, timezone
import hashlib
import json
import math
from pathlib import Path
import platform
import re
import shutil
import subprocess
import statistics
import time

ROOT = Path(__file__).resolve().parent.parent
SPARK_NAME = 'spark-1.10.124-neoforge.jar'
SPARK_SHA256 = '647e8a81afbe414dba1df4ba15fd06c5d32d4cb544e68828405e8e074c2e16db'
START = 'spark profiler start --force-java-sampler --interval 4 --thread ^Server.thread$ --regex'
STOP = 'spark profiler stop --save-to-file'


def sha(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


def write_json(path, value):
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + '\n', encoding='utf-8')


def hashes(path, pattern='*'):
    return {p.relative_to(path).as_posix(): sha(p) for p in sorted(path.rglob(pattern)) if p.is_file()}


def config_hashes(path):
    # Spark profiles/activity logs are observations, not input configuration.
    return {name: value for name, value in hashes_filtered_config(path)}


def hashes_filtered_config(path):
    for p in sorted(path.rglob('*')):
        name = p.relative_to(path).as_posix()
        if p.is_file() and (not name.startswith('spark/') or name == 'spark/config.json'):
            yield name, sha(p)


def pinned_jar(path):
    if not path.is_file() or sha(path) != SPARK_SHA256:
        raise ValueError('Expected pinned Spark 1.10.124; no download/update performed: ' + str(path))


def read_profile(path, java=None, jar=None):
    pack = json.loads((ROOT / 'modpack.json').read_text(encoding='utf-8'))
    java, jar = Path(java or pack['java']), Path(jar or ROOT / 'mods' / SPARK_NAME)
    pinned_jar(jar)
    if not path.is_file() or not 0 < path.stat().st_size < 128 * 1024 * 1024:
        raise ValueError('Missing/empty/oversized local profile')
    result = subprocess.run([str(java), '-Xmx512m', '--class-path', str(jar.resolve()),
                             str(ROOT / 'scripts/java/SparkSummary.java'), str(path.resolve())],
                            capture_output=True, text=True, encoding='utf-8', timeout=90)
    if result.returncode:
        raise ValueError('Offline Spark reader failed: ' + result.stderr[-3000:])
    return json.loads(result.stdout)


def git_provenance(root):
    def git(*args):
        return subprocess.check_output(['git', *args], cwd=root)
    tracked = git('diff', '--binary', 'HEAD')
    untracked = git('ls-files', '--others', '--exclude-standard', '-z').split(b'\0')
    files = {p.decode('utf-8'): sha(root / p.decode('utf-8')) for p in untracked if p and (root / p.decode('utf-8')).is_file()}
    return dict(commit=git('rev-parse', 'HEAD').decode().strip(), dirty=bool(git('status', '--porcelain')),
                tracked_diff_sha256=hashlib.sha256(tracked).hexdigest(), untracked_sha256=files)


def prepare(plan, pack, args, root=ROOT):
    pinned_jar(plan['server'] / 'mods' / SPARK_NAME)
    if args.no_watchdog:
        raise ValueError('Profiling retains the normal watchdog settings')
    if not (1 <= args.profile_repeats <= 10 and 1 <= args.profile_seconds <= 600 and 0 <= args.profile_warmup <= 600):
        raise ValueError('Profile repeats must be 1..10, seconds 1..600, warmup 0..600')
    java_version = subprocess.check_output([str(plan['java']), '-version'], stderr=subprocess.STDOUT).decode().strip()
    server = plan['server']
    config = config_hashes(server / 'config')
    return dict(schema=1, task='TASK-0005', test='TEST-0011',
                provenance=git_provenance(root), conditions=dict(
                    scenario='existing-dev-idle-no-players-v1', level=plan['target'].name,
                    server=str(server), minecraft=pack['minecraft'], neoforge=pack['loader_version'],
                    java_version=java_version, jvm_args=(server / 'user_jvm_args.txt').read_text(encoding='utf-8'),
                    mods=hashes(server / 'mods', '*.jar'), config=config,
                    datapacks=hashes(plan['target'] / 'datapacks'),
                    server_properties={**plan['values'], 'level-name': plan['target'].name},
                    world_initial_sha256=sha(plan['target'] / 'level.dat'),
                    system=platform.platform(), machine=platform.machine(),
                    scene=dict(players=0, location='spawn-loaded chunks; no camera/player',
                               client_load=args.profile_client_load,
                               background_load=args.profile_background_load,
                               terrain='existing dev world; no intentional new chunk generation'),
                    protocol=dict(start=START, stop=STOP, warmup_seconds=args.profile_warmup,
                                  seconds=args.profile_seconds, sampling_interval_ms=4)),
                config_before_sha256=config, records=[], notes=[
                    'Idle infrastructure baseline; not a battle, shader, GPU or FPS benchmark.',
                    'World clock/weather/entities are observed, not frozen; changing populations invalidate comparison.',
                    'MSPT/TPS last_1m are Spark rolling statistics at export, not percentiles of the whole capture.',
                    'Temperature and unrelated background work are not instrumented; declarations are not measurements.'])


def query(console, command, expected, timeout=30):
    offset = len(console.lines)
    console.send(command)
    result = console.wait(offset, expected, timeout)
    if any(re.search(r'Expected flag|Unknown or incomplete|Incorrect argument|An error occurred|Error whilst', line)
           for line in console.lines[offset:]):
        raise ValueError('Spark command rejected: ' + command)
    return result


def idle_wait(console, seconds, label):
    end = time.monotonic() + seconds
    while True:
        remaining = end - time.monotonic()
        if remaining <= 0: return
        if console.proc.poll() is not None: raise ValueError('Owned server exited during ' + label)
        print('PROFILE ' + label + f'; remaining={math.ceil(remaining)}s', flush=True)
        time.sleep(min(30, remaining))


def capture(console, plan, args, output, manifest):
    # Native start cancels a background sampler without exporting it; stop --save-to-file
    # exports locally then restarts background mode. No config or gameplay command changes.
    start_offset = len(console.lines)
    query(console, 'list', r'There are 0 of a max of .* players online')
    query(console, 'spark profiler info', r'profiler|Profiler')
    manifest['world_observations'] = {cmd: query(console, cmd, expected) for cmd, expected in (
        ('seed', r'Seed: \['), ('time query daytime', r'The time is'),
        ('gamerule doDaylightCycle', r'doDaylightCycle'), ('gamerule doWeatherCycle', r'doWeatherCycle'))}
    idle_wait(console, args.profile_warmup, 'warmup')
    directory = plan['server'] / 'config/spark'
    for n in range(1, args.profile_repeats + 1):
        query(console, 'list', r'There are 0 of a max of .* players online')
        before = set(directory.glob('*.sparkprofile'))
        try:
            query(console, START, r'Profiler is now running!')
            idle_wait(console, args.profile_seconds, f'record-{n}')
            offset = len(console.lines)
            console.send(STOP)
            console.wait(offset, r'Profiler stopped & save complete!', 90)
            console.wait(offset, r'Data has been written to:', 30)
            console.wait(offset, r'Restarted the background profiler', 30)
            created = set(directory.glob('*.sparkprofile')) - before
            if len(created) != 1: raise ValueError('Expected exactly one new local profile')
            source = created.pop()
            target = output / f'profile-{n:02}.sparkprofile'
            shutil.copyfile(source, target)
            manifest['records'].append(dict(profile=target.name, sha256=sha(target), recorded_at=datetime.now(timezone.utc).isoformat()))
            query(console, 'list', r'There are 0 of a max of .* players online')
            if any(re.search(r'joined the game|logged in with entity id|lost connection:', line)
                   for line in console.lines[start_offset:]):
                raise ValueError('Player connection during an idle-only session')
            print('PROFILE SAVED:', target, flush=True)
        except BaseException:
            # Never a plain stop: abnormal termination discards any active measurement.
            try: console.send('spark profiler cancel')
            except OSError: pass  # Preserve original failure when the owned JVM already exited.
            raise
    query(console, 'spark tps', r'CPU usage from last 10s, 1m, 15m:')


def finish(manifest, plan, output):
    # Call only after the owned JVM stopped: offline Java parsing cannot skew a capture.
    manifest['config_unchanged'] = manifest['config_before_sha256'] == config_hashes(plan['server'] / 'config')
    if not manifest['config_unchanged']: raise ValueError('Runtime configuration changed during profiling')
    for n, record in enumerate(manifest['records'], 1):
        record['metrics'] = read_profile(output / record['profile'], plan['java'], plan['server'] / 'mods' / SPARK_NAME)
        m = record['metrics']
        if m['engine'] != 'JAVA' or m['mode'] != 'EXECUTION' or [t['name'] for t in m['threads']] != ['Server thread']:
            raise ValueError('Expected Java execution samples of Server thread')
    for n, record in enumerate(manifest['records'], 1):
        document = dict(schema=1, task='TASK-0005', conditions=manifest['conditions'],
                        provenance=manifest['provenance'], success=True, **record)
        write_json(output / f'profile-{n:02}.json', document)
    write_json(output / 'profile-session.json', manifest)


def flatten(value, prefix=''):
    if isinstance(value, dict):
        return {k: v for name, child in value.items() for k, v in flatten(child, prefix + '/' + name).items()}
    return {prefix: value}


def comparison(a, b, allowed=()):
    if not a.get('success') or not b.get('success'): raise ValueError('Only successful captures may be compared')
    if not a.get('conditions') or not b.get('conditions'): raise ValueError('Conditions are required')
    left, right = flatten(a['conditions']), flatten(b['conditions'])
    changed = {k: [left.get(k), right.get(k)] for k in left.keys() | right.keys() if left.get(k) != right.get(k)}
    if any(k not in changed for k in allowed): raise ValueError('Allowed difference must name an actual exact condition path')
    blockers = sorted(k for k in changed if k not in allowed)
    for run in (a, b):
        scene = run['conditions'].get('scene', {})
        if any(str(scene.get(k, 'unknown')).startswith('unknown') for k in ('client_load', 'background_load')):
            blockers.append('client/background load not declared')
    samplers = [(r['metrics'].get('engine'), r['metrics'].get('mode'), r['metrics'].get('interval_raw')) for r in (a, b)]
    if samplers[0] != samplers[1]: blockers.append('sampler engine/mode/interval differ')
    for run in (a, b):
        m = run['metrics']
        if m.get('duration_ms', 0) < 60000: blockers.append('recording shorter than Spark last_1m window')
        if m.get('players') != 0 or any(w.get('players') != 0 for w in m['windows']): blockers.append('nonzero/unknown player load')
        if not m.get('mspt_last_1m') or not m.get('tps_last_1m'): blockers.append('missing MSPT/TPS')
    populations = [sorted({(w['entities'], w['chunks'], w['tile_entities']) for w in r['metrics']['windows']}) for r in (a, b)]
    if not populations[0] or populations[0] != populations[1] or len(populations[0]) != 1:
        blockers.append('loaded world population/chunks differ or drift')
    deltas = {}
    if not blockers:
        for key in ('mean', 'p50', 'p95', 'max'):
            v1, v2 = (r['metrics']['mspt_last_1m'][key] for r in (a, b))
            if not all(isinstance(v, (float, int)) and math.isfinite(v) for v in (v1, v2)):
                raise ValueError('Invalid finite MSPT metric')
            deltas[key] = dict(before=v1, after=v2, delta_ms=v2-v1, percent=(v2/v1-1)*100 if v1 else None)
    return dict(schema=1, comparable=not blockers, blockers=sorted(set(blockers)), changed_conditions=changed,
                explicitly_allowed=list(allowed), mspt_last_1m=deltas,
                verdict='descriptive only; no regression threshold approved',
                provenance_changed=a.get('provenance') != b.get('provenance'))


def load_capture(path):
    record = json.loads(path.read_text(encoding='utf-8'))
    name = record.get('profile', '')
    if not name or Path(name).name != name:
        raise ValueError('Expected a profile filename beside its capture manifest')
    artifact = (path.parent / name).resolve()
    if artifact.parent != path.parent.resolve() or sha(artifact) != record.get('sha256'):
        raise ValueError('Profile artifact hash/path does not match manifest')
    return record


def summarize_session(path):
    session = json.loads(path.read_text(encoding='utf-8'))
    if not session.get('success') or not session.get('config_unchanged'):
        raise ValueError('Session incomplete or configuration changed')
    records = [load_capture(path.parent / ('profile-' + f'{i:02}' + '.json'))
               for i in range(1, len(session['records']) + 1)]
    if len(records) < 2: raise ValueError('At least two successful records required')
    comparisons = [comparison(records[0], record) for record in records[1:]]
    comparable = all(c['comparable'] for c in comparisons)
    aggregate = {}
    if comparable:
        for key in ('mean', 'p50', 'p95', 'max'):
            values = [r['metrics']['mspt_last_1m'][key] for r in records]
            aggregate[key] = dict(median_of_run_values=statistics.median(values), min=min(values), max=max(values))
    return dict(schema=1, records=len(records), comparable=comparable, comparisons=comparisons,
                mspt_last_1m_across_runs=aggregate,
                note='A/A repeatability of idle captures; median of run p95 values is not overall p95 or an optimization verdict')


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__)
    sub = ap.add_subparsers(dest='mode', required=True)
    read = sub.add_parser('read'); read.add_argument('profile', type=Path); read.add_argument('--output', type=Path)
    compare = sub.add_parser('compare'); compare.add_argument('before', type=Path); compare.add_argument('after', type=Path)
    compare.add_argument('--allow-change', action='append', default=[], help='exact /condition/path, recorded in result')
    compare.add_argument('--output', type=Path)
    session = sub.add_parser('session'); session.add_argument('manifest', type=Path); session.add_argument('--output', type=Path)
    args = ap.parse_args(argv)
    try:
        if args.mode == 'read': result = read_profile(args.profile)
        elif args.mode == 'session': result = summarize_session(args.manifest)
        else: result = comparison(load_capture(args.before), load_capture(args.after), args.allow_change)
        if args.output: write_json(args.output, result)
        else: print(json.dumps(result, ensure_ascii=False, indent=2, allow_nan=False))
        return 0 if result.get('comparable', True) else 2
    except (OSError, ValueError, KeyError, subprocess.SubprocessError) as ex:
        print('PROFILE REFUSED:', ex); return 1


if __name__ == '__main__':
    import sys
    sys.stdout.reconfigure(encoding='utf-8')
    raise SystemExit(main())
