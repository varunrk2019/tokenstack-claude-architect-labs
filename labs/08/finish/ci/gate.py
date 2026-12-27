"""python3 ci/gate.py result.json ...   reads reviews and decides: pass, stop, or not reviewed."""
import json
import sys


def verdict(paths):
    findings = []
    for path in paths:
        try:
            with open(path) as f:
                result = json.load(f)
        except (OSError, ValueError):
            return 2, f"NOT REVIEWED: {path} holds no answer", []
        if result.get("is_error") or result.get("subtype") != "success":
            return 2, f"NOT REVIEWED: {result.get('subtype')}, {'; '.join(result.get('errors', []))}", []
        answer = result.get("structured_output")
        if answer is None:
            return 2, "NOT REVIEWED: the answer has no findings list", []
        findings += answer["findings"]
    seen, unique = set(), []
    for f in findings:
        key = (f["file"], f["line"], f["pattern"])
        if key not in seen:
            seen.add(key)
            unique.append(f)
    if any(f["severity"] == "blocker" for f in unique):
        return 1, "STOP: at least one blocker", unique
    return 0, f"PASS: reviewed, {len(unique)} finding(s), no blocker", unique


if __name__ == "__main__":
    code, text, found = verdict(sys.argv[1:])
    for f in found:
        print(f"{f['severity']:8} {f['file']}:{f['line']}  {f['what']}\n         fix: {f['fix']}")
    print(text)
    sys.exit(code)
