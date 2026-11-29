"""TASK-0003: read-only validation of ALL project Markdown, working tree or Git index."""
import argparse
from collections import Counter
from dataclasses import dataclass
import html
from pathlib import Path
import posixpath
import re
import subprocess
import sys
import unicodedata
from urllib.parse import unquote, urlsplit

ROOT = Path(__file__).resolve().parent.parent
ID = r'(?:INV|DEC|BUG|COMP|TEST|TASK|OBS)-[0-9]{4}'
STATES = {
    'INV': {'proposed', 'active', 'superseded'},
    'DEC': {'proposed', 'accepted', 'rejected', 'superseded'},
    'BUG': {'reported', 'investigating', 'fixed', 'verified', 'wont_fix'},
    'COMP': {'untested', 'supported', 'limited', 'incompatible'},
    'TEST': {'planned', 'pass', 'fail', 'skipped', 'blocked'},
    'TASK': {'proposed', 'approved', 'in_progress', 'blocked', 'done', 'cancelled'},
    'OBS': {'confirmed', 'hypothesis', 'disproved', 'outdated'},
}
COMMON = {'Status', 'Source', 'Components', 'Related'}
FIELDS = {
    'INV': {'Statement'}, 'DEC': {'Decision', 'Reason'},
    'BUG': {'Symptom', 'Cause', 'Fix', 'Regression'},
    'COMP': {'Versions', 'Constraint'},
    'TEST': {'Procedure', 'Expected', 'Preconditions', 'Cleanup', 'Result'},
    'TASK': {'Goal', 'Scope', 'Acceptance', 'Result'},
    'OBS': {'Fact', 'Evidence'},
}
REQUIRED = {'AGENTS.md'} | {'docs/' + name + '.md' for name in (
    'PROJECT', 'PROGRESS', 'INVARIANTS', 'DECISIONS', 'BUGS',
    'COMPATIBILITY', 'TESTING', 'HANDOFF', 'ENVIRONMENT', 'DOCUMENTATION_SCHEMA')}
REGISTRIES = {'INV': 'INVARIANTS', 'DEC': 'DECISIONS', 'BUG': 'BUGS',
              'COMP': 'COMPATIBILITY', 'TEST': 'TESTING', 'TASK': 'PROGRESS', 'OBS': 'ENVIRONMENT'}


def masked(text, inline=True):
    """Hide examples/comments while preserving offsets/line numbers."""
    out, fence = [], None
    for line in text.splitlines(keepends=True):
        m = re.match(r'^ {0,3}(`{3,}|~{3,})(.*)$', line.rstrip('\r\n'))
        if fence:
            hidden = True
            if m and m[1][0] == fence[0] and len(m[1]) >= fence[1] and not m[2].strip():
                fence = None
        else:
            hidden = bool(m)
            if m:
                fence = (m[1][0], len(m[1]))
        out.append(re.sub(r'[^\r\n]', ' ', line) if hidden else line)
    result = ''.join(out)
    hide = lambda m: re.sub(r'[^\r\n]', ' ', m[0])
    result = re.sub(r'<!--.*?-->', hide, result, flags=re.S)
    if inline:
        # Equal-length backtick runs; code can contain other backtick lengths.
        result = re.sub(r'(?<!`)(`+)(?!`)([\s\S]*?)(?<!`)\1(?!`)', hide, result)
    return result


@dataclass
class Record:
    id: str
    path: str
    line: int
    fields: dict


def records(path, text, errors):
    clean = masked(text)
    lines = clean.splitlines()
    result, current, last_key = [], None, None
    for number, line in enumerate(lines, 1):
        heading = re.match(r'^(#{1,6})\s+(.+?)\s*#*\s*$', line)
        if heading and len(heading[1]) <= 3:
            current, last_key = None, None
            title = heading[2]
            if re.match(r'^[A-Z]+-\d', title):
                if len(heading[1]) != 3 or not re.fullmatch(ID, title):
                    errors.append(f'{path}:{number}: invalid record heading {title!r}; use ### PREFIX-NNNN')
                else:
                    current = Record(title, path, number, {})
                    result.append(current)
        if current:
            field = re.match(r'^- ([A-Za-z][A-Za-z]*):\s*(.*)$', line)
            if field:
                key, value = field.groups()
                if key in current.fields:
                    errors.append(f'{path}:{number}: duplicate field {key} in {current.id}')
                current.fields[key] = value.strip()
                last_key = key
            elif last_key and line.startswith('  ') and line.strip():
                current.fields[last_key] += ' ' + line.strip()
            else:
                last_key = None
    return result


