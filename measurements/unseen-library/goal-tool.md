
# How

Use architect, the tool in `architect/`. Read `architect/skills/architect/SKILL.md` first, then follow `architect/CLAUDE.md` and
`architect/AGENTS.md`. Run its commands from `architect/`, and make the run in `architect/runs/commons-csv`. Everything it needs
from you is yours to write: the boundary and root statements, the target design, the code. Runs of other libraries are in
`architect/runs` as examples.

* The pinned inputs are `https://repo1.maven.org/maven2/org/apache/commons/commons-csv/1.4/commons-csv-1.4.jar`, `-sources.jar`
  and `-test-sources.jar`. The tests also need the jars in `lib/`.
* Do not change architect itself, its rules or its state files.
* When the run is done, put the main sources that `architect assemble` writes into `src/main/java` here. Until then, put the
  sources of each state that architect has accepted there. Code that architect has not accepted does not go there.
* If the run ends in a way you cannot continue (budget, plateau, an error in architect), leave the last accepted state in
  `src/main/java` and say what happened.
