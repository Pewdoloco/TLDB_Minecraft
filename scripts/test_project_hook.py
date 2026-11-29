"""TASK-0003: real Git/pre-commit tests in disposable repositories, never the project index."""
import importlib.util
from pathlib import Path
import shutil
import subprocess
import sys
import sysconfig
import tempfile
import unittest
import venv

ROOT = Path(__file__).resolve().parent.parent
spec = importlib.util.spec_from_file_location('doc_fixtures', ROOT/'scripts/test_validate_docs.py')
fixtures = importlib.util.module_from_spec(spec)
spec.loader.exec_module(fixtures)


@unittest.skipUnless(sys.platform == 'win32' and importlib.util.find_spec('pre_commit'),
                     'real Windows hook tests require project .venv with pre-commit')
class HookTests(unittest.TestCase):
    def setUp(self):
        parent = ROOT/'scratch/qa-temp'
        parent.mkdir(parents=True, exist_ok=True)
        self.temp = tempfile.TemporaryDirectory(prefix='tldb-hook-', dir=parent)
        self.root = Path(self.temp.name).resolve()
        self.assertTrue(self.root.is_relative_to(parent.resolve()))
        self.addCleanup(self.temp.cleanup)
        self.git('init', '-q')
        for name, text in fixtures.fixture().items():
            self.write(name, text)
        for name in ('scripts/check_project.py', 'scripts/validate_docs.py', 'scripts/check_project.ps1',
                     '.githooks/pre-commit', '.pre-commit-config.yaml'):
            dest = self.root/name
            dest.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(ROOT/name, dest)
        self.write('.gitignore', '/.venv/\n/scratch/\n')
        self.write('config/input.json', '{"ok":0}\n')
        self.git('add', '.')
        self.git('-c', 'user.name=QA fixture', '-c', 'user.email=fixture@example.invalid', 'commit', '-q', '-m', 'valid fixture')
        # A tiny interpreter environment, using already installed packages through .pth.
        # No copied modpack/world, no downloads and no symlink deletion hazards.
        venv.EnvBuilder(with_pip=False).create(self.root/'.venv')
        site = self.root/'.venv/Lib/site-packages'
        (site/'tldb_host_tools.pth').write_text(sysconfig.get_path('purelib') + '\n', encoding='utf-8')
        self.git('config', 'core.hooksPath', '.githooks')

    def git(self, *args):
        return subprocess.check_output(['git', *args], cwd=self.root, stderr=subprocess.PIPE)

    def write(self, name, text):
        p = self.root/name
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text(text, encoding='utf-8')

    def hook(self):
        return subprocess.run(['git', 'hook', 'run', 'pre-commit'], cwd=self.root,
                              capture_output=True, text=True, encoding='utf-8', errors='replace', timeout=60)

    def test_valid_index_ignores_broken_working_copy_and_restores_it(self):
        self.write('config/input.json', '{"ok":1}\n')
        self.git('add', 'config/input.json')
        before_index = self.git('show', ':config/input.json')
        self.write('config/input.json', '{"ok":}\n')
        before_working = (self.root/'config/input.json').read_bytes()
        result = self.hook()
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertEqual((self.root/'config/input.json').read_bytes(), before_working)
        self.assertEqual(self.git('show', ':config/input.json'), before_index)

    def test_broken_document_index_fails_despite_unstaged_fix_and_restores_it(self):
        self.write('docs/PROJECT.md', '# Project\n\nDeliberately dangling record BUG-9999 for regression.\n')
        self.git('add', 'docs/PROJECT.md')
        before_index = self.git('show', ':docs/PROJECT.md')
        self.write('docs/PROJECT.md', fixtures.fixture()['docs/PROJECT.md'])
        before_working = (self.root/'docs/PROJECT.md').read_bytes()
        result = self.hook()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn('undefined ID BUG-9999', result.stdout + result.stderr)
        self.assertEqual((self.root/'docs/PROJECT.md').read_bytes(), before_working)
        self.assertEqual(self.git('show', ':docs/PROJECT.md'), before_index)


if __name__ == '__main__':
    unittest.main()