def anchors(text):
    clean = masked(text, inline=False)
    found, counts = set(), Counter()
    for match in re.finditer(r'^ {0,3}#{1,6}\s+(.+?)\s*#*\s*$', clean, re.M):
        title = html.unescape(re.sub(r'<[^>]+>', '', match[1])).lower().replace('`', '')
        slug = ''.join(c for c in title if c in '-_' or c.isspace()
                       or unicodedata.category(c)[0] in 'LNM')
        slug = re.sub(r'\s', '-', slug)
        index = counts[slug]
        found.add(slug + (f'-{index}' if index else ''))
        counts[slug] += 1
    found.update(re.findall(r'<a\s+(?:id|name)=["\']([^"\']+)["\']', clean, re.I))
    return found


def links(text):
    """Project Markdown: inline/image links, reference links and their definitions."""
    clean = masked(text)
    references = {}
    def key(value):
        return ' '.join(value.split()).casefold()
    # Read definitions once, validate even unused destinations.
    for m in re.finditer(r'^ {0,3}\[([^\]\n]+)\]:\s*(<[^>]+>|\S+)', clean, re.M):
        references[key(m[1])] = m[2]
        yield m.start(), m[2], None
    inline_spans = []
    for m in re.finditer(r'!?\[([^\]\n]*)\]\(', clean):
        i, depth, quote = m.end(), 1, False
        start = i
        while i < len(clean):
            char = clean[i]
            if char == '\\':
                i += 2
                continue
            if char == '<': quote = True
            elif char == '>': quote = False
            elif not quote and char == '(': depth += 1
            elif not quote and char == ')':
                depth -= 1
                if not depth: break
            i += 1
        if not depth:
            inline_spans.append((m.start(), i + 1))
            yield m.start(), clean[start:i].strip(), None
    for m in re.finditer(r'!?\[([^\]\n]+)\](?:\[([^\]\n]*)\])?', clean):
        if any(a <= m.start() < b for a, b in inline_spans): continue
        if clean[m.end():].startswith(':'): continue
        ref = key(m[2] or m[1])
        if ref in references:
            continue  # Destination already checked at definition.
        if m[2] is not None and not m[1].startswith('^'):
            yield m.start(), '', f'undefined reference link [{ref}]'


