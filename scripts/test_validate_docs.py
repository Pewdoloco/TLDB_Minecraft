"""TASK-0003: documentation failures and Git snapshot regressions, no Minecraft."""
import importlib.util
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('validate_docs', Path(__file__).with_name('validate_docs.py'))
docs = importlib.util.module_from_spec(spec)
sys.modules[spec.name] = docs
spec.loader.exec_module(docs)


def fixture():
    texts = {name: '# Documentation\n\nMeaningful fixture content for this required document.\n'
             for name in docs.REQUIRED}
    for prefix, registry in docs.REGISTRIES.items():
        fields = {'Status': sorted(docs.STATES[prefix])[0], 'Source': 'fixture evidence',
                  'Components': 'documentation', 'Related': 'none'}
        fields.update({name: 'explicit fixture value' for name in docs.FIELDS[prefix]})
        # Avoid superseded in this baseline.
        fields['Status'] = {'INV': 'active', 'DEC': 'accepted', 'BUG': 'fixed',
                            'TEST': 'planned', 'COMP': 'untested', 'TASK': 'proposed', 'OBS': 'confirmed'}[prefix]
        texts[f'docs/{registry}.md'] += f'\n### {prefix}-9001\n\n' + '\n'.join(f'- {k}: {v}' for k, v in fields.items()) + '\n'
    return texts


class ValidationTests(unittest.TestCase):
    def setUp(self):
        self.texts = fixture()

    def errors(self, extra=(), previous=()):
        return docs.validate(self.texts, set(self.texts) | set(extra), previous)

    def test_valid_registry(self):
        self.assertEqual(self.errors(), [])

    def test_duplicate_across_documents(self):
        self.texts['docs/other.md'] = self.texts['docs/BUGS.md']
        self.assertTrue(any('duplicate BUG-9001' in e for e in self.errors()))

    def test_repeated_mentions_are_not_definitions(self):
        self.texts['docs/PROJECT.md'] += '\nINV-9001, INV-9001 and [INV-9001](INVARIANTS.md#inv-9001).\n'
        self.assertEqual(self.errors(), [])

    def test_undefined_id(self):
        self.texts['docs/HANDOFF.md'] += '\nBUG-9876\n'
        self.assertTrue(any('undefined ID BUG-9876' in e for e in self.errors()))

    def test_malformed_record_heading(self):
        self.texts['docs/PROJECT.md'] += '\n### INV-12\n'
        self.assertTrue(any('invalid record heading' in e for e in self.errors()))

    def test_required_empty_field_and_duplicate_field(self):
        self.texts['docs/PROGRESS.md'] = self.texts['docs/PROGRESS.md'].replace('- Goal: explicit fixture value', '- Goal:')
        self.texts['docs/PROGRESS.md'] += '\n- Status: done\n'
        errors = self.errors()
        self.assertTrue(any('requires non-empty Goal' in e for e in errors))
        self.assertTrue(any('duplicate field Status' in e for e in errors))

    def test_unknown_status_and_field(self):
        self.texts['docs/BUGS.md'] = self.texts['docs/BUGS.md'].replace('- Status: fixed', '- Status: probably')
        self.texts['docs/BUGS.md'] += '\n- Sttaus: fixed\n'
        errors = self.errors()
        self.assertTrue(any('invalid Status' in e for e in errors))
        self.assertTrue(any('unknown field Sttaus' in e for e in errors))

    def test_absent_and_empty_required_document(self):
        del self.texts['docs/PROJECT.md']
        self.texts['docs/HANDOFF.md'] = '# Handoff\n'
        errors = self.errors()
        self.assertTrue(any('PROJECT.md:1: required document missing' in e for e in errors))
        self.assertTrue(any('HANDOFF.md:1: required document is empty' in e for e in errors))

    def test_missing_file_and_anchor(self):
        self.texts['docs/PROJECT.md'] += '\n[missing](gone.md) [heading](BUGS.md#absent)\n'
        self.assertEqual(sum('missing link target' in e or 'missing heading anchor' in e for e in self.errors()), 2)

    def test_unicode_paths_crlf_bom_and_anchors(self):
        self.texts['docs/имя с пробелом.md'] = '# Привет мир\r\n\r\n# Привет мир\r\n'
        self.texts['docs/PROJECT.md'] += '\n[a](<имя с пробелом.md#привет-мир-1>)\n'
        self.assertEqual(self.errors(), [])

    def test_code_comments_and_tilde_examples_are_not_records_or_links(self):
        self.texts['docs/PROJECT.md'] += '\n~~~~md\n### INV-9876\n[bad](gone.md)\n~~~\n~~~~\n<!-- BUG-9876 -->\n`TEST-9876`\n'
        self.assertEqual(self.errors(), [])

    def test_reference_image_and_parentheses_links(self):
        self.texts['docs/PROJECT.md'] += '\n![image](image(1).png) [spec][spec]\n\n[spec]: BUGS.md#bug-9001 "title"\n'
        self.assertEqual(self.errors(extra={'docs/image(1).png'}), [])

    def test_undefined_explicit_reference(self):
        self.texts['docs/PROJECT.md'] += '\n[description][unknown]\n'
        self.assertTrue(any('undefined reference link' in e for e in self.errors()))

    def test_superseded_requires_replacement_and_reason(self):
        self.texts['docs/DECISIONS.md'] = self.texts['docs/DECISIONS.md'].replace('Status: accepted', 'Status: superseded')
        self.assertTrue(any('requires another DEC ReplacedBy' in e for e in self.errors()))

    def test_replacement_cycle(self):
        original = self.texts['docs/DECISIONS.md']
        one = original.replace('Status: accepted', 'Status: superseded') + '\n- ReplacedBy: DEC-9002\n'
        two = original[original.index('### DEC-9001'):].replace('DEC-9001', 'DEC-9002').replace('Status: accepted', 'Status: superseded') + '\n- ReplacedBy: DEC-9001\n'
        self.texts['docs/DECISIONS.md'] = one + '\n' + two
        self.assertTrue(any('replacement cycle' in e for e in self.errors()))

    def test_valid_replacement_preserves_old_decision(self):
        original = self.texts['docs/DECISIONS.md']
        old = original.replace('Status: accepted', 'Status: superseded') + '\n- ReplacedBy: DEC-9002\n'
        new = original[original.index('### DEC-9001'):].replace('DEC-9001', 'DEC-9002')
        self.texts['docs/DECISIONS.md'] = old + '\n' + new
        self.assertEqual(self.errors(), [])

    def test_deleted_historical_record_fails_but_move_is_allowed(self):
        self.assertTrue(any('historical ID BUG-9002 removed' in e for e in self.errors(previous={'BUG-9002'})))
        # A moved old record remains allocated; the canonical registry still has another bug.
        body = self.texts['docs/BUGS.md'].split('### BUG-9001')[1]
        self.texts['docs/modules/history.md'] = '### BUG-9002' + body
        self.assertEqual(self.errors(previous={'BUG-9002'}), [])

    def test_external_urls_not_fetched_and_local_escape_rejected(self):
        self.texts['docs/PROJECT.md'] += '\n[web](https://example.invalid/path) [mail](mailto:a@example.invalid)\n'
        self.assertEqual(self.errors(), [])
        self.texts['docs/PROJECT.md'] += '\n[escape](../../secret.txt)\n'
        self.assertTrue(any('outside repository' in e for e in self.errors()))


class IndexTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory(prefix='tldb-docs-')
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.git('init', '-q')
        for name, text in fixture().items(): self.write(name, text)
        self.git('add', '.')

    def git(self, *args):
        return subprocess.check_output(['git', *args], cwd=self.root, stderr=subprocess.PIPE)

    def write(self, name, text):
        p = self.root / name
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text(text, encoding='utf-8-sig', newline='\r\n')

    def errors(self, staged):
        texts, files, old = docs.snapshot(self.root, staged)
        return docs.validate(texts, files, old)

    def test_index_broken_working_fixed(self):
        self.write('docs/PROJECT.md', '# Project\n\nLinks from unchanged documentation: [missing](missing.md).\n')
        self.git('add', 'docs/PROJECT.md')
        self.write('docs/missing.md', '# New document with substantive descriptive content\n')
        self.assertEqual(self.errors(False), [])
        self.assertTrue(any('missing link target' in e for e in self.errors(True)))

    def test_index_valid_working_broken(self):
        self.write('docs/PROJECT.md', '# Project\n\nBroken in working tree only: BUG-9999\n')
        self.assertEqual(self.errors(True), [])
        self.assertTrue(any('undefined ID' in e for e in self.errors(False)))

    def test_staged_deletion_breaks_unchanged_document(self):
        self.write('docs/a.md', '# Existing source\n\n[Target](b.md)\n')
        self.write('docs/b.md', '# Existing target with substantive descriptive content\n')
        self.git('add', '.')
        self.git('-c', 'user.name=QA fixture', '-c', 'user.email=fixture@example.invalid', 'commit', '-q', '-m', 'fixture before deletion')
        self.git('rm', '-q', 'docs/b.md')
        self.assertTrue(any('a.md:3: missing link target' in e for e in self.errors(True)))

    def test_index_noop_still_checks_all_docs(self):
        self.write('docs/PROJECT.md', '# Project\n\nBroken tracked record reference BUG-9999.\n')
        self.git('add', '.')
        self.git('-c', 'user.name=QA fixture', '-c', 'user.email=fixture@example.invalid', 'commit', '-q', '-m', 'fixture')
        self.assertEqual(self.git('diff', '--cached', '--name-only'), b'')
        self.assertTrue(any('undefined ID BUG-9999' in e for e in self.errors(True)))


if __name__ == '__main__':
    unittest.main()
