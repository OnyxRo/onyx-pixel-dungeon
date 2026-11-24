#!/usr/bin/env bash
cd /c/Users/onyxr/Documents/onyx-pixel-dungeon
B="$(cygpath -w "$PWD/build")"
rm -f build/balance-run.done
( JAVA_TOOL_OPTIONS=-Dbalance.shattered=true FAST=1 scripts/test-one.sh BalanceReport 100 "$B\balance-shpd.tsv" > build/balance-shpd.log 2>&1 ) &
FAST=1 scripts/test-one.sh BalanceReport 100 "$B\balance-all.tsv" > build/balance-all.log 2>&1
wait
FAST=1 scripts/test-one.sh FightReport "$B\balance-all.tsv" "$B\fight-all.tsv" > build/fight-all.log 2>&1
date > build/balance-run.done
