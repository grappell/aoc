
#!/usr/bin/env bash

set -euo pipefail

script_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
year="$(date +%Y)"

if [[ $# -gt 1 ]]; then
    echo "Usage: $0 [day (1-25)]" >&2
    exit 2
fi

if [[ $# -eq 1 ]]; then
    day="$1"
else
    month="$(date +%m)"
    current_day="$(date +%d)"
    if [[ "$month" != "12" ]] || (( 10#$current_day > 25 )); then
        echo "Usage: $0 <day (1-25)>" >&2
        exit 2
    fi
    day=$((10#$current_day))
fi

if [[ ! "$day" =~ ^([1-9]|1[0-9]|2[0-5])$ ]]; then
    echo "Day must be a number from 1 to 25." >&2
    exit 2
fi

if [[ ! -d "$script_dir/src" ]]; then
    echo "Cannot find source directory: $script_dir/src" >&2
    exit 1
fi

day_dir="$script_dir/src/day$day"
if [[ -e "$day_dir" ]]; then
    echo "Day directory already exists: $day_dir" >&2
    exit 1
fi

mkdir "$day_dir"
touch "$day_dir/in.txt" "$day_dir/test.txt"

cat > "$day_dir/Day$day.java" <<EOF
package src.day$day;

import src.Util;

public class Day$day {

    public static void main(String[] args) {
        var input = Util.asLines("day$day/in.txt");

        // Part 1

        // Part 2
    }
}
EOF

echo "Created $year/src/day$day"
