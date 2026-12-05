#!/usr/bin/env bash
# Runs Gradle, tees the output, and on failure surfaces the relevant part of the
# log as workflow annotations so the error is visible through the Actions API.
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

  # Gradle emits progress with CR; work on a normalised copy.
  tr '\r' '\n' < "$log" | sed 's/[[:space:]]*$//' | grep -vE '^[[:space:]]*$' > "${log}.txt"

  # Prefer the "What went wrong" section; fall back to the tail.
  if grep -q 'What went wrong' "${log}.txt"; then
    excerpt=$(awk '
      /What went wrong/ { capture = 1 }
      capture { print NR": "$0 }
      capture && ++n > 25 { exit }
    ' "${log}.txt")
  else
    excerpt=$(awk '{ print NR": "$0 }' "${log}.txt" | tail -n 25)
  fi

  echo "$excerpt" | cut -c1-900 | while IFS= read -r line; do
    printf '::error file=ci/run-gradle.sh,line=1::%s\n' "$line"
  done
fi

exit "$status"
