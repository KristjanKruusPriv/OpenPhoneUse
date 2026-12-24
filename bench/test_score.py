"""Judge packets and comparison reports keep why a run stopped."""
import contextlib
import io
import json
from pathlib import Path
import tempfile
import unittest

if __package__:
    from .score import packets, report
else:
    from score import packets, report


class StopReasonTest(unittest.TestCase):
    def outputs(self, **fields):
        row = {"id": "demo", "prompt": "Test", "category": "chat", "difficulty": 1, "wall_s": 305, "model_turns": 1,
               "rubric": [{"id": "ok", "kind": "reply", "points": 1, "score": 0}], **fields}
        with tempfile.TemporaryDirectory() as directory, contextlib.redirect_stdout(io.StringIO()):
            run_dir, judge = Path(directory, "run"), Path(directory, "judge")
            run_dir.mkdir()
            (run_dir / "results.json").write_text(json.dumps({"results": [row]}), encoding="utf-8")
            packets([str(run_dir)], str(judge))
            report([str(run_dir)], None, str(judge / "report.md"))
            packet = (judge / "demo.md").read_text(encoding="utf-8")
            table = (judge / "report.md").read_text(encoding="utf-8")
        status = next(line for line in packet.splitlines() if line.startswith(("Stopped: ", "Timed out: ")))
        cell = next(line for line in table.splitlines() if line.startswith("| demo |"))
        return status, cell

    def test_recorded_stop_reason_is_kept(self):
        for reason in ("stalled", "capped", "env-crash"):
            with self.subTest(reason=reason):
                status, cell = self.outputs(stopped=reason)
                self.assertEqual(f"Stopped: {reason} · wall 305s · 1 model turns", status)
                self.assertEqual(f"| demo | 1 | 0 ({reason}) · 305s/1t |", cell)

    def test_completed_run_has_no_stop_marker(self):
        for fields in ({"stopped": None}, {}, {"timed_out": False}):
            with self.subTest(fields=fields):
                status, cell = self.outputs(**fields)
                self.assertEqual("Stopped: no · wall 305s · 1 model turns", status)
                self.assertEqual("| demo | 1 | 0 · 305s/1t |", cell)

    def test_older_results_keep_their_timeout_marker(self):
        status, cell = self.outputs(timed_out=True)
        self.assertEqual("Stopped: timeout · wall 305s · 1 model turns", status)
        self.assertEqual("| demo | 1 | 0 (timeout) · 305s/1t |", cell)


if __name__ == "__main__":
    unittest.main()
