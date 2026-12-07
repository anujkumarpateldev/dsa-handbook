#!/usr/bin/env bash
# Compiles every Java file under code/java and runs every *Test class.
# Needs JDK 17+. No build tool or external libraries required.
set -euo pipefail
cd "$(dirname "$0")/../code/java"
rm -rf build && mkdir -p build
find src test -name '*.java' > build/sources.txt
javac -Xlint:all -Werror -d build @build/sources.txt
status=0
for f in $(find test -name '*Test.java' | sort); do
  cls=$(echo "${f#test/}" | sed 's/\.java$//; s#/#.#g')
  java -Xss512k -cp build "$cls" || status=1
done
exit $status
