"""TASK-0009 / TEST-0027: read local pilot JSONL, never launch or control Minecraft.

Exit 0 = complete accepted matrix, 2 = valid but incomplete, 1 = invalid evidence or FAIL.
Observation, build success and hand-written PASS without telemetry are not acceptance.
"""
import argparse
import json
from pathlib import Path
import sys

MAIN = tuple(f'{block}_{state}' for block in (
    'oak_door', 'iron_door', 'oak_gate', 'oak_trapdoor', 'iron_trapdoor'
) for state in ('closed', 'open'))
CONTROLS = ('free', 'crawl', 'solid', 'bypass')


def protected(case):
    return case == 'solid' or case == 'iron_door_closed' or case.startswith('iron_trapdoor_')


def summarize(path):
    attempts, counts, failures = {}, dict.fromkeys(MAIN + CONTROLS, 0), []
    prepared = restored = False
    for lineno, raw in enumerate(Path(path).read_text(encoding='utf-8').splitlines(), 1):
        if not raw.strip():
            continue
        row = json.loads(raw)
        kind, test, number, data = row['event'], row.get('test'), row['attempt'], row['details']
        if not isinstance(data, dict) or type(number) is not int:
            raise ValueError(f'line {lineno}: invalid row')
        if kind == 'prepare':
            if prepared or data.get('window') != 600 or set(data.get('cases', [])) != set(counts):
                raise ValueError(f'line {lineno}: incompatible or duplicate prepare')
            prepared = True
        elif kind == 'start':
            if not prepared or restored or test not in counts or number in attempts:
                raise ValueError(f'line {lineno}: invalid/duplicate start')
            if test != 'free' and not counts['free']:
                raise ValueError(f'line {lineno}: free control not accepted')
            if 'trapdoor' in test and not counts['crawl']:
                raise ValueError(f'line {lineno}: crawl control not accepted')
            attempts[number] = dict(test=test, samples=[], observed=None, verdict=None)
        elif kind in ('sample', 'observed', 'verdict'):
            trial = attempts.get(number)
            if trial is None or trial['test'] != test:
                raise ValueError(f'line {lineno}: evidence without matching start')
            tick = row['tick']
            if type(tick) is not int or not 0 <= tick <= 600:
                raise ValueError(f'line {lineno}: invalid tick')
            if kind == 'sample':
                if trial['observed'] is not None:
                    raise ValueError(f'line {lineno}: telemetry after observation')
                trial['samples'].append(data)
            elif kind == 'observed':
                if trial['observed'] is not None:
                    raise ValueError(f'line {lineno}: duplicate observation')
                trial['observed'] = data
            else:
                observed = trial['observed']
                verdict = data.get('result')
                if trial['verdict'] is not None or observed is None or verdict not in ('PASS', 'FAIL', 'INCONCLUSIVE') or not data.get('reason', '').strip():
                    raise ValueError(f'line {lineno}: invalid/duplicate verdict')
                if verdict == 'PASS':
                    valid = any(sample.get('target') is True and sample.get('roll') == 'CHASE'
                                and 'iron_pickaxe' in sample.get('offhand', '')
                                for sample in trial['samples'])
                    success = observed.get('crossed') is True or protected(test) and observed.get('fled') is True
                    if (not valid or observed.get('problem') or not success or observed.get('collision_checked') is not True
                            or test == 'solid' and observed.get('crossed') is True):
                        raise ValueError(f'line {lineno}: PASS without valid pursuit/success evidence')
                    counts[test] += 1
                elif verdict == 'FAIL':
                    failures.append(dict(attempt=number, test=test, reason=data['reason']))
                trial['verdict'] = verdict
        elif kind in ('posture_gap', 'posture_request'):
            # TEST-0028 diagnostics are evidence, never substitutes for pursuit/sample/verdict.
            trial = attempts.get(number)
            if (trial is None or trial['test'] != test or trial['observed'] is not None
                    or type(row.get('tick')) is not int or not 0 <= row['tick'] <= 600
                    or not isinstance(data.get('state'), str)):
                raise ValueError(f'line {lineno}: posture trace outside active trial')
            if kind == 'posture_gap' and type(data.get('gap')) is not int:
                raise ValueError(f'line {lineno}: invalid posture gap')
            if kind == 'posture_request' and (not isinstance(data.get('requested'), str)
                                             or not isinstance(data.get('source'), str)):
                raise ValueError(f'line {lineno}: invalid posture request')
        elif kind == 'restore':
            if not prepared:
                raise ValueError(f'line {lineno}: restore without prepare')
            restored = data.get('player_restored') is True and data.get('pending') is False
        else:
            raise ValueError(f'line {lineno}: unknown event {kind}')
    if not prepared:
        raise ValueError('missing prepare')
    missing = {case: max(0, (3 if case in MAIN else 1) - count) for case, count in counts.items()}
    missing = {case: n for case, n in missing.items() if n}
    unassessed = [n for n, trial in attempts.items() if trial['verdict'] is None]
    status = 'FAIL' if failures else 'COMPLETE' if restored and not missing and not unassessed else 'INCOMPLETE'
    return dict(status=status, pass_counts=counts, missing=missing, failures=failures,
                unassessed=unassessed, restored=restored, attempts=len(attempts))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('report', type=Path)
    args = parser.parse_args()
    try:
        result = summarize(args.report)
    except (OSError, ValueError, KeyError, TypeError) as ex:
        print(json.dumps(dict(status='INVALID', error=str(ex)), ensure_ascii=False, indent=2))
        return 1
    print(json.dumps(result, ensure_ascii=False, indent=2))
    return 0 if result['status'] == 'COMPLETE' else 1 if result['status'] == 'FAIL' else 2


if __name__ == '__main__':
    raise SystemExit(main())
