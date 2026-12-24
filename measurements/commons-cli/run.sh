#!/usr/bin/env bash
# Measure four designs of Commons CLI with outside tools, so that nothing in the comparison is
# architect's own measure:
#   v14    Apache Commons CLI 1.4 as released (sources jar from Maven Central, sha1 checked)
#   A      the architect run, assembled (python3 -m architect --run runs/commons-cli assemble)
#   B      the clean tree before the design rounds (refactored/commons-cli at a4221ac, PR 58)
#   final  refactored/commons-cli on this checkout (after the design rounds, PR 61)
# Only main sources are measured; tests are left out of every tree.
#
#   measurements/commons-cli/run.sh [--no-sonar]      (from the architect root)
#
# Writes raw tool output to measurements/commons-cli/raw/, then runs compare.py, which writes
# results.json and TABLES.md. Tools are fetched from Maven Central at pinned versions into
# $OM_WORK (default /tmp/outside-measures). SonarQube needs docker; --no-sonar skips it.
set -euo pipefail
cd "$(dirname "$0")/../.."
ROOT=$PWD
HERE=$ROOT/measurements/commons-cli
WORK=${OM_WORK:-/tmp/outside-measures}
RAW=$HERE/raw
SONAR=1
[ "${1:-}" = "--no-sonar" ] && SONAR=0
MIRROR=${MAVEN_MIRROR:-https://maven-central.storage-download.googleapis.com/maven2}

PMD_V=7.30.0
CHECKSTYLE_V=14.5.0
SPOTBUGS_V=4.10.5
CK_V=0.7.0
SCANNER_V=8.5.0.16571
SONAR_IMAGE=sonarqube@sha256:94ee8e7807f7eabc591eb00000a71d6d4e13327e631a3af0cd9b8abe2d3d6be6  # community build 26.12.0.136340

rm -rf "$RAW" && mkdir -p "$WORK/lib" "$WORK/trees" "$RAW"   # never read a stale output
cat > "$WORK/settings.xml" <<EOF
<settings><localRepository>$WORK/m2</localRepository><mirrors><mirror><id>m</id><mirrorOf>central</mirrorOf><url>$MIRROR</url></mirror></mirrors></settings>
EOF

fetch() {  # fetch NAME group:artifact:version... -> $WORK/lib/NAME/*.jar (with dependencies)
  local name=$1; shift
  [ -d "$WORK/lib/$name" ] && return  # NAME carries the version, so a bump fetches afresh
  local deps="" g a v
  for c in "$@"; do IFS=: read -r g a v <<<"$c"
    deps="$deps<dependency><groupId>$g</groupId><artifactId>$a</artifactId><version>$v</version></dependency>"; done
  mkdir -p "$WORK/poms/$name"
  echo "<project><modelVersion>4.0.0</modelVersion><groupId>om</groupId><artifactId>$name</artifactId><version>1</version><dependencies>$deps</dependencies></project>" > "$WORK/poms/$name/pom.xml"
  mvn -q -s "$WORK/settings.xml" -f "$WORK/poms/$name/pom.xml" dependency:copy-dependencies \
      -DoutputDirectory="$WORK/lib/$name" -DincludeScope=runtime
}
fetch pmd-$PMD_V net.sourceforge.pmd:pmd-cli:$PMD_V net.sourceforge.pmd:pmd-java:$PMD_V
fetch checkstyle-$CHECKSTYLE_V com.puppycrawl.tools:checkstyle:$CHECKSTYLE_V
fetch spotbugs-$SPOTBUGS_V com.github.spotbugs:spotbugs:$SPOTBUGS_V
fetch scanner-$SCANNER_V org.sonarsource.scanner.cli:sonar-scanner-cli:$SCANNER_V
CKL=ck-$CK_V
if [ ! -d "$WORK/lib/$CKL" ]; then
  fetch $CKL com.github.mauricioaniche:ck:$CK_V
  # CK's version ranges pull Eclipse jars built for Java 25; pin the two that need it to the
  # newest release that runs on Java 21.
  rm -f "$WORK"/lib/$CKL/org.eclipse.core.resources-*.jar "$WORK"/lib/$CKL/org.eclipse.core.filesystem-*.jar
  for ga in org.eclipse.core.resources:3.24.100 org.eclipse.core.filesystem:1.11.500; do
    IFS=: read -r a v <<<"$ga"
    curl -sSf -o "$WORK/lib/$CKL/$a-$v.jar" "$MIRROR/org/eclipse/platform/$a/$v/$a-$v.jar"
  done
fi

# ---- the four trees --------------------------------------------------------------------------
T=$WORK/trees
rm -rf "$T" && mkdir -p "$T"/{v14,A,B,final}/src
base=$MIRROR/commons-cli/commons-cli/1.4
curl -sSf -o "$WORK/cli-1.4-sources.jar" "$base/commons-cli-1.4-sources.jar"
[ "$(sha1sum "$WORK/cli-1.4-sources.jar" | cut -c1-40)" = "$(curl -sSf "$base/commons-cli-1.4-sources.jar.sha1" | cut -c1-40)" ]
(cd "$T/v14/src" && unzip -q "$WORK/cli-1.4-sources.jar" 'org/*')
python3 -m architect --run runs/commons-cli assemble "$WORK/assembled" >/dev/null 2>&1 || {
  rm -rf "$WORK/assembled"; python3 -m architect --run runs/commons-cli assemble "$WORK/assembled"; }
cp -r "$WORK/assembled/src/main/java/org" "$T/A/src/"
rm -rf "$WORK/assembled"
git cat-file -e a4221ac^{commit} 2>/dev/null || git fetch -q origin a4221ac
git archive a4221ac refactored/commons-cli/src/main/java | tar -x -C "$WORK" && \
  cp -r "$WORK/refactored/commons-cli/src/main/java/org" "$T/B/src/" && rm -rf "$WORK/refactored"
cp -r refactored/commons-cli/src/main/java/org "$T/final/src/"

TREES="v14 A B final"
{ echo "architect_commit $(git rev-parse HEAD)"
  echo "worktree_clean $(git diff --quiet HEAD -- refactored/commons-cli runs/commons-cli && echo yes || echo no)"
  echo "javac $(javac -version 2>&1 | grep -v Picked)"
  echo "pmd $PMD_V"; echo "checkstyle $CHECKSTYLE_V"; echo "spotbugs $SPOTBUGS_V"; echo "ck $CK_V"
  echo "ck_jars $(ls "$WORK/lib/$CKL" | tr '\n' ' ')"
  [ $SONAR = 1 ] && echo "sonar_image $SONAR_IMAGE" && echo "sonar_scanner $SCANNER_V"; } > "$RAW/env.txt"
for t in $TREES; do
  mkdir -p "$T/$t/classes"
  javac -nowarn -encoding UTF-8 --release 8 -Xlint:-options -d "$T/$t/classes" $(find "$T/$t/src" -name '*.java') 2>/dev/null
done

q() { grep -v -e '^Picked up' -e SLF4J -e log4j || true; }
for t in $TREES; do
  echo "== $t"
  # PMD: the design category (all rules, default thresholds), the quickstart set, and CPD clones
  for rs in category/java/design.xml rulesets/java/quickstart.xml; do
    n=$(basename $rs .xml)
    java -cp "$WORK/lib/pmd-$PMD_V/*" net.sourceforge.pmd.cli.PmdCli check --no-cache --no-progress \
      -d "$T/$t/src" -R $rs --aux-classpath "$T/$t/classes" -f json -r "$RAW/pmd-$n-$t.json" 2>&1 | q >/dev/null || true
  done
  java -cp "$WORK/lib/pmd-$PMD_V/*" net.sourceforge.pmd.cli.PmdCli cpd --minimum-tokens 50 --language java \
    -d "$T/$t/src" -f xml 2>/dev/null > "$RAW/cpd-$t.xml" || true
  # Checkstyle: metric checks with every limit at 0, so each value is reported
  java -cp "$WORK/lib/checkstyle-$CHECKSTYLE_V/*" com.puppycrawl.tools.checkstyle.Main -c "$HERE/checkstyle-metrics.xml" \
    -f xml -o "$RAW/checkstyle-$t.xml" "$T/$t/src" 2>&1 | q >/dev/null || true
  # SpotBugs on the bytecode, maximum effort, every confidence level
  java -cp "$WORK/lib/spotbugs-$SPOTBUGS_V/*" edu.umd.cs.findbugs.FindBugs2 -effort:max -low -xml:withMessages \
    -output "$RAW/spotbugs-$t.xml" "$T/$t/classes" 2>&1 | q
  # CK (Aniche): CBO, RFC, WMC, LCOM, TCC/LCC, fan-in/out per class
  rm -rf "$WORK/ck-$t" && mkdir -p "$WORK/ck-$t"
  java -cp "$WORK/lib/$CKL/*" com.github.mauricioaniche.ck.Runner "$T/$t/src" false 0 true "$WORK/ck-$t/" 2>&1 | q >/dev/null
  cp "$WORK/ck-$t/class.csv" "$RAW/ck-class-$t.csv"; cp "$WORK/ck-$t/method.csv" "$RAW/ck-method-$t.csv"
  # jdeps (JDK): the class-level dependency graph
  jdeps -verbose:class -filter:none "$T/$t/classes" 2>/dev/null | q > "$RAW/jdeps-$t.txt"
  (cd "$T/$t/src" && find . -name '*.java' | sort | xargs wc -l | tail -1) > "$RAW/lines-$t.txt"
done

# ---- SonarQube Community Build (docker) -------------------------------------------------------
if [ $SONAR = 1 ]; then
  if ! curl -sf localhost:9000/api/system/status | grep -q '"UP"'; then
    docker rm -f om-sonar >/dev/null 2>&1 || true
    docker run -d --name om-sonar -e SONAR_ES_BOOTSTRAP_CHECKS_DISABLE=true -p 9000:9000 $SONAR_IMAGE >/dev/null
    until curl -sf localhost:9000/api/system/status | grep -q '"UP"'; do sleep 5; done
  fi
  A=admin:${SONAR_PASSWORD:-admin}
  # the broadest built-in Java profile, so smells are not hidden by a lean default
  curl -sf -u $A -X POST "localhost:9000/api/qualityprofiles/set_default?language=java&qualityProfile=Sonar%20way%20comprehensive"
  TOKEN=$(curl -sf -u $A -X POST "localhost:9000/api/user_tokens/generate?name=om-$(date +%s%N)&type=GLOBAL_ANALYSIS_TOKEN" | python3 -c 'import json,sys;print(json.load(sys.stdin)["token"])')
  KEYS=ncloc,classes,functions,complexity,cognitive_complexity,duplicated_lines_density,comment_lines_density,software_quality_maintainability_issues,software_quality_maintainability_remediation_effort,software_quality_maintainability_debt_ratio,software_quality_maintainability_rating,software_quality_reliability_issues,software_quality_security_issues,sqale_index
  for t in $TREES; do
    java -Dsonar.host.url=http://localhost:9000 -Dsonar.token="$TOKEN" -Dsonar.projectKey=cli-$t \
      -Dsonar.projectBaseDir="$T/$t" -Dsonar.sources=src -Dsonar.java.binaries=classes -Dsonar.java.source=8 \
      -Dsonar.scm.disabled=true -Dsonar.scanner.skipJreProvisioning=true -Dsonar.qualitygate.wait=true \
      -jar "$WORK"/lib/scanner-$SCANNER_V/sonar-scanner-cli-*.jar 2>&1 | grep -E 'EXECUTION (SUCCESS|FAILURE)' || true
    curl -sf -u $A "localhost:9000/api/measures/component?component=cli-$t&metricKeys=$KEYS" > "$RAW/sonar-measures-$t.json"
    curl -sf -u $A "localhost:9000/api/issues/search?components=cli-$t&ps=500&facets=rules,impactSoftwareQualities,impactSeverities" > "$RAW/sonar-issues-$t.json"
  done
fi

for t in $TREES; do  # every tool must have written its output; a crash must not pass unnoticed
  for f in pmd-design-$t.json pmd-quickstart-$t.json cpd-$t.xml checkstyle-$t.xml spotbugs-$t.xml ck-class-$t.csv jdeps-$t.txt; do
    [ -s "$RAW/$f" ] || { echo "missing or empty: raw/$f" >&2; exit 1; }
  done
  [ $SONAR = 0 ] || [ -s "$RAW/sonar-measures-$t.json" ] || { echo "missing: raw/sonar-measures-$t.json" >&2; exit 1; }
done
python3 "$HERE/compare.py"
