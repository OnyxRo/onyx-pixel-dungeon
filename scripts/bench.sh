#!/usr/bin/env bash
# scripts/bench.sh <key> [--keep]
#
# Ports a mod that was already done by hand, with tonight's tools, and scores the result against
# the hand port. The score that matters is manual steps left, not classes landed.
#
# Bench mods are picked by BASE VERSION, not by convenience: a 3.2.0 mod has no old API in it, so a
# bench made only of new mods measures nothing (build/pipeline/shim-results.md).
#   torment   base 0.6.2e   old API, 28 items and 4 mobs   commits a513544c 944a3ec3
#   shutter   base 2.5.4    weapons and an enchantment     commit  847a2640
#   pushpull  base 3.2.0    items plus a hero class        commits ba7afd16 5e6a97a8
#
# Writes build/pipeline/bench-<key>.md and appends a row to build/pipeline/PROGRESS.md.
# Never touches the main working tree, never commits, never runs gradle, never opens a window.
set -u
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
KEY="${1:-}"
KEEP="${2:-}"
[ -z "$KEY" ] && { sed -n '2,14p' "$0"; exit 1; }
cd "$ROOT"

case "$KEY" in
  torment)  COMMITS="a513544c 944a3ec3" ;;
  shutter)  COMMITS="847a2640" ;;
  pushpull) COMMITS="ba7afd16 5e6a97a8" ;;
  thief)    COMMITS="6a34f0d9" ;;
  *) echo "no hand port recorded for $KEY, add its commits to scripts/bench.sh"; exit 1 ;;
esac
FIRST="$(echo "$COMMITS" | awk '{print $1}')"
WT="$ROOT/build/bench/$KEY"
OUT="$ROOT/build/pipeline/bench-$KEY.md"
mkdir -p "$ROOT/build/bench" "$ROOT/build/pipeline"

# what the hand port landed, read before the worktree exists
EXPECT="$ROOT/build/bench/$KEY-expected.txt"
: > "$EXPECT"
for c in $COMMITS; do git show --name-only --pretty=format: "$c" ; done \
  | grep -E '\.java$' | sed 's#.*/##; s#\.java$##' | sort -u > "$EXPECT"
EXP_N=$(grep -c . "$EXPECT")

# 1. worktree at the parent of the first hand port commit, so the mod's content is absent
if [ ! -d "$WT" ]; then
  git worktree add --detach "$WT" "$FIRST^" >/dev/null 2>&1 || { echo "worktree failed"; exit 1; }
fi
# 2. a worktree from an old commit has none of the new tools, so take them from main
( cd "$WT" && git checkout main -- scripts .claude >/dev/null 2>&1 )
mkdir -p "$WT/build/survey"
cp "$ROOT/build/survey/$KEY.json" "$WT/build/survey/" 2>/dev/null
cp "$ROOT/build/survey/$KEY.md" "$WT/build/survey/" 2>/dev/null

# 3. run the tool under test. Python needs a Windows path, bash hands out /c/Users/...
WTW="$(cygpath -w "$WT" 2>/dev/null || echo "$WT")"
START=$(date +%s)
python -I scripts/auto-port.py "$KEY" --root "$WTW" > "$ROOT/build/bench/$KEY-run.log" 2>&1
RC=$?
SECS=$(( $(date +%s) - START ))

# 4. score it
LANDED=$(cd "$WT" && git status --porcelain --untracked-files=all -- core | grep -E '\.java$' \
         | sed 's#.*/##; s#\.java$##' | sort -u > "$ROOT/build/bench/$KEY-landed.txt"; \
         grep -c . "$ROOT/build/bench/$KEY-landed.txt")
BOTH=$(comm -12 "$EXPECT" "$ROOT/build/bench/$KEY-landed.txt" | grep -c .)
MISSING=$(comm -23 "$EXPECT" "$ROOT/build/bench/$KEY-landed.txt" | tr '\n' ' ')
EXTRA=$(comm -13 "$EXPECT" "$ROOT/build/bench/$KEY-landed.txt" | tr '\n' ' ')
LASTLOG=$(ls -1t "$WT"/build/"$KEY"/round*.log 2>/dev/null | head -1)
ERRS=0
[ -n "${LASTLOG:-}" ] && ERRS=$(grep -cE '\.java:[0-9]+: error: ' "$LASTLOG")
TESTS="not run (does not compile)"
if [ "$ERRS" = "0" ] && [ -n "${LASTLOG:-}" ]; then
  ( cd "$WT" && FAST=1 bash scripts/check.sh > "$ROOT/build/bench/$KEY-check.log" 2>&1 )
  if grep -qiE 'all .*passed|OK, no errors|BUILD SUCCESS' "$ROOT/build/bench/$KEY-check.log"; then TESTS=pass; else TESTS=fail; fi
fi
STRINGS=$( (grep -ciE 'missing|no english' "$WT/build/$KEY/props.log" 2>/dev/null || true) | head -1 )
[ -z "$STRINGS" ] && STRINGS=0

{
  echo "# Bench $KEY, $(date '+%Y-%m-%d %H:%M')"
  echo
  echo "Hand port: $COMMITS. Worktree at \`$FIRST^\`, tools from main. Took ${SECS}s, auto-port exit $RC."
  echo
  echo "| measure | value |"
  echo "| --- | --- |"
  echo "| classes the hand port landed | $EXP_N |"
  echo "| classes auto-port landed | $LANDED |"
  echo "| of those, the same class | $BOTH |"
  echo "| compile errors left | $ERRS |"
  echo "| tests | $TESTS |"
  echo "| string lines flagged | $STRINGS |"
  echo
  echo "Missing against the hand port: ${MISSING:-none}"
  echo
  echo "Extra that the hand port did not have: ${EXTRA:-none}"
  echo
  echo "Full report from the tool under test: \`build/bench/$KEY-run.log\` and \`$WT/build/$KEY/autoport.md\`."
} > "$OUT"

MANUAL="$ERRS compile errors, $(( EXP_N - BOTH )) classes left for a human"
BASE=$(python -I -c "import json,sys;print(json.load(open(sys.argv[1],encoding='utf-8')).get('base','?'))" "$ROOT/build/survey/$KEY.json" 2>/dev/null || echo "?")
PROG="$ROOT/build/pipeline/PROGRESS.md"
grep -q '^## Bench scorecard' "$PROG" 2>/dev/null || printf '
## Bench scorecard

One row per `scripts/bench.sh` run. Keys are picked for a spread of Shattered bases.

| key | base | landed/expected | compiles | tests | strings flagged | seconds | manual steps left |
| --- | --- | --- | --- | --- | --- | --- | --- |
' >> "$PROG"
printf '| %s | %s | %s/%s | %s | %s | %s | %s | %s |
' "$KEY" "$BASE" "$BOTH" "$EXP_N" \
  "$( [ "$ERRS" = 0 ] && echo yes || echo "no ($ERRS)")" "$TESTS" "$STRINGS" "$SECS" "$MANUAL" >> "$PROG"

cat "$OUT"
[ "$KEEP" = "--keep" ] || git worktree remove --force "$WT" >/dev/null 2>&1
exit 0
