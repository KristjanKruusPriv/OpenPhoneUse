import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

if __package__:
    from . import run
else:
    import run


class ResumeTest(unittest.TestCase):
    def test_resume_checks_model_before_writing(self):
        with tempfile.TemporaryDirectory() as directory, patch.object(run, "lock_device"), \
                patch.object(run, "check_screen_capture"), patch.object(run, "device_capabilities", set), \
                patch.object(run, "run_task") as task, patch.object(run, "write_report", return_value={}):
            meta = Path(directory, "run.json")
            results = Path(directory, "results.json")
            rows = [{"id": "wiki-tallest", "verdict": "graded"}]
            results.write_text(json.dumps({"results": rows}))
            meta.write_text('{"model":"A"}')
            argv = ["run.py", "--suite", "v2", "--out", directory, "--resume", "wiki-tallest"]
            for flags in (["--model", "B"], []):
                with patch("sys.argv", argv + flags), self.assertRaises(SystemExit) as error:
                    run.main()
                self.assertEqual(2, error.exception.code)
                self.assertEqual('{"model":"A"}', meta.read_text())
                self.assertEqual({"results": rows}, json.loads(results.read_text()))
            with patch("sys.argv", argv + ["--model", "A"]):
                run.main()
            task.assert_not_called()
            self.assertEqual("A", json.loads(meta.read_text())["model"])
