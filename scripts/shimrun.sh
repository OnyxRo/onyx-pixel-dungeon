#!/usr/bin/env bash
# scripts/shimrun.sh <label> <flags> <key>...   one copier measurement: copy, compile, report.
# Example: scripts/shimrun.sh setB-fixes "--renames --fixes" teller unist moonshine smashed daiduo
# Writes build/shimbench/<label>.log and prints only the report.
set -u
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
WT="$ROOT/build/shimbench/wt"
LABEL="$1"; FLAGS="$2"; shift 2
cd "$ROOT"
python -I scripts/shimbench.py copy "$WT" "$@" $FLAGS > "build/shimbench/$LABEL.copy.txt" 2>&1 || exit 1
tail -3 "build/shimbench/$LABEL.copy.txt"
( cd "$WT" && bash scripts/fastjavac.sh > "$ROOT/build/shimbench/$LABEL.log" 2>&1 )
python -I scripts/shimbench.py report "$WT" "build/shimbench/$LABEL.log" "--label=$LABEL"
