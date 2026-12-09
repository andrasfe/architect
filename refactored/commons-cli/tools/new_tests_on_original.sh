#!/bin/sh
# Run the new tests that state public behaviour (every class in src/test-new named *BehaviourTest,
# LegacyParsersTest, ModelTest) against the original Commons CLI 1.4 jar: they must pass there
# too, so that they pin 1.4's behaviour and not the refactoring's. FixedBehaviourTest and the
# tests of the new package-private parts are left out (they cannot hold on 1.4).
#   tools/new_tests_on_original.sh ORIGINAL_JAR
set -e
JAR=$1
HERE=$(cd "$(dirname "$0")/.." && pwd)
JU=$(find ~/.m2 -name junit-4.12.jar | head -1)
HC=$(find ~/.m2 -name hamcrest-core-1.3.jar | head -1)
OUT=$(mktemp -d)
T=$HERE/src/test-new/java/org/apache/commons/cli
javac -nowarn -d "$OUT" -cp "$JAR:$JU" $(ls $T/*BehaviourTest.java | grep -v FixedBehaviourTest) $T/LegacyParsersTest.java $T/ModelTest.java
CLASSES=$(cd "$T" && ls *BehaviourTest.java LegacyParsersTest.java ModelTest.java | grep -v FixedBehaviourTest | sed 's/\.java$//; s/^/org.apache.commons.cli./')
java -cp "$OUT:$JAR:$JU:$HC" org.junit.runner.JUnitCore $CLASSES
