
#!/usr/bin/env bash

set -euo pipefail

script_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
year="$(basename "$script_dir")"

if [[ $# -gt 1 ]]; then
    echo "Usage: $0 [day (1-25) | --progress]" >&2
    exit 2
fi

if [[ "${1:-}" == "--progress" ]]; then
    if [[ -z "${AOC_SESSION:-}" ]]; then
        echo "Set AOC_SESSION to your Advent of Code session cookie to check progress." >&2
        exit 1
    fi

    page="$(curl --fail --silent --show-error --location --max-time 30 \
        --cookie "session=$AOC_SESSION" "https://adventofcode.com/$year")"

    if [[ "$page" == *"[Log In]"* ]]; then
        echo "AoC did not accept AOC_SESSION. Check that the session cookie is current." >&2
        exit 1
    fi
    if [[ "$page" != *'class="calendar'* ]]; then
        echo "Could not find the Advent of Code calendar for $year." >&2
        exit 1
    fi

    progress_rows="$(printf '%s\n' "$page" | awk '
        /<a[[:space:]][^>]*>/ {
            day = ""
            if (match($0, /aria-label="Day [0-9]+"/)) {
                day = substr($0, RSTART, RLENGTH)
                sub(/.*Day /, "", day)
                sub(/".*/, "", day)
            } else if (match($0, /calendar-day[0-9]+/)) {
                day = substr($0, RSTART, RLENGTH)
                sub(/^calendar-day/, "", day)
            }
            stars = 0
        }
        day != "" && /calendar-mark-complete/ { stars = 1 }
        day != "" && /calendar-mark-verycomplete/ { stars = 2 }
        day != "" && /<\/a>/ {
            printf "%s %d\n", day, stars
            day = ""
        }
    ')"
    if [[ -z "$progress_rows" ]]; then
        echo "Could not find puzzle-day links in the Advent of Code calendar." >&2
        exit 1
    fi

    declare -a day_stars=()
    while IFS=' ' read -r progress_day star_count; do
        if [[ "$progress_day" =~ ^[0-9]+$ ]] &&
            (( progress_day >= 1 && progress_day <= 25 && star_count <= 2 )); then
            day_stars[$progress_day]="$star_count"
        fi
    done <<< "$progress_rows"

    readme="$script_dir/README.md"
    if [[ ! -f "$readme" ]]; then
        echo "Cannot find README: $readme" >&2
        exit 1
    fi

    solution_rows=""
    crlf_readme=0
    if LC_ALL=C grep -q $'\r' "$readme"; then
        crlf_readme=1
    fi
    for ((progress_day = 1; progress_day <= 25; progress_day++)); do
        star_count="${day_stars[$progress_day]:-0}"
        if (( star_count > 0 )); then
            part1="✅"
            part2=""
            if (( star_count == 2 )); then
                part2="✅"
            fi
            if (( crlf_readme )); then
                printf -v solution_row '| %02d | %s | %s |\r\n' "$progress_day" "$part1" "$part2"
            else
                printf -v solution_row '| %02d | %s | %s |\n' "$progress_day" "$part1" "$part2"
            fi
            solution_rows+="$solution_row"
        fi
    done

    tmp_readme="$(mktemp "$script_dir/.README.md.XXXXXX")"
    if ! awk -v rows="$solution_rows" '
        /^\| Day \| Part 1 \| Part 2 \|[[:space:]]*$/ {
            if (header_seen) exit 1
            header_seen = 1
            print
            next
        }
        header_seen && /^\| --- \| --- \| --- \|[[:space:]]*$/ {
            if (separator_seen) exit 1
            separator_seen = 1
            print
            printf "%s", rows
            replacing_rows = 1
            next
        }
        replacing_rows && /^\|/ { next }
        replacing_rows { replacing_rows = 0 }
        { print }
        END {
            if (!header_seen || !separator_seen) exit 1
        }
    ' "$readme" > "$tmp_readme"; then
        rm -f "$tmp_readme"
        echo "Could not update the Solutions table in $readme." >&2
        exit 1
    fi
    if ! chmod --reference="$readme" "$tmp_readme"; then
        rm -f "$tmp_readme"
        echo "Failed to preserve README permissions: $readme" >&2
        exit 1
    fi
    if ! mv -- "$tmp_readme" "$readme"; then
        rm -f "$tmp_readme"
        echo "Failed to write updated README: $readme" >&2
        exit 1
    fi

    complete_days=0
    total_stars=0
    furthest_day=0
    next_day=0
    printf 'Advent of Code %s progress:\n' "$year"
    for ((progress_day = 1; progress_day <= 25; progress_day++)); do
        star_count="${day_stars[$progress_day]:-0}"
        case "$star_count" in
            2)
                marker='**'
                complete_days=$((complete_days + 1))
                total_stars=$((total_stars + 2))
                ;;
            1)
                marker='* '
                total_stars=$((total_stars + 1))
                ;;
            *)
                marker='--'
                ;;
        esac
        if (( star_count > 0 )); then
            furthest_day="$progress_day"
        fi
        if (( star_count < 2 && next_day == 0 )); then
            next_day="$progress_day"
        fi
        printf 'Day %02d: %s\n' "$progress_day" "$marker"
    done
    printf 'Completed: %d/25 days, %d/50 stars\n' "$complete_days" "$total_stars"
    if (( furthest_day > 0 )); then
        printf 'Furthest solved: day %02d\n' "$furthest_day"
    else
        echo "No completed puzzles yet."
    fi
    printf 'Next incomplete: day %02d\n' "$next_day"
    echo "Updated README.md."
    exit 0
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
