#!/usr/bin/env bash
# One command to check the game. Compiles, then runs the headless tests, with no window.
#
#   scripts/check.sh                 compile, WorldShuffleTest on 150 seeds, MobArenaTest on every ported monster
#   scripts/check.sh --new           same but MobArenaTest only covers monsters changed since the last commit
#   scripts/check.sh --seeds 1000    more seeds for the world test (the release workflow uses 1000)
#   scripts/check.sh Kobold Spitter  MobArenaTest on just those classes
#   scripts/check.sh --quick         compile and MobArenaTest only, skips the world test
#
# Full output goes to build/check.log, only a short summary is printed. Exit code is 0 when
# everything passed. Libraries come from Gradle's cache, or from an official Shattered jar if
# SHATTERED_JAR is set (as in the cloud setup).
set -u
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
SEEDS=150; QUICK=0; MOBS=()
while [ $# -gt 0 ]; do
  case "$1" in
    --seeds) SEEDS="$2"; shift ;;
    --quick) QUICK=1 ;;
    --new) MOBS=(--new) ;;
    --write-baseline) MOBS=(--write-baseline) ;;
    *) MOBS+=("$1") ;;
  esac
  shift
done
[ ${#MOBS[@]} -eq 0 ] && MOBS=(--all)

mkdir -p build
LOG="$ROOT/build/check.log"; : > "$LOG"
# build/check.done is written once, when the run ends however it ends, with the exit code in it.
# Start a long run in the background and wait on this one file instead of polling build/check.log
# (2026-11-19, an agent spent 25 tool calls tailing the log)
DONE="$ROOT/build/check.done"; rm -f "$DONE"
trap 'echo "check.sh finished, exit $?" > "$DONE"' EXIT
SEP=":"; W() { printf '%s' "$1"; }
case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) SEP=";"; W() { cygpath -w "$1"; } ;; esac

say() { echo "$@" | tee -a "$LOG"; }

# 1. compile
say "== compile"
if [ -n "${FAST:-}" ]; then
  #FAST=1 scripts/check.sh uses the classes scripts/cyc.sh (plain javac) built in build/fast, no Gradle.
  #Use it when Gradle's daemon is busy or stuck, or several worktrees compile at once.
  bash scripts/fastjavac.sh > build/fast.log 2>&1
  grep -q "error:" build/fast.log && { say "compile FAILED, see build/fast.log"; grep -m8 "error:" -A2 build/fast.log; exit 1; }
  JARS=""
  while IFS= read -r j; do JARS="$JARS$(W "$j")${SEP}"; done < <(bash scripts/cache-jars.sh)
  CP="$(W "$ROOT/build/fast")${SEP}${JARS}"
  ASSETS="$ROOT/core/src/main/assets"
elif [ -n "${SHATTERED_JAR:-}" ]; then
  scripts/compile.sh "$SHATTERED_JAR" build/javac >> "$LOG" 2>&1 || { say "compile FAILED, see build/check.log"; grep -m5 "error:" "$LOG"; exit 1; }
  CLASSES="$ROOT/build/javac/classes"; LIBS="$ROOT/build/javac/lib/libs.jar"; ASSETS="$CLASSES"
  CP="$(W "$CLASSES")${SEP}$(W "$LIBS")"
else
  ./gradlew.bat --console=plain -q core:compileJava >> "$LOG" 2>&1 || ./gradlew --console=plain -q core:compileJava >> "$LOG" 2>&1 \
    || { say "compile FAILED, see build/check.log"; grep -m8 "error:" -A2 "$LOG"; exit 1; }
  JARS=""
  while IFS= read -r j; do JARS="$JARS$(W "$j")${SEP}"; done < <(bash scripts/cache-jars.sh)
  CP="$(W "$ROOT/core/build/classes/java/main")${SEP}$(W "$ROOT/SPD-classes/build/classes/java/main")${SEP}${JARS}"
  ASSETS="$ROOT/core/src/main/assets"
fi
say "compiled"

# the classpath is too long for one command line once Gradle's cache holds several lwjgl versions, so it goes in an argument file
cpargs() { printf '%s\n' '-cp' "\"$(printf '%s' "$2" | sed 's/\\/\\\\/g')\"" > "$1"; }

# 2. compile the tests
TESTOUT="$ROOT/build/test"; rm -rf "$TESTOUT"; mkdir -p "$TESTOUT"
cpargs "$ROOT/build/cp-javac.args" "$CP"
javac -nowarn -encoding UTF-8 @"$(W "$ROOT/build/cp-javac.args")" -d "$(W "$TESTOUT")" scripts/test/*.java >> "$LOG" 2>&1 \
  || { say "test compile FAILED"; grep -m8 "error:" -A2 "$LOG"; exit 1; }
TCP="$(W "$TESTOUT")${SEP}${CP}"
cpargs "$ROOT/build/cp-run.args" "$TCP"

FAIL=0
run() { # name, class, args...
  local name="$1"; shift
  say "== $name"
  SEG_START=$(( $(wc -l < "$LOG") + 1 ))
  ( cd "$ASSETS" && java -Dsrc.root="$(W "$ROOT")" -Dmob.baseline="$(W "$ROOT/scripts/test/mob-baseline.txt")" @"$(W "$ROOT/build/cp-run.args")" "$@" ) >> "$LOG" 2>&1
  local rc=$?
  [ $rc -ne 0 ] && FAIL=1
  return $rc
}

#the final fight, pillars, purple roar and horde, split head and every file attack, saves and the death
run "CthulhuFightTest" CthulhuFightTest; rc=$?
tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|HORDE|SUMMARY cthulhu|\[seed)" | tail -30 | sed 's/^/  /'
[ $rc -eq 0 ] && say "  passed" || say "  FAILED"

#the real-time fight in the eye room, played by four kinds of player
run "CthulhuDodgeTest" CthulhuDodgeTest; rc=$?
tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY cthulhu|sees|stands|circles)" | sed 's/^/  /'
[ $rc -eq 0 ] && say "  passed" || say "  FAILED"

#everything that can be saved comes back from a save with the same values
run "SaveRoundTripTest" SaveRoundTripTest; rc=$?
tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY saves)" | tail -12 | sed 's/^/  /'
[ $rc -eq 0 ] && say "  passed" || say "  FAILED"

#every status effect has a name and a description, and works on the hero, on a monster and after a reload
run "BuffTest" BuffTest; rc=$?
tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY buffs)" | tail -12 | sed 's/^/  /'
[ $rc -eq 0 ] && say "  passed" || say "  FAILED"

#every item, monster, plant, trap, talent and ability has a name and a description with no holes in it
run "TextTest" TextTest; rc=$?
tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY text)" | tail -12 | sed 's/^/  /'
[ $rc -eq 0 ] && say "  passed" || say "  FAILED"

#every message the code asks for is in the message files
say "== missing-text"
if python -I scripts/missing-text.py > build/missing-text.out 2>&1; then say "  passed"; else tail -12 build/missing-text.out | sed 's/^/  /'; say "  FAILED"; FAIL=1; fi

#every catalog item has a picture on the item sheet, a missing one crashes the journal
run "ItemSpriteTest" ItemSpriteTest; rc=$?
tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY item)" | tail -12 | sed 's/^/  /'
[ $rc -eq 0 ] && say "  passed" || say "  FAILED"

#every sprite asks only for frames its picture has, a bad one crashes the game when the monster is made
say "== sprite frames"
python -I scripts/check-sprites.py 2>&1 | grep -E "^(.*\.java:|SUMMARY)" | sed 's/^/  /' | tail -12
python -I scripts/check-arena-text.py 2>&1 | grep -E "^(MISSING|SUMMARY)" | sed 's/^/  /' | tail -12
[ "${PIPESTATUS[0]}" -eq 0 ] && say "  passed" || { say "  FAILED"; FAIL=1; }

#world tile sheets need see-through wall overhangs, solid ones hide the floor along every wall (and the stairs there)
say "== wall overhangs"
python -I scripts/fix-overhangs.py --check 2>&1 | sed 's/^/  /' | tail -12
[ "${PIPESTATUS[0]}" -eq 0 ] && say "  passed" || { say "  FAILED"; FAIL=1; }

#musicimplant, Music Implant SPD's light, horror, satiation and perk modes. Runs in --quick too
run "MusicImplantTest" MusicImplantTest; rc=$?
tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|HEADLESS|SUMMARY musicimplant)" | tail -12 | sed 's/^/  /'
[ $rc -eq 0 ] && say "  passed" || { say "  FAILED"; FAIL=1; }

#toocruel, every Too Cruel PD mode on its own, floors, monsters, blows, a death, save and reload. Runs in --quick too
run "TooCruelTest" TooCruelTest; rc=$?
tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|INFO mode|SUMMARY toocruel)" | tail -14 | sed 's/^/  /'
[ $rc -eq 0 ] && say "  passed" || say "  FAILED"

#toocruelold, No Rest for the Wicked, each of its 17 weapon curses rolled, swung at monsters, a kill, save and reload. Runs in --quick too
run "NoRestCursesTest" NoRestCursesTest; rc=$?
tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|INFO curse|SUMMARY norest)" | tail -12 | sed 's/^/  /'
[ $rc -eq 0 ] && say "  passed" || { say "  FAILED"; FAIL=1; }

#Shittened PD item skins, every skin's picture, strings and save, the paint rules and the journal. Runs in --quick too
run "SkinPaintTest" SkinPaintTest; rc=$?
tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|info skins|SUMMARY skins)" | tail -10 | sed 's/^/  /'
[ $rc -eq 0 ] && say "  passed" || { say "  FAILED"; FAIL=1; }

if [ $QUICK -eq 0 ]; then
  run "WorldShuffleTest ($SEEDS seeds)" WorldShuffleTest "$SEEDS"; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|floors generated|ported monsters)" | tail -6 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #Experienced PD's perks, the parts that need no window
  run "PerksTest" PerksTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY perks)" | tail -8 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #Transformation's Scroll of Extraction, and that ordinary upgrades are untouched by its bookkeeping
  run "ExtractionTest" ExtractionTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|info|SUMMARY extraction)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #the Reason pieces of Transformation PD (Tincture, Ritual Dagger) that work without its hero class
  run "ReasonTest" ReasonTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY reason)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #Ryuse's extra equipment slots, saving, old saves, rings, artifacts and armor in them
  run "ExtraSlotsTest" ExtraSlotsTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY extraslots)" | tail -8 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #Greedy's Shiva bangle, its extra weapon hands and the multi wielding attack
  run "MultiWieldTest" MultiWieldTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY multiwield)" | tail -8 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #side branches (Thieves Guild, Ice Caves), every transition must lead somewhere and back
  run "BranchLevelTest" BranchLevelTest 12; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY branch)" | tail -8 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #the boss crawl, every stop must build the boss the Pick a boss list names
  #tower defense mode, start a run, place a tower, play a wave, save and reload, win, next arena
  run "TowerDefenseTest" TowerDefenseTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY tower defense)" | tail -8 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  run "BossCrawlTest" BossCrawlTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY boss crawl)" | tail -8 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #the Diamond Knight's portal, floor 10 branch 4 must be the mimic maze with five mimics in reach
  run "MimicMazeTest" MimicMazeTest 8; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY maze)" | tail -8 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #the hero classes of Transformation PD (Friar, Slime Girl, Ninja, DM400, Princess), text, talents, subclasses, abilities
  run "TransformationHeroesTest" TransformationHeroesTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #tower, Tower PD's Necromancer, Tank and Priest, with their starting hero spells
  run "TowerHeroesTest" TransformationHeroesTest NECROHERO TANK TOWERPRIEST; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #bluearchive, Blue Archive PD's nine students
  run "BlueArchiveHeroesTest" TransformationHeroesTest BA_ARIS BA_NONOMI BA_MIYAKO BA_HOSHINO BA_SHIROKO BA_NOA BA_MIYU BA_YUZU BA_IZUNA; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #xun, Xun's PD's Explorer, Wraith and Engineer
  run "XunHeroesTest" TransformationHeroesTest EXPLORER WRAITH ENGINEER; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #reremixed, Re-Remixed Dungeon's Elf, Necromancer and Gnoll, their skills and the town layout mode
  run "RemixedHeroesTest" TransformationHeroesTest ELF NECROMANCER GNOLL; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  run "RemixedTest" RemixedTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY remixed)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #ringed, Ringed PD's Traveler, the gnosis eye, elemental skills and reactions, the ring of Nahida
  run "TravelerTest" TravelerTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY traveler)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #fellow, Fellow PD's Chief and Magician, their talents, the start kit and Crazy Plants
  run "FellowHeroesTest" FellowHeroesTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY fellow)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #ringed, Ringed PD's Hacker, its hacks, subclasses, Broadcast Storm and the Threshold Line challenge
  run "HackerHeroesTest" TransformationHeroesTest HACKER; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  run "HackerTest" HackerTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY hacker)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #scorched, Scorched PD's Heretic, his curses, subclasses and talents
  run "HereticHeroesTest" TransformationHeroesTest HERETIC; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  run "HereticTest" HereticTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY heretic)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #scorched, Scorched PD's Troll
  run "TrollHeroesTest" TransformationHeroesTest TROLL; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  run "TrollTest" TrollTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY troll)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #scorched, Scorched PD's Alchemist
  run "AlchemistHeroesTest" TransformationHeroesTest SC_ALCHEMIST; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  run "AlchemistTest" AlchemistTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY alchemist)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #scorched, Scorched PD's Elementalist
  run "ElementalistHeroesTest" TransformationHeroesTest SC_ELEMENTALIST; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  run "ElementalistTest" ElementalistTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY elementalist)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #satori, Satori PD's Flandre Scarlet
  run "FlandreHeroesTest" TransformationHeroesTest FLANDRE; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  run "FlandreTest" FlandreTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY flandre)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #serenity, Serenity PD's Cleric
  run "SerenityHeroesTest" TransformationHeroesTest SR_CLERIC; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  run "SerenityTest" SerenityTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY serenity)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #added, Added PD's DM-301
  run "AddedHeroesTest" TransformationHeroesTest ADD_DM; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #lustrous, Lustrous PD's four reworked heroes
  run "LustrousHeroesTest" TransformationHeroesTest LU_WARRIOR LU_MAGE LU_ROGUE LU_HUNTRESS; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #rescue, Pixel Dungeon Rescue's game modes
  run "RescueTest" RescueTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY rescue)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #thief, Thief PD's Thieves Only mode
  run "ThiefModeTest" ThiefModeTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY thief)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #shutter, Shutter PD's weapons, blocking and sacrifice prizes
  run "ShutterTest" ShutterTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY shutter)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #pushpull, Pushpull PD's items
  run "PushpullTest" PushpullTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY pushpull)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #smashed, Smashed PD's Smashed Souls mode, the wallet and the soul shop
  run "SmashedTest" SmashedTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY smashed)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #prismatic, Prismatic PD's wands and ring statue
  run "PrismaticTest" PrismaticTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY prismatic)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #pushpull, the Pusher hero class
  run "PusherHeroesTest" TransformationHeroesTest PUSHER; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  run "PusherTest" PusherTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY pusher)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #torment, Torment PD's Archer
  run "TormentHeroesTest" TransformationHeroesTest TM_ARCHER; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  run "TormentArcherTest" TormentArcherTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY tormentarcher)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #ech, Ech PD's Adventurer
  run "EchHeroesTest" TransformationHeroesTest ECH_ADVENTURER; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|LIMIT|SUMMARY Transformation)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  run "EchAdventurerTest" EchAdventurerTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY ech adventurer)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #ech, Ech PD's game modes, champion kinds and abyssal nightmare
  run "EchTest" EchTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY ech)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #xun, the talents wired into shared code (debuffs, traps, bombs, food, sleep, wells)
  run "XunTalentsTest" XunTalentsTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY xun)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #rearranged, the six hero classes of Re-ARranged PD, text, talents, subclasses, abilities
  run "RearrangedHeroesTest" RearrangedHeroesTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY rearranged)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #rearranged, its five challenges and the Re-ARranged heroes option
  run "RearrangedChallengesTest" RearrangedChallengesTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY rearranged)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #polished, Honeyed Meat, the Polished PD changes option, Brittle, Electrified, blast trap, Well of Change
  run "PolishedTest" PolishedTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|HEADLESS|SUMMARY polished)" | tail -10 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #every hero class has a hero select icon and a splash picture
  run "HeroArtTest" HeroArtTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY heroart)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #a copy from GitHub plays plain Shattered until Yog is beaten, 10 seeds of 26 floors with nothing from the mods
  run "LockedModeTest" LockedModeTest 10; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|STRAY|LockedModeTest)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #game modes, Half PD, Even Shorter PD, Radar's playstyles and seed search, Custom PD's starting kits
  run "GameModesTest" GameModesTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|INFO radar|SUMMARY gamemodes)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #bluearchive and rebluearchive, the Students Only modes, the students' badges, the punching bag on floor 26
  run "BlueArchiveModesTest" BlueArchiveModesTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY bluearchive)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #rearranged, the Re-ARranged heroes option, its rework of Shattered's six heroes
  run "RearrangedReworkTest" RearrangedReworkTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY rearranged)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #deranged, DERanged PD's Rat King (every class at once), his talents, Omni-Ability, warp, its challenges and recipes
  run "DerangedTest" DerangedTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY deranged)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #Transformation PD's talent catalog and the Freeman, every catalog talent run through every hook
  run "TransformationCatalogTest" TransformationCatalogTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY Transformation)" | tail -14 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #transformation, the Necronomicon, its recipe, soul bound deaths and the wraiths it calls
  run "NecronomiconTest" NecronomiconTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY necronomicon)" | tail -10 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #elektro, Elektrocheckers PD's ancient runes from boss drop to use, its wells and its loot in the decks
  run "ElektroRunesTest" ElektroRunesTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY elektro)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #the Void trap floor, item infusion, the Gun and the Half Ripper quest
  run "DevotedLeftoversTest" DevotedLeftoversTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY devoted)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #Reforged's seven challenges, trial rooms, difficulty, Randomizer and Scroll of Decay
  run "ReforgedChallengeTest" ReforgedChallengeTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|info|SUMMARY reforged)" | tail -14 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #summoning, the Conjurer, staff minions and attunement, mana, soul spells, staffs in the loot
  run "SummoningTest" SummoningTest; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY summoning)" | tail -12 | sed 's/^/  /'
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
fi

# mod boss fights, walked through headless. Skipped in --quick runs, unless BOSS_ONLY names some arenas
# (BOSS_ONLY=ColdChest,CaveTwo FAST=1 scripts/check.sh --quick Mob1 Mob2 checks a boss batch in one short run)
if [ $QUICK -eq 0 ] || [ -n "${BOSS_ONLY:-}" ]; then
  #BOSS_ONLY=Void scripts/check.sh --new runs only the boss levels whose class name contains Void
  run "BossArenaTest" BossArenaTest ${BOSS_ONLY:-}; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|WARN|HEADLESS|SUMMARY boss)" | sed 's/^/  /' | tail -30
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
  #the same fights on floors loaded from a save
  run "BossArenaTest from a save" BossArenaTest ${BOSS_ONLY:-} reload; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|WARN|HEADLESS|SUMMARY boss)" | sed 's/^/  /' | tail -30
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
fi

# git-aware list of changed monster classes for --new is resolved inside MobArenaTest
run "MobArenaTest ${MOBS[*]}" MobArenaTest "${MOBS[@]}"; rc=$?
tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|WARN|SUMMARY)" | sed 's/^/  /' | tail -40
[ $rc -eq 0 ] && say "  passed" || say "  FAILED"

#the Randomizer, every one of its 150 changes switched on in turn for the 25 creatures it covers
RZ=(Rat Snake Gnoll Crab Swarm Slime Skeleton Thief DM100 Guard Necromancer Bat Brute RedShaman Spinner DM200 Ghoul FireElemental FrostElemental ShockElemental Warlock Monk Golem RipperDemon Succubus Eye Scorpio)
for RT in buff:1 buff:2 buff:3 nerf:1 nerf:2 nerf:3; do
  JAVA_TOOL_OPTIONS="-Drandomizer.test=$RT" run "MobArenaTest randomizer $RT" MobArenaTest "${RZ[@]}"; rc=$?
  tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|SUMMARY)" | sed 's/^/  /' | tail -6
  [ $rc -eq 0 ] && say "  passed" || say "  FAILED"
done

#items: --new checks changed ones, otherwise every catalog item (slow, mostly Shattered's own), so a full run uses --new too
if [ "${MOBS[0]}" = "--all" ]; then ITEMS=(--all); elif [ "${MOBS[0]}" = "--new" ]; then ITEMS=(--new); else ITEMS=("${MOBS[@]}"); fi
#ITEMS_ALL=1 scripts/check.sh runs every catalog item, use it once before a pull request
if [ -n "${ITEMS_ALL:-}" ]; then ITEMS=(--all); fi
run "ItemArenaTest ${ITEMS[*]}" ItemArenaTest "${ITEMS[@]}"; rc=$?
tail -n +$SEG_START "$LOG" | grep -E "^(FAIL|WARN|SUMMARY items)" | grep -v "monsters" | sed 's/^/  /' | tail -20
[ $rc -eq 0 ] && say "  passed" || say "  FAILED"

say "== full log: build/check.log"
exit $FAIL
