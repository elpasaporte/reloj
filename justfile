# Homebrew's JDKs are not registered with /usr/libexec/java_home, and the cask
# installs the SDK outside the default location, so both are pointed at
# explicitly. An existing environment value always wins.
export JAVA_HOME := env_var_or_default("JAVA_HOME", "/opt/homebrew/opt/openjdk@17")
export ANDROID_HOME := env_var_or_default("ANDROID_HOME", "/opt/homebrew/share/android-commandlinetools")

# The debug build carries pasaporte-android's debug suffix, so the two debug builds talk to each other.
APPLICATION_ID := "me.parham1995.passwords.debug"

default:
    @just --list

# one-time: install the Android SDK and accept its licences
[group('setup')]
sdk:
    brew install --cask android-commandlinetools
    sdkmanager --install "platform-tools" "platforms;android-37.2" "build-tools;37.0.0"
    yes | sdkmanager --licenses

# check that the toolchain is actually usable
[group('setup')]
doctor:
    @echo "JAVA_HOME    = $JAVA_HOME"
    @echo "ANDROID_HOME = $ANDROID_HOME"
    @"$JAVA_HOME/bin/java" -version
    @test -d "$ANDROID_HOME/platforms/android-37.2" && echo "platform      ok" || echo "platform      MISSING - run 'just sdk'"
    @test -d "$ANDROID_HOME/build-tools/37.0.0" && echo "build-tools   ok" || echo "build-tools   MISSING - run 'just sdk'"

# assemble the debug apk
build *args:
    ./gradlew assembleDebug {{ args }}

# assemble the minified release apk
release *args:
    ./gradlew lintRelease assembleRelease {{ args }}

# `test` rather than `testDebugUnitTest`: the latter does not exist on the pure-JVM module.
# run the unit tests
test *args:
    ./gradlew test {{ args }}

[group('lint')]
[private]
ktlint:
    ./gradlew ktlintCheck

[group('lint')]
[private]
android-lint:
    ./gradlew lintDebug

# run ktlint and android lint
lint: ktlint android-lint

# auto-format the kotlin sources
fmt:
    ./gradlew ktlintFormat

# install the debug apk on the connected watch
install: build
    ./gradlew installDebug

# install and launch on the connected watch
run: install
    adb shell am start -n {{ APPLICATION_ID }}/me.parham1995.reloj.ui.MainActivity

# tail the app's logs
logs:
    adb logcat --pid=$(adb shell pidof -s {{ APPLICATION_ID }})

# wipe the debug app's data on the watch: the sealed accounts and nothing else
wipe:
    adb shell pm clear {{ APPLICATION_ID }}

# set the release version (e.g. `just bump 0.2.0`); the code is pasaporte-android's plus 1,000,000,000
bump version:
    #!/usr/bin/env bash
    set -euo pipefail
    code=$(echo "{{ version }}" | awk -F. '{ printf "%d", 1000000000 + $1 * 10000 + $2 * 100 + $3 }')
    perl -pi -e "s/versionCode = \d+/versionCode = $code/" app/build.gradle.kts
    perl -pi -e 's/versionName = "[^"]*"/versionName = "{{ version }}"/' app/build.gradle.kts
    echo "version {{ version }}, code $code"
    echo
    echo "next:"
    echo "  1. git commit -am 'chore: release {{ version }}'"
    echo "  2. git tag -a v{{ version }} -m 'v{{ version }}' && git push --follow-tags"

# everything CI runs, the R8 release build included
ci: lint test build release

clean:
    ./gradlew clean
