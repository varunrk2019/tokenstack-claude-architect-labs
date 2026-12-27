#!/bin/sh
# ci/review.sh result.json "what to look at" [earlier-findings.json]  < the diff
# Asks Claude Code for one review and saves the raw answer. ci/gate.py decides what it means.
result=$1; task=$2; earlier=$3
[ -n "$earlier" ] && task="$task
These were reported on an earlier commit. Report only new problems, and the ones below that are still there:
$(cat "$earlier")"

"${CLAUDE:-claude}" -p "$task" \
  --model claude-sonnet-5-6 \
  --append-system-prompt-file REVIEW.md \
  --tools "Read,Grep,Glob" --allowedTools "Read,Grep,Glob" --permission-mode dontAsk \
  --output-format json --json-schema "$(cat ci/findings.schema.json)" \
  --max-turns "${MAX_TURNS:-15}" --max-budget-usd "${MAX_USD:-0.50}" \
  > "$result"
echo "claude ended with exit code $?" >&2
