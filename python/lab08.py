"""Lab 8: Claude Code reviews a pull request, with nobody watching.

python lab08.py            two files, each reviewed alone, then one look across both
python lab08.py --limit    the review runs out of turns. What does your pipeline say?
python lab08.py --again    a new commit: report only what is new or still there
Add --live to use Claude, on your own API credit.
"""
import importlib.util
import json
import os
import pathlib
import subprocess
import sys
import tempfile

import claude_agent_sdk

from standin import StandIn, call, say

ROOT = pathlib.Path(__file__).resolve().parent.parent
BUNDLED = pathlib.Path(claude_agent_sdk.__file__).parent / "_bundled" / "claude"
SAMPLE = ROOT / "ci/sample"
FILES = ["RefundRules.java", "RefundDesk.java"]
spec = importlib.util.spec_from_file_location("gate", ROOT / "ci/gate.py")
gate = importlib.util.module_from_spec(spec)
spec.loader.exec_module(gate)

BOUNDARY = {"file": "RefundRules.java", "line": 8, "severity": "major", "pattern": "boundary-check",
            "what": "Exactly 48 hours gets 50%. The comment says 48 or more gets 100%.", "fix": "Use hoursBefore >= 48."}
UNITS = {"file": "RefundDesk.java", "line": 12, "severity": "blocker", "pattern": "unit-mismatch",
         "what": "refund() returns paise, payBack() wants rupees. 18,500 rupees becomes 18,50,000.",
         "fix": "Return rupees from refund(), and convert at the payment partner."}


def found(*findings):
    return call(("StructuredOutput", {"findings": list(findings)}))


def review(task, names, api=None, earlier=None, **limits):
    """Runs ci/review.sh the way the pipeline does. Returns the result file."""
    result = tempfile.mktemp(suffix=".json")
    env = dict(os.environ, CLAUDE=str(BUNDLED), **{k: str(v) for k, v in limits.items()})
    if api:
        env.update(api.env())
    diff = "\n".join(f"--- new file {n}\n" + (SAMPLE / n).read_text() for n in names)
    subprocess.run(["sh", "ci/review.sh", result, task] + ([earlier] if earlier else []),
                   cwd=ROOT, input=diff, text=True, env=env, stderr=subprocess.DEVNULL)
    return result


def report(title, results):
    code, text, findings = gate.verdict(results)
    print(title)
    for f in findings:
        print(f"  {f['severity']:8} {f['file']}:{f['line']}  {f['what']}")
    print(f"  {text}  (exit code {code})\n")
    return code, findings


def three_passes(api=None):
    one_by_one = [review(f"Review only {n}. Look for problems inside this file.", [n], api) for n in FILES]
    across = review("Review how these files work together: units, order of calls, what one expects from the other. "
                    "Don't repeat problems inside a single file.", FILES, api)
    return one_by_one, across


def out_of_turns(api=None):
    return review("Review this change.", FILES, api, MAX_TURNS=3)


LOOKS_FOREVER = [call(("Read", {"file_path": str(SAMPLE / FILES[0])}))] * 9


def main(args):
    live = "--live" in args
    if not live:
        print("OFFLINE: the reviewer's findings were written in advance. Claude Code, the limits and the gate are real.\n")
    if "--limit" in args:
        api = None if live else StandIn({"main": LOOKS_FOREVER})
        result = out_of_turns(api)
        raw = json.load(open(result))
        print(f"what came back: subtype={raw['subtype']}, is_error={raw['is_error']}, structured_output={raw.get('structured_output')}\n")
        naive = len((raw.get("structured_output") or {}).get("findings", []))
        print(f"A careless pipeline counts findings:\n  {naive} problems found. PASS\n")
        report("Our gate:", [result])
    elif "--again" in args:
        earlier = tempfile.mktemp(suffix=".json")
        pathlib.Path(earlier).write_text(json.dumps([BOUNDARY, UNITS], indent=1))
        api = None if live else StandIn({"main": [found(UNITS), say("done")]})
        result = review("Review this change.", FILES, api, earlier)
        report("Second commit. The boundary check is fixed, the units are not:", [result])
    else:
        api = None if live else StandIn({"main": [found(BOUNDARY), say("done"), found(), say("done"), found(UNITS), say("done")]})
        one_by_one, across = three_passes(api)
        report("Pass 1, each file on its own:", one_by_one)
        report("Pass 2, across the files:", [across])
        report("Together:", one_by_one + [across])


if __name__ == "__main__":
    main(sys.argv[1:])
