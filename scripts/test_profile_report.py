"""TASK-0005: real pinned protobuf reader + comparison/recording safety fixtures."""
import importlib.util
import json
from pathlib import Path
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parent.parent
TEMP = ROOT / 'scratch/qa-temp'
TEMP.mkdir(parents=True, exist_ok=True)
spec = importlib.util.spec_from_file_location('profile_report', Path(__file__).with_name('profile_report.py'))
perf = importlib.util.module_from_spec(spec)
spec.loader.exec_module(perf)


def fixture():
    return dict(success=True, conditions=dict(mods={'mod.jar': 'original'},
                scene={'players': 0, 'client_load':'closed', 'background_load':'fixture'}),
                provenance={'commit': 'a'}, metrics=dict(duration_ms=120000, players=0,
                    engine='JAVA', mode='EXECUTION', interval_raw=4000,
                    mspt_last_1m=dict(mean=2., p50=1., p95=3., max=5.), tps_last_1m=20.,
                    windows=[dict(players=0, entities=2, chunks=16, tile_entities=0)]))


class ComparisonTests(unittest.TestCase):
    def test_identical_conditions_deltas_and_provenance(self):
        a, b = fixture(), fixture()
        b['metrics']['mspt_last_1m']['p95'] = 6
        b['provenance']['commit'] = 'b'
        result = perf.comparison(a, b)
        self.assertTrue(result['comparable'])
        self.assertTrue(result['provenance_changed'])
        self.assertEqual(result['mspt_last_1m']['p95']['delta_ms'], 3.)
        self.assertEqual(result['mspt_last_1m']['p95']['percent'], 100.)

    def test_mod_change_requires_exact_recorded_allowance(self):
        a, b = fixture(), fixture(); b['conditions']['mods']['mod.jar'] = 'changed'
        self.assertFalse(perf.comparison(a, b)['comparable'])
        result = perf.comparison(a, b, ['/mods/mod.jar'])
        self.assertTrue(result['comparable'])
        self.assertEqual(result['explicitly_allowed'], ['/mods/mod.jar'])
        with self.assertRaises(ValueError): perf.comparison(a, b, ['/mods'])

    def test_unknown_missing_and_short_measurements_refused(self):
        for field, value in [('duration_ms', 1000), ('players', None), ('mspt_last_1m', None), ('tps_last_1m', None)]:
            with self.subTest(field=field):
                b = fixture(); b['metrics'][field] = value
                self.assertFalse(perf.comparison(fixture(), b)['comparable'])

    def test_population_drift_refused(self):
        b = fixture(); b['metrics']['windows'].append(dict(players=0, entities=3, chunks=16, tile_entities=0))
        self.assertFalse(perf.comparison(fixture(), b)['comparable'])
        b = fixture(); b['metrics']['windows'][0]['players'] = 1
        self.assertFalse(perf.comparison(fixture(), b)['comparable'])

    def test_failed_and_unmanifested_capture_refused(self):
        for update in ({'success':False}, {'conditions':None}):
            b = fixture(); b.update(update)
            with self.assertRaises(ValueError): perf.comparison(fixture(), b)

    def test_sampler_and_undeclared_load_refused(self):
        b = fixture(); b['metrics']['engine'] = 'ASYNC'
        self.assertFalse(perf.comparison(fixture(), b)['comparable'])
        b = fixture(); b['conditions']['scene']['client_load'] = 'unknown'
        self.assertFalse(perf.comparison(fixture(), b)['comparable'])

    def test_changed_raw_artifact_refused(self):
        with tempfile.TemporaryDirectory(dir=TEMP) as temp:
            p = Path(temp); (p/'profile.sparkprofile').write_bytes(b'first')
            doc = fixture(); doc.update(profile='profile.sparkprofile', sha256=perf.sha(p/'profile.sparkprofile'))
            perf.write_json(p/'profile.json', doc)
            self.assertTrue(perf.load_capture(p/'profile.json')['success'])
            (p/'profile.sparkprofile').write_bytes(b'tampered')
            with self.assertRaisesRegex(ValueError,'hash/path'): perf.load_capture(p/'profile.json')

    def test_aggregate_median_is_across_runs_and_requires_comparable_inputs(self):
        with tempfile.TemporaryDirectory(dir=TEMP) as temp:
            p = Path(temp)
            for i, value in enumerate((2., 5., 3.), 1):
                raw = p/f'profile-{i:02}.sparkprofile'; raw.write_bytes(b'fixture')
                doc = fixture(); doc['metrics']['mspt_last_1m']['mean'] = value
                doc.update(profile=raw.name, sha256=perf.sha(raw))
                perf.write_json(p/f'profile-{i:02}.json', doc)
            perf.write_json(p/'profile-session.json', dict(success=True, config_unchanged=True, records=[{}, {}, {}]))
            result = perf.summarize_session(p/'profile-session.json')
            self.assertTrue(result['comparable'])
            self.assertEqual(result['mspt_last_1m_across_runs']['mean']['median_of_run_values'], 3.)

    def test_nonfinite_not_written_as_json(self):
        b = fixture(); b['metrics']['mspt_last_1m']['mean'] = float('nan')
        with self.assertRaises(ValueError): perf.comparison(fixture(), b)

    def test_runtime_config_hash_excludes_spark_output_only(self):
        with tempfile.TemporaryDirectory(dir=TEMP) as temp:
            p = Path(temp); (p/'spark').mkdir(); (p/'other.json').write_text('{}')
            (p/'spark/config.json').write_text('{"backgroundProfiler":true}')
            first = perf.config_hashes(p)
            (p/'spark/profile.sparkprofile').write_bytes(b'output')
            (p/'spark/activity.json').write_text('[]')
            self.assertEqual(first, perf.config_hashes(p))
            (p/'spark/config.json').write_text('{}')
            self.assertNotEqual(first, perf.config_hashes(p))

    def test_capture_failure_cancels_without_upload(self):
        class Console:
            lines = []
            def __init__(self): self.commands = []
            def send(self, command): self.commands.append(command)
            def wait(self, offset, expected, timeout):
                if self.commands[-1] == perf.STOP: raise ValueError('deliberate failed export')
                return 'fixture'
        class Args:
            profile_warmup = 0; profile_seconds = 0; profile_repeats = 1
        with tempfile.TemporaryDirectory(dir=TEMP) as temp:
            c = Console()
            with self.assertRaisesRegex(ValueError, 'failed export'):
                perf.capture(c, {'server':Path(temp)}, Args(), Path(temp), {'records':[]})
            self.assertEqual(c.commands[-1], 'spark profiler cancel')
            self.assertIn(perf.STOP, c.commands)
            self.assertNotIn('spark profiler stop', c.commands)
            self.assertTrue(all('upload' not in cmd and 'timeout' not in cmd and 'open' not in cmd for cmd in c.commands))


class ReaderTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        parent = ROOT / 'scratch/qa-temp'; parent.mkdir(parents=True, exist_ok=True)
        cls.temp = tempfile.TemporaryDirectory(prefix='spark-reader-', dir=parent)
        cls.path = Path(cls.temp.name)
        cls.addClassCleanup(cls.temp.cleanup)
        pack = json.loads((ROOT/'modpack.json').read_text(encoding='utf-8'))
        cls.java = Path(pack['java']); cls.jar = ROOT/'mods'/perf.SPARK_NAME
        perf.pinned_jar(cls.jar)
        src = cls.path/'Fixture.java'
        src.write_text('''import java.nio.file.*;
import me.lucko.spark.proto.SparkSamplerProtos.*;
import me.lucko.spark.proto.SparkProtos.*;
class Fixture { public static void main(String[] args) throws Exception {
var m=SamplerMetadata.newBuilder().setStartTime(1000).setEndTime(121000).setInterval(4000)
 .setPlatformStatistics(PlatformStatistics.newBuilder().setPlayerCount(0)
 .setMspt(PlatformStatistics.Mspt.newBuilder().setLast1M(RollingAverageValues.newBuilder()
 .setMean(2).setMedian(1).setPercentile95(3).setMax(5)))
 .setTps(PlatformStatistics.Tps.newBuilder().setLast1M(20)));
var d=SamplerData.newBuilder().setMetadata(m).addThreads(ThreadNode.newBuilder().setName("Server thread")
 .addTimes(500).addChildren(StackTraceNode.newBuilder().setClassName("Test\\\\Class")
 .setMethodName("quote\\\"\\n").addTimes(400)))
 .putTimeWindowStatistics(1,WindowStatistics.newBuilder().setPlayers(0).setEntities(2).setChunks(16).build()).build();
Files.write(Path.of(args[0]),d.toByteArray());
} }''', encoding='utf-8')
        result = subprocess.run([str(cls.java), '--class-path', str(cls.jar), str(src), str(cls.path/'valid.sparkprofile')],
                                capture_output=True, text=True, timeout=90)
        if result.returncode: raise AssertionError(result.stderr)

    def test_real_protobuf_round_trip_and_json_escaping(self):
        result = perf.read_profile(self.path/'valid.sparkprofile', self.java, self.jar)
        self.assertEqual(result['duration_ms'], 120000)
        self.assertEqual(result['mspt_last_1m']['p95'], 3.)
        self.assertEqual(result['tps_last_1m'], 20.)
        self.assertEqual(result['threads'][0]['name'], 'Server thread')
        self.assertEqual(result['threads'][0]['top_inclusive'][0]['method'], 'Test\\Class.quote"\n')

    def test_malformed_and_empty_profiles_fail(self):
        for data in (b'', b'not a protobuf', b'\x0a\x00'):
            (self.path/'invalid.sparkprofile').write_bytes(data)
            with self.assertRaises(ValueError): perf.read_profile(self.path/'invalid.sparkprofile', self.java, self.jar)

    def test_wrong_jar_refused_before_java_execution(self):
        (self.path/'fake.jar').write_bytes(b'wrong version')
        with self.assertRaisesRegex(ValueError, 'pinned Spark'):
            perf.read_profile(self.path/'valid.sparkprofile', self.java, self.path/'fake.jar')


if __name__ == '__main__': unittest.main()
