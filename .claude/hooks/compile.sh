#!/bin/sh
# After every change to a Java file: compile, and give Claude the errors.
grep -q '"file_path": *"[^"]*\.java"' || exit 0
cd "$CLAUDE_PROJECT_DIR" || exit 2
if ! out=$(./mvnw -q compile 2>&1); then
  echo "$out" | grep ERROR | head -5 >&2
  exit 2
fi
