"""python3 ci/gate.py result.json ...   reads reviews and decides: pass, stop, or not reviewed."""
import json
import sys


def verdict(paths):
    findings = []
    for path in paths:
        with open(path) as f:
            result = json.load(f)
        # TODO: did the review finish at all? If not, return 2, "NOT REVIEWED: why", []
        findings += (result.get("structured_output") or {}).get("findings", [])
    # TODO: two passes can report the same thing. Count it once.
    if any(f["severity"] == "blocker" for f in findings):
        return 1, "STOP: at least one blocker", findings
    return 0, f"PASS: reviewed, {len(findings)} finding(s), no blocker", findings


if __name__ == "__main__":
    code, text, found = verdict(sys.argv[1:])
    for f in found:
        print(f"{f['severity']:8} {f['file']}:{f['line']}  {f['what']}\n         fix: {f['fix']}")
    print(text)
    sys.exit(code)
