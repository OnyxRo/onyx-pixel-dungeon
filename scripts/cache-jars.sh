#!/usr/bin/env bash
# Prints the jars in Gradle's cache, only the newest version of each library.
# Building the original mods fills the cache with older libGDX and LWJGL versions (gdx 1.9 to 1.13),
# and with every version on the classpath javac picked old classes and the compile failed (2026-11-15).
# The game uses the newest of each, so older folders are left out.
C=~/.gradle/caches/modules-2/files-2.1
find "$C" -name '*.jar' ! -name '*sources*' 2>/dev/null \
 | awk -F/ '{ print $(NF-4) "/" $(NF-3) "\t" $(NF-2) "\t" $0 }' \
 | sort -t$'\t' -k1,1 -k2,2V \
 | awk -F'\t' '{ ver[$1]=$2; line[NR]=$0 } END { for (i=1;i<=NR;i++) { split(line[i], f, "\t"); if (ver[f[1]]==f[2]) print f[3] } }'
