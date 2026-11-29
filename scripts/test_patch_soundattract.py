"""TASK-0007: preserve real original payloads and effective side registrations."""
import importlib.util
from pathlib import Path
import tempfile
import unittest
import zipfile

ROOT = Path(__file__).resolve().parent.parent
spec = importlib.util.spec_from_file_location('soundattract_patch', Path(__file__).with_name('patch_soundattract.py'))
patcher = importlib.util.module_from_spec(spec)
spec.loader.exec_module(patcher)


class SidePatchTests(unittest.TestCase):
    def setUp(self):
        parent = ROOT / 'scratch/qa-temp'
        parent.mkdir(parents=True, exist_ok=True)
        self.temp = tempfile.TemporaryDirectory(prefix='soundattract-patch-', dir=parent)
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name).resolve()
        self.assertTrue(self.root.is_relative_to(parent.resolve()))
        self.original = ROOT / 'mods' / patcher.NAME
        self.output = self.root / patcher.NAME

    def test_real_archive_preserves_all_classes_resources_and_client_order(self):
        result = patcher.build(self.original, self.output)
        self.assertEqual(result['changed_entries'], [patcher.CONFIG])
        self.assertTrue(result['client_effective_order_unchanged'])
        self.assertEqual(result['common_mixins'], patcher.COMMON)
        self.assertEqual(result['client_mixins'], patcher.CLIENT)
        self.assertGreater(result['preserved_entries'], 50)
        self.assertEqual(patcher.sha512(self.original), patcher.ORIGINAL_SHA512)

    def test_rebuild_is_reproducible(self):
        patcher.build(self.original, self.output)
        other = self.root / 'again.jar'
        patcher.build(self.original, other)
        self.assertEqual(self.output.read_bytes(), other.read_bytes())

    def test_unknown_input_is_rejected_without_output(self):
        bad = self.root / 'unknown.jar'
        bad.write_bytes(b'not the approved original')
        with self.assertRaisesRegex(ValueError, 'hash differs'):
            patcher.build(bad, self.output)
        self.assertFalse(self.output.exists())

    def test_original_cannot_be_overwritten(self):
        with self.assertRaisesRegex(ValueError, 'Never overwrite'):
            patcher.build(self.original, self.original)

    def test_payload_tampering_is_rejected(self):
        patcher.build(self.original, self.output)
        bad = self.root / 'tampered.jar'
        with zipfile.ZipFile(self.output) as a, zipfile.ZipFile(bad, 'w') as b:
            chosen = next(n for n in a.namelist() if n.endswith('.class'))
            for info in a.infolist():
                b.writestr(info, b'changed AI bytecode' if info.filename == chosen else a.read(info.filename))
        with self.assertRaisesRegex(ValueError, 'Only the mixin JSON'):
            patcher.verify(self.original, bad)

    def test_installed_local_override_and_sync_precedence(self):
        override = ROOT / 'mods_local' / patcher.NAME
        patcher.verify(self.original, override)
        spec = importlib.util.spec_from_file_location('modsync_for_sidefix', ROOT / 'scripts/modsync.py')
        sync = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(sync)
        for side in ('client', 'server'):
            self.assertEqual(sync.local_mods(side)[patcher.NAME], override)
            self.assertIn(patcher.NAME, sync.wanted(side))


if __name__ == '__main__':
    unittest.main()
