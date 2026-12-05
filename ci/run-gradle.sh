#!/usr/bin/env bash
# Runs Gradle, tees the output, and on failure surfaces the tail of the log as
# workflow annotations so the error is visible through the Actions API.
#
# Usage: ci/run-gradle.sh <task> [more gradle args...]
set -uo pipefail

log="build-$(echo "$*" | tr ' /:' '___').log"
mkdir -p .ci-logs
log=".ci-logs/$log"

./gradlew "$@" --console=plain 2>&1 | tee "$log"
status=${PIPESTATUS[0]}

if [ "$status" -ne 0 ]; then
  echo "::error title=gradle $*::gradlew $* failed with exit code $status"
  # Emit the interesting part of the log as annotations (API-readable).
  grep -vE '^\s*$' "$log" | tail -n 40 | while IFS= read -r line; do
    printf '::error file=ci/run-gradle.sh,line=1::%s\n' "${line:0:900}"
  done
fi

exit "$status"
