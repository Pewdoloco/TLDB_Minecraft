"""Evidence regressions for TEST-0027. Synthetic logs never count as Minecraft runs."""
import json
import importlib.util
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('dweller_pilot_report', Path(__file__).with_name('dweller_pilot_report.py'))
pilot_report = importlib.util.module_from_spec(spec)
spec.loader.exec_module(pilot_report)
MAIN, CONTROLS, summarize = pilot_report.MAIN, pilot_report.CONTROLS, pilot_report.summarize


class EvidenceTests(unittest.TestCase):
    def run_rows(self, rows):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp) / 'fixture.jsonl'
            path.write_text(''.join(json.dumps(row) + '\n' for row in rows), encoding='utf-8')
            return summarize(path)

    def row(self, event, details, case=None, number=0, tick=40):
        return dict(event=event, test=case, attempt=number, tick=tick, details=details)

    def prepare(self):
        return [self.row('prepare', dict(window=600, cases=list(MAIN + CONTROLS)))]

    def trial(self, case, number, verdict='PASS'):
        return [self.row('start', {}, case, number),
                self.row('sample', dict(target=True, roll='CHASE', offhand='1 iron_pickaxe'), case, number),
                self.row('observed', dict(crossed=case != 'solid', fled=case == 'solid', problem='', collision_checked=True), case, number),
                self.row('verdict', dict(result=verdict, reason='fixture only'), case, number)]

    def test_prepare_alone_is_incomplete(self):
        self.assertEqual(self.run_rows(self.prepare())['status'], 'INCOMPLETE')

    def test_posture_trace_preserves_verdict_and_never_establishes_pursuit(self):
        rows = self.prepare() + self.trial('free', 1, 'INCONCLUSIVE')
        rows.insert(3, self.row('posture_gap', dict(state='CRAWLING', gap=0), 'free', 1))
        rows.insert(4, self.row('posture_request', dict(state='CRAWLING', requested='STANDING',
                              source='updateMovementPosture'), 'free', 1))
        self.assertEqual(self.run_rows(rows)['pass_counts']['free'], 0)
        rows[2]['event'] = 'posture_request'
        rows[2]['details'] = dict(state='STANDING', requested='STANDING', source='updateMovementPosture')
        rows[-1]['details']['result'] = 'PASS'
        with self.assertRaisesRegex(ValueError, 'valid pursuit'):
            self.run_rows(rows)

    def test_posture_trace_after_observation_is_rejected(self):
        rows = self.prepare() + self.trial('free', 1)
        rows.append(self.row('posture_gap', dict(state='STANDING', gap=3), 'free', 1))
        with self.assertRaisesRegex(ValueError, 'outside active trial'):
            self.run_rows(rows)

    def test_complete_requires_every_case_and_restore(self):
        rows = self.prepare()
        number = 0
        for case in CONTROLS + MAIN:
            for _ in range(3 if case in MAIN else 1):
                number += 1
                rows.extend(self.trial(case, number))
        self.assertEqual(self.run_rows(rows)['status'], 'INCOMPLETE')
        rows.append(self.row('restore', dict(player_restored=True, pending=False)))
        self.assertEqual(self.run_rows(rows)['status'], 'COMPLETE')

    def test_pass_without_valid_pursuit_is_invalid(self):
        rows = self.prepare() + self.trial('free', 1)
        rows[2]['details']['target'] = False
        with self.assertRaisesRegex(ValueError, 'valid pursuit'):
            self.run_rows(rows)

    def test_duplicate_verdict_cannot_inflate_count(self):
        rows = self.prepare() + self.trial('free', 1)
        rows.append(rows[-1])
        with self.assertRaisesRegex(ValueError, 'duplicate verdict'):
            self.run_rows(rows)

    def test_protected_block_failure_cannot_be_marked_pass(self):
        rows = self.prepare() + self.trial('free', 1)
        rows[-2]['details']['problem'] = 'protected block destroyed'
        with self.assertRaisesRegex(ValueError, 'valid pursuit'):
            self.run_rows(rows)

    def test_inconclusive_does_not_count_and_fail_stays_visible(self):
        rows = self.prepare() + self.trial('free', 1, 'INCONCLUSIVE') + self.trial('free', 2, 'FAIL')
        result = self.run_rows(rows)
        self.assertEqual(result['status'], 'FAIL')
        self.assertEqual(result['pass_counts']['free'], 0)
        self.assertEqual(len(result['failures']), 1)

    def test_case_before_control_rejected(self):
        with self.assertRaisesRegex(ValueError, 'free control'):
            self.run_rows(self.prepare() + self.trial('iron_door_closed', 1))

    def test_no_telemetry_is_not_a_pass(self):
        rows = self.prepare() + self.trial('free', 1)
        del rows[2]
        with self.assertRaisesRegex(ValueError, 'valid pursuit'):
            self.run_rows(rows)

    def test_intact_protected_door_with_fortress_flee_is_accepted(self):
        rows = self.prepare() + self.trial('free', 1) + self.trial('iron_door_closed', 2)
        rows[-2]['details'].update(crossed=False, fled=True)
        self.assertEqual(self.run_rows(rows)['pass_counts']['iron_door_closed'], 1)

    def test_crossing_solid_is_never_a_pass(self):
        rows = self.prepare() + self.trial('free', 1) + self.trial('solid', 2)
        rows[-2]['details'].update(crossed=True)
        with self.assertRaisesRegex(ValueError, 'valid pursuit'):
            self.run_rows(rows)


if __name__ == '__main__':
    unittest.main()
