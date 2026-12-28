#!/bin/sh
# Compile src/main/java for Java 8 and run the original's own tests on it.
set -e
cd "$(dirname "$0")"; rm -rf target; mkdir -p target/classes target/test-classes
javac --release 8 -nowarn -Xlint:none -d target/classes $(find src/main/java -name '*.java' ! -name package-info.java)
javac --release 8 -nowarn -Xlint:none -cp "target/classes:lib/*" -d target/test-classes $(find src/test/java -name '*.java')
cp -R src/test/resources/. target/test-classes/
java -cp "target/classes:target/test-classes:lib/*" org.junit.runner.JUnitCore \
  $(cd target/test-classes && find . -name '*Test.class' | sort | sed 's|^\./||; s|/|.|g; s|\.class$||')