def validate(texts, files, previous_ids=()):
    errors, entries = [], []
    for name in sorted(REQUIRED):
        if name not in texts:
            errors.append(f'{name}:1: required document missing')
        elif len(re.sub(r'\s|[#*`_-]', '', masked(texts[name]))) < 30:
            errors.append(f'{name}:1: required document is empty or only a heading')
    for path, text in sorted(texts.items()):
        entries += records(path, text, errors)
    by_id = {}
    for entry in entries:
        prefix = entry.id.split('-')[0]
        at = f'{entry.path}:{entry.line}'
        if entry.id in by_id:
            old = by_id[entry.id]
            errors.append(f'{at}: duplicate {entry.id}; first at {old.path}:{old.line}')
        by_id[entry.id] = entry
        required = COMMON | FIELDS[prefix]
        for field in sorted(required):
            value = entry.fields.get(field, '')
            if not value.strip() or value.strip().lower() in {'-', '...', 'todo', 'tbd'}:
                errors.append(f'{at}: {entry.id} requires non-empty {field}')
        allowed = required | {'ReplacedBy', 'Date', 'Version', 'Reason'}
        for field in entry.fields.keys() - allowed:
            errors.append(f'{at}: unknown field {field} in {entry.id}')
        if entry.fields.get('Status') not in STATES[prefix]:
            errors.append(f'{at}: invalid Status in {entry.id}: {entry.fields.get("Status")!r}')
        if entry.fields.get('Status') == 'superseded':
            replacement = entry.fields.get('ReplacedBy', '')
            if not re.fullmatch(ID, replacement) or replacement == entry.id or not replacement.startswith(prefix + '-'):
                errors.append(f'{at}: {entry.id} requires another {prefix} ReplacedBy ID')
            if not entry.fields.get('Reason', '').strip():
                errors.append(f'{at}: {entry.id} requires replacement Reason')
    for prefix, name in REGISTRIES.items():
        if not any(e.path == f'docs/{name}.md' and e.id.startswith(prefix + '-') for e in entries):
            errors.append(f'docs/{name}.md:1: registry contains no {prefix} records')
    for removed in sorted(set(previous_ids) - by_id.keys()):
        errors.append(f'docs:1: historical ID {removed} removed; preserve its record/status or move it')
    targets = {path: anchors(text) for path, text in texts.items()}
    for path, text in sorted(texts.items()):
        clean = masked(text)
        for m in re.finditer(r'\b' + ID + r'\b', clean):
            if m[0] not in by_id:
                errors.append(f'{path}:{clean.count(chr(10), 0, m.start()) + 1}: undefined ID {m[0]}')
        for offset, raw, problem in links(text):
            at = f'{path}:{text.count(chr(10), 0, offset) + 1}'
            if problem:
                errors.append(f'{at}: {problem}')
                continue
            # Markdown permits optional link titles; spaces in a path need <...> or %20.
            if raw.startswith('<'):
                end = raw.find('>')
                destination = raw[1:end] if end >= 0 else raw
            else:
                destination = raw.split()[0] if raw else ''
            destination = html.unescape(re.sub(r'\\([() ])', r'\1', destination))
            parsed = urlsplit(destination)
            if parsed.scheme or parsed.netloc: continue
            local = unquote(parsed.path)
            name = posixpath.normpath(posixpath.join(posixpath.dirname(path), local)) if local else path
            if local.startswith('/') or name == '..' or name.startswith('../'):
                errors.append(f'{at}: local link outside repository: {destination}')
            elif name not in files and not any(n.startswith(name.rstrip('/') + '/') for n in files):
                errors.append(f'{at}: missing link target: {destination}')
            elif parsed.fragment and name in targets and unquote(parsed.fragment) not in targets[name]:
                errors.append(f'{at}: missing heading anchor: {destination}')
    # Detect replacement loops as well as dangling replacement IDs (covered above).
    for entry in entries:
        seen, node = set(), entry.id
        while node in by_id and by_id[node].fields.get('Status') == 'superseded':
            if node in seen:
                errors.append(f'{entry.path}:{entry.line}: replacement cycle involving {entry.id}')
                break
            seen.add(node)
            node = by_id[node].fields.get('ReplacedBy', '')
    return sorted(set(errors))


def git(root, *args):
    return subprocess.check_output(['git', *args], cwd=root, stderr=subprocess.PIPE)


def snapshot(root, staged=False):
    if git(root, 'ls-files', '--unmerged', '-z'):
        raise ValueError('resolve unmerged files before validating documentation')
    args = ['ls-files', '--cached'] + ([] if staged else ['--others', '--exclude-standard']) + ['-z']
    names = set(git(root, *args).decode('utf-8').split('\0')) - {''}
    if not staged:
        names = {n for n in names if (root / n).is_file()}
    texts = {}
    for name in sorted(names):
        if name.lower().endswith('.md'):
            if not staged and (root / name).is_symlink():
                raise ValueError(f'{name}: symbolic-link documentation is unsupported')
            data = git(root, 'show', ':' + name) if staged else (root / name).read_bytes()
            texts[name] = data.decode('utf-8-sig')
    # HEAD preserves allocated IDs across deletion/moves; no history mutation.
    previous = set()
    try:
        head_names = git(root, 'ls-tree', '-r', '--name-only', '-z', 'HEAD').decode('utf-8').split('\0')
    except subprocess.CalledProcessError:
        head_names = []  # New repository, no HEAD yet.
    for name in head_names:
        if name.lower().endswith('.md'):
            old = git(root, 'show', 'HEAD:' + name).decode('utf-8-sig')
            previous.update(e.id for e in records(name, old, []))
    return texts, names, previous


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--staged', action='store_true', help='validate the WHOLE Git index, not just changed docs')
    parser.add_argument('--root', type=Path, default=ROOT)
    args = parser.parse_args(argv)
    try:
        texts, files, previous = snapshot(args.root.resolve(), args.staged)
        errors = validate(texts, files, previous)
    except (OSError, ValueError, UnicodeError, subprocess.CalledProcessError) as ex:
        print(f'DOCS ERROR: {ex}')
        return 1
    for error in errors: print('DOCS ERROR:', error)
    print(f'DOCS CHECK: documents={len(texts)} records={sum(len(records(p,t,[])) for p,t in texts.items())}'
          f' errors={len(errors)} mode={"index-all" if args.staged else "working-all"}')
    return bool(errors)


if __name__ == '__main__':
    sys.stdout.reconfigure(encoding='utf-8')
    raise SystemExit(main())
