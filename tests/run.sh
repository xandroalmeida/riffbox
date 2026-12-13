#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/test
export JAVA_HOME="${JAVA_HOME_17:-$(/usr/libexec/java_home -v 17)}"
export PATH="$JAVA_HOME/bin:$PATH"
javac -encoding UTF-8 -d build/test app/src/main/java/br/com/riffbox/{Patch,PitchDetector,PitchTracker}.java tests/{PatchTest,TunerTest,TunerDecayTest}.java
java -ea -cp build/test br.com.riffbox.TunerTest
java -ea -cp build/test br.com.riffbox.TunerDecayTest
java -ea -cp build/test br.com.riffbox.PatchTest > build/test/presets.txt
clang++ -O3 -std=c++17 tests/presets.cpp -o build/test/presets
build/test/presets < build/test/presets.txt
clang++ -O3 -std=c++17 tests/dsp.cpp -o build/test/dsp
build/test/dsp
clang++ -O1 -std=c++17 -fsanitize=address,undefined tests/dsp.cpp -o build/test/sanitize
build/test/sanitize
clang++ -O3 -std=c++17 tests/feedback.cpp -o build/test/feedback
build/test/feedback < build/test/presets.txt
