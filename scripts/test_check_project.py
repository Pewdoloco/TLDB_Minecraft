"""Regression tests for staged checks; uses a temporary repository, never the project index."""
import contextlib
import importlib.util
import io
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

spec = importlib.util.spec_from_file_location("checker", Path(__file__).with_name("check_project.py"))
checker = importlib.util.module_from_spec(spec)
spec.loader.exec_module(checker)


class CheckProjectTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        subprocess.run(["git", "init", "-q", str(self.root)], check=True)
        checker.ROOT = self.root

    def write(self, name, text):
        path = self.root / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text, encoding="utf-8")

    def run_check(self, *args):
        old = sys.argv
        try:
            sys.argv = ["check_project.py", *args]
            with contextlib.redirect_stdout(io.StringIO()):
                return checker.main()
        finally:
            sys.argv = old

    def test_staged_invalid_working_valid_is_blocked(self):
        self.write("broken.json", '{"a":}')
        subprocess.run(["git", "add", "broken.json"], cwd=self.root, check=True)
        self.write("broken.json", '{"a":1}')
        self.assertEqual(self.run_check("--staged"), 1)
        self.assertEqual(self.run_check(), 0)

    def test_staged_valid_working_invalid_checks_index(self):
        self.write("good.json", '{"a":1}')
        subprocess.run(["git", "add", "good.json"], cwd=self.root, check=True)
        self.write("good.json", '{"a":}')
        self.assertEqual(self.run_check("--staged"), 0)
        self.assertEqual(self.run_check(), 1)

    def test_tectonic_comments_do_not_corrupt_strings(self):
        self.write("config/tectonic.json", '{// comment\n"url":"https://example.test/a", /* note */ "n":1}')
        self.assertEqual(self.run_check(), 0)
        self.write("config/tectonic.json", '{// comment\n"n":}')
        self.assertEqual(self.run_check(), 1)

    def test_backup_is_blocked_when_staged(self):
        self.write("backups/world.zip", "placeholder")
        subprocess.run(["git", "add", "backups/world.zip"], cwd=self.root, check=True)
        self.assertEqual(self.run_check("--staged"), 1)


if __name__ == "__main__":
    unittest.main()
