#!/bin/bash
# mkgif.sh framesdir fps out.gif [colors]
set -e
ffmpeg -v error -y -framerate $2 -i $1/f%04d.png -vf "split[a][b];[a]palettegen=max_colors=${4:-160}:stats_mode=full:reserve_transparent=0[p];[b][p]paletteuse=dither=none:diff_mode=rectangle" -loop 0 $3
ls -la $3
