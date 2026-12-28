#!/bin/sh
# Compile src/main/java for Java 8 and run the original's own tests on it.
# Two tests fail on the original too with this Java (Mockito cannot mock the JDK's Reader and Writer):
# JsonValue_Test.writeTo_doesNotCloseWriter and JsonValue_Test.readFrom_reader_doesNotCloseReader. All others pass.
cd "$(dirname "$0")"; rm -rf target; mkdir -p target/classes target/test-classes
javac --release 8 -nowarn -Xlint:none -d target/classes $(find src/main/java -name '*.java') || exit 1
javac --release 8 -nowarn -Xlint:none -cp "target/classes:lib/*" -d target/test-classes $(find src/test/java -name '*.java') || exit 1
java -cp "target/classes:target/test-classes:lib/*" org.junit.runner.JUnitCore \
  $(cd target/test-classes && find . -name '*_Test.class' | sort | sed 's|^\./||; s|/|.|g; s|\.class$||') > target/tests.log 2>&1
grep -E '^(OK|Tests run)|^[0-9]+\) ' target/tests.log
n=$(grep -E '^[0-9]+\) ' target/tests.log | grep -vcE 'writeTo_doesNotCloseWriter|readFrom_reader_doesNotCloseReader')
grep -q '^Tests run: 452,  Failures: 2$' target/tests.log && [ "$n" = 0 ] && echo "as the original: all but the two known ones pass"
