"""TASK-0004: runner safety tests on tiny fixtures and owned Python children, no Minecraft."""
import base64
from contextlib import redirect_stdout
import importlib.util
import io
import json
from pathlib import Path
import socket
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parent.parent
spec = importlib.util.spec_from_file_location('server_smoke', Path(__file__).with_name('server_smoke.py'))
smoke = importlib.util.module_from_spec(spec)
spec.loader.exec_module(smoke)


class SmokeTests(unittest.TestCase):
    def setUp(self):
        parent = ROOT / 'scratch/qa-temp'
        parent.mkdir(parents=True, exist_ok=True)
        self.temp = tempfile.TemporaryDirectory(prefix='tldb-smoke-', dir=parent)
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name).resolve()
        self.assertTrue(self.root.is_relative_to(parent.resolve()))
        subprocess.run(['git', 'init', '-q', str(self.root)], check=True, capture_output=True)
        self.server = self.root / 'server'
        for name in ('world', 'smoke_skel'):
            w = self.server / name
            w.mkdir(parents=True)
            (w / 'level.dat').write_bytes(b'tiny fixture, not a Minecraft save')
            (w / 'session.lock').write_bytes(b'\x00\x00\x00')
            for name in ('tldb_core', 'tldb_testkit'):
                pack = w / 'datapacks' / name
                pack.mkdir(parents=True)
                (pack / 'pack.mcmeta').write_text('{}')
        with socket.socket() as probe:
            probe.bind(('127.0.0.1', 0))
            self.port = probe.getsockname()[1]
        self.original = ('# preserved\r\nlevel-name=world\r\nmax-tick-time=60000\r\n'
                         f'server-port={self.port}\r\ndifficulty=hard\r\n').encode()
        (self.server / 'server.properties').write_bytes(self.original)
        (self.server / 'user_jvm_args.txt').write_text('')
        args = self.server / 'libraries/net/neoforged/neoforge/21.1.259/win_args.txt'
        args.parent.mkdir(parents=True)
        args.write_text('')
        for folder in (self.root / 'mods_local', self.server / 'mods'):
            folder.mkdir()
            (folder / 'tldb_fixes-fixture.jar').write_bytes(b'not a real jar')
        self.pack = dict(java=sys.executable, minecraft='1.21.1', loader_version='21.1.259',
                         paths=dict(server='server'), dev=True)
        self.log = self.root / 'reports/run.log'
        self.options = smoke.parser().parse_args(['--suite', '--expect-timeout', '.5', '--timeout', '2',
                                                  '--shutdown-timeout', '1', '--wait', '0', '--log', str(self.log)])
        self.mode = {}
        self.stub = self.server / 'fixture_server.py'
        self.stub.write_text('''import sys,json
from pathlib import Path
mode=json.loads(Path('mode.json').read_text())
if mode.get('normalize'):
 p=Path('server.properties'); data=p.read_text();p.write_text('# native date changed\\n'+'\\n'.join(reversed([l for l in data.splitlines() if not l.startswith('#')])))
if not mode.get('no_ready'): print('[Server thread/INFO]: Done (0.01s)!',flush=True)
for command in sys.stdin:
 command=command.strip()
 if command=='stop':
  if mode.get('ignore_stop'): continue
  if mode.get('late_fail'): print('[TLDB CHECK] COMBAT FAILED',flush=True)
  if mode.get('late_error'): print('[main/ERROR] fixture startup diagnostic',flush=True)
  break
 if mode.get('missing'): continue
 if mode.get('fail'):
  print('BARD FAIL: deliberate fixture failure',flush=True);continue
 results={'bard_verify':'BARD COMPLETE','combat_verify':'COMBAT COMPLETE',
 'attributes_verify':'ATTRIBUTES AUDIT COMPLETE cases=87 failures=0 wounded_initial=4',
 'diving_verify':'DIVING COMPLETE comparisons=9 failures=0',
 'underwater_light_verify':'UNDERWATER LIGHT COMPLETE cases=57 failures=0',
 'realm_verify':'REALM COMPLETE tags=17 trials=2880 failures=0 world-writes=0'}
 if command.split()[-1] in results: print(results[command.split()[-1]],flush=True)
''', encoding='utf-8')

    def launch(self, ignored, **kwargs):
        (self.server / 'mode.json').write_text(json.dumps(self.mode))
        return subprocess.Popen([sys.executable, '-u', str(self.stub)], **kwargs)

    def plan(self):
        return smoke.preflight(self.server, 'smoke_skel', self.pack, True, self.root)

    def run_fixture(self, launch=None):
        with redirect_stdout(io.StringIO()):
            result = smoke.run(self.options, self.root, self.pack, launch or self.launch)
        return result

    def preserved(self):
        self.assertEqual((self.server / 'server.properties').read_bytes(), self.original)
        self.assertFalse((self.server / '.tldb-smoke-recovery.json').exists())

    def test_preflight_is_read_only(self):
        before = smoke.tree_hash(self.server)
        self.options.dry_run = True
        self.assertTrue(self.run_fixture()['dry_run'])
        self.assertEqual(smoke.tree_hash(self.server), before)
        self.assertFalse(self.log.exists())

    def test_primary_world_and_traversal_refused(self):
        for name in ('world', '../world', '..\\world', '.', 'not_created'):
            with self.subTest(name=name), self.assertRaises(smoke.SmokeError):
                smoke.preflight(self.server, name, self.pack, True, self.root)
        self.preserved()

    def test_busy_port_refused_before_mutation(self):
        with socket.socket() as occupied:
            occupied.bind(('127.0.0.1', self.port))
            occupied.listen()
            with self.assertRaisesRegex(smoke.SmokeError, 'Port'):
                self.plan()
        self.preserved()

    def test_locked_primary_world_refused(self):
        with smoke.file_lock(self.server / 'world/session.lock'):
            with self.assertRaisesRegex(smoke.SmokeError, 'locked'):
                self.plan()
        self.preserved()

    def test_missing_and_stale_datapacks_refused(self):
        mcmeta = self.server / 'smoke_skel/datapacks/tldb_core/pack.mcmeta'
        mcmeta.write_text('{"changed":true}')
        with self.assertRaisesRegex(smoke.SmokeError, 'differ'): self.plan()
        mcmeta.unlink()
        with self.assertRaisesRegex(smoke.SmokeError, 'Missing dev datapack'): self.plan()
        self.preserved()

    def test_mismatched_jar_refused(self):
        (self.server / 'mods/tldb_fixes-fixture.jar').write_bytes(b'wrong version')
        with self.assertRaisesRegex(smoke.SmokeError, 'JAR differs'): self.plan()
        self.preserved()

    def test_existing_recovery_journal_refused(self):
        (self.server / '.tldb-smoke-recovery.json').write_text('{}')
        with self.assertRaisesRegex(smoke.SmokeError, 'Unfinished'): self.plan()
        self.assertEqual((self.server / 'server.properties').read_bytes(), self.original)

    def test_launch_failure_restores_exact_bytes(self):
        self.options.no_watchdog = True
        def fail(*a, **kw): raise FileNotFoundError('deliberate launch failure')
        result = self.run_fixture(fail)
        self.assertFalse(result['success'])
        self.assertIn('deliberate launch failure', result['errors'][0])
        self.assertTrue(result['properties_restored'])
        self.preserved()

    def test_native_failure_is_not_pass(self):
        self.mode['fail'] = True
        result = self.run_fixture()
        self.assertFalse(result['success'])
        self.assertEqual(result['cases'][0]['status'], 'fail')
        self.assertEqual(result['cases'][1]['status'], 'skipped')
        self.preserved()

    def test_command_text_does_not_satisfy_missing_result(self):
        self.options.suite = False
        self.options.cmd = ['say BARD COMPLETE']
        self.options.expect = ['BARD COMPLETE']
        self.mode['missing'] = True
        result = self.run_fixture()
        self.assertFalse(result['success'])
        self.assertTrue(any('Timeout waiting' in e for e in result['errors']))
        self.preserved()

    def test_startup_timeout_stops_owned_child_and_restores(self):
        self.options.timeout = .2
        self.mode['no_ready'] = True
        result = self.run_fixture()
        self.assertFalse(result['success'])
        self.assertEqual(result['exit_code'], 0)
        self.preserved()

    def test_success_and_separate_results(self):
        result = self.run_fixture()
        self.assertTrue(result['success'], result['errors'])
        self.assertEqual(len(result['cases']), 6)
        self.assertTrue(all(c['status']=='pass' for c in result['cases']))
        self.assertTrue(result['primary_world_unchanged'])
        self.assertTrue(self.log.with_suffix('.json').is_file())
        self.preserved()

    def test_late_failure_is_not_hidden_by_complete_marker(self):
        self.mode['late_fail'] = True
        self.assertFalse(self.run_fixture()['success'])
        self.preserved()

    def test_forced_shutdown_fails_even_after_passes(self):
        self.options.shutdown_timeout = .1
        self.mode['ignore_stop'] = True
        result = self.run_fixture()
        self.assertTrue(result['forced_shutdown'])
        self.assertFalse(result['success'])
        self.preserved()

    def test_error_log_blocks_clean_run_even_with_all_native_passes(self):
        self.mode['late_error'] = True
        result = self.run_fixture()
        self.assertTrue(all(c['status']=='pass' for c in result['cases']))
        self.assertFalse(result['success'])
        self.assertIn('Server emitted ERROR/FATAL; see local log', result['errors'])
        self.preserved()

    def test_external_property_edit_keeps_recovery_not_overwrite(self):
        self.log.parent.mkdir()
        with self.assertRaisesRegex(smoke.SmokeError, 'edited externally'):
            with smoke.configured(self.plan(), self.log.parent):
                (self.server / 'server.properties').write_bytes(b'external edit')
        journal = json.loads((self.server / '.tldb-smoke-recovery.json').read_text())
        self.assertEqual(base64.b64decode(journal['original_b64']), self.original)
        self.assertEqual((self.server / 'server.properties').read_bytes(), b'external edit')

    def test_settings_restored_after_keyboard_interrupt(self):
        self.log.parent.mkdir()
        with self.assertRaises(KeyboardInterrupt):
            with smoke.configured(self.plan(), self.log.parent, True):
                raise KeyboardInterrupt()
        self.preserved()

    def test_native_property_normalization_restores_original_bytes(self):
        self.mode['normalize'] = True
        result = self.run_fixture()
        self.assertTrue(result['success'], result['errors'])
        self.preserved()

    def test_explicit_recovery_accepts_only_known_values(self):
        self.log.parent.mkdir()
        with self.assertRaises(smoke.SmokeError):
            with smoke.configured(self.plan(), self.log.parent) as unused:
                (self.server / 'server.properties').write_bytes(b'changed externally')
        journal = json.loads((self.server / '.tldb-smoke-recovery.json').read_text())
        original = base64.b64decode(journal['original_b64'])
        patched = smoke.change_properties(original, {'level-name': 'smoke_skel'})
        (self.server / 'server.properties').write_bytes(patched + b'# native timestamp\r\n')
        with redirect_stdout(io.StringIO()): smoke.recover(self.server)
        self.preserved()

    def test_recovery_refuses_changed_setting(self):
        self.log.parent.mkdir()
        with self.assertRaises(smoke.SmokeError):
            with smoke.configured(self.plan(), self.log.parent):
                path = self.server / 'server.properties'
                path.write_bytes(path.read_bytes().replace(b'difficulty=hard', b'difficulty=easy'))
        with self.assertRaisesRegex(smoke.SmokeError, 'values differ'):
            smoke.recover(self.server)
        self.assertTrue((self.server / '.tldb-smoke-recovery.json').exists())

    def test_recovery_cannot_masquerade_as_a_suite(self):
        self.options.recover = True
        with self.assertRaisesRegex(smoke.SmokeError, 'recovery separately'):
            self.run_fixture()
        self.preserved()


if __name__ == '__main__':
    unittest.main()
