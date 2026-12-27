#!/bin/sh
# Uses python/.venv, and makes it the first time (downloads the Claude Agent SDK, free)
cd "$(dirname "$0")"
if [ ! -x .venv/bin/python ]; then
  echo "First run: setting up Python..."
  python3 -m venv .venv && .venv/bin/python -m pip install -q -r requirements.txt || exit 1
fi
exec .venv/bin/python "$@"
