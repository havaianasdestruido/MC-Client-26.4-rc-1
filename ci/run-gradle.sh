#!/usr/bin/env bash
# Runs Gradle, tees the output, and on failure surfaces the tail of the log as
# workflow annotations so the error is visible through the Actions API.
#
# Usage: ci/run-gradle.sh <task> [more gradle args...]
set -uo pipefail

safe_name=$(echo "$*" | tr ' /:' '___')
mkdir -p ci-logs
log="ci-logs/${safe_name}.log"

./gradlew "$@" --console=plain 2>&1 | tee "$log"
status=${PIPESTATUS[0]}

if [ "$status" -ne 0 ]; then
  echo "::error title=gradle $*::gradlew $* failed with exit code $status"

  # Gradle writes progress updates with CR; normalise so that tail/annotations
  # see individual lines instead of one very long line.
  tr '\r' '\n' < "$log" \
    | sed 's/[[:space:]]*$//' \
    | grep -vE '^[[:space:]]*$' \
    | tail -n 30 \
    | cut -c1-900 \
    | while IFS= read -r line; do
        printf '::error file=ci/run-gradle.sh,line=1::%s\n' "$line"
      done
fi

exit "$status"
