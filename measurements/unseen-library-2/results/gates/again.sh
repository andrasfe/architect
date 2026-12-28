S=/private/tmp/claude-501/s/216916903410/scratchpad; cd $S/gate/$1/architect; cp ~/architect/architect/*.py architect/
python3 -m architect --run runs/minimal-json check N0 --json > ../check2.json 2> ../check2.err; echo "$1 exit $?"
