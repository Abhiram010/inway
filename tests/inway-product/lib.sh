#!/bin/bash
# inway product-test helpers. Source me.
D=${D:?set D to your phone's adb serial, see: adb devices -l}
PKG=org.inway.browser
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
RUN=${RUN:-$HERE/results/$(date +%Y%m%d-%H%M%S)}
mkdir -p "$RUN"
LOCK=/tmp/inway-device.lock
A() { adb -s "$D" "$@" </dev/null; }
SZ=$(A shell wm size | grep -o '[0-9]*x[0-9]*' | tail -1); W=${SZ%x*}; H=${SZ#*x}

# Named coordinates as fractions of screen (fx fy). Tune here only.
coord() { case "$1" in
 tabs_pill) echo "0.16 0.092";; edit_btn) echo "0.84 0.092";; home_search) echo "0.50 0.928";; home_tile1) echo "0.16 0.796";;
 bar_center) echo "0.50 0.957";; bar_menu) echo "0.906 0.957";; bar_tabs) echo "0.094 0.957";; mid) echo "0.5 0.5";;
 swipe_a) echo "0.5 0.60";; swipe_b) echo "0.5 0.30";; bar_up_a) echo "0.5 0.95";; bar_up_b) echo "0.5 0.80";;
 status_bar) echo "0.5 0.01";; *) echo "0.5 0.5";; esac; }
px() { set -- $(coord $1); awk -v fx=$1 -v fy=$2 -v w=$W -v h=$H 'BEGIN{printf "%d %d", fx*w, fy*h}'; }
focus_ok() {
  local o h; o=$(A shell dumpsys window 2>/dev/null)
  echo "$o" | grep mCurrentFocus | grep -q "$PKG" && return 0
  # inway's own PopupWindow (menu/overlay): accept only if that window is owned by inway
  h=$(echo "$o" | grep mCurrentFocus | grep -o 'Window{[0-9a-f]* u0 PopupWindow' | sed 's/Window{\([0-9a-f]*\) .*/\1/')
  [ -n "$h" ] && echo "$o" | grep -A3 "Window{$h u0 PopupWindow" | grep -q "package=$PKG" && return 0
  return 1
}
focus_guard() { if ! focus_ok; then echo "ABORT: inway not in focus: $(A shell dumpsys window | grep mCurrentFocus)"; echo "ABORTED focus lost at: $CUR" >> "$RUN/results.md"; rmdir $LOCK 2>/dev/null; exit 3; fi; }
tap_xy() { focus_guard; A shell input tap "$1" "$2"; sleep ${3:-1.2}; post_check; }
tap() { local c; c=($(px $1)); tap_xy ${c[0]} ${c[1]} ${2:-1.2}; }
swipe_xy() { focus_guard; A shell input swipe "$1" "$2" "$3" "$4" ${5:-300}; sleep ${6:-1.2}; post_check; }
swipe() { local a b; a=($(px $1)); b=($(px $2)); swipe_xy ${a[0]} ${a[1]} ${b[0]} ${b[1]} ${3:-300}; }
key() { focus_guard; A shell input keyevent "$1"; sleep ${2:-1.0}; post_check; }
back() { key KEYCODE_BACK "${1:-1.0}"; }
type_text() { focus_guard; A shell input text "$1"; sleep 1; post_check; }
shot() { focus_guard; local f="$RUN/$1.png"; A exec-out screencap -p > "$f"; LAST_SHOT="$f"; }
alive() { [ -n "$(A shell pidof $PKG)" ]; }
crashes() { A logcat -b all -d 2>/dev/null | grep -c 'FATAL EXCEPTION'; }
CRASHED=0; DIED=0; CRASH0=$(crashes)
post_check() {
  if ! alive; then DIED=1; echo "  !! app process DEAD after step"; fi
  local c; c=$(crashes); if [ "$c" -gt "$CRASH0" ]; then CRASHED=1; echo "  !! new FATAL EXCEPTION ($c > $CRASH0)"; CRASH0=$c; fi
}
launch() { A shell monkey -p $PKG -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1; sleep ${1:-4}; }
view_url() { A shell am start -a android.intent.action.VIEW -d "$1" $PKG >/dev/null 2>&1; sleep ${2:-5}; }
go_home_page() { view_url "chrome://newtab" 3; }

# Result recording. verdict set by check_*; summary at end.
RESULTS=()
begin() { CUR="$1"; DIED=0; CRASHED=0; NOTES=""; LAST_SHOT=""; echo "=== $1"; }
# finish ID "title" VERDICT "expected" "actual" [shotfile]
finish() {
  local id=$1 title=$2 v=$3 exp=$4 act=$5 shotp=$6
  [ $DIED = 1 ] && { v=FAIL; act="$act [APP PROCESS DIED]"; }
  [ $CRASHED = 1 ] && { v=FAIL; act="$act [NEW FATAL EXCEPTION in logcat]"; }
  echo "$v  $id $title"
  RESULTS+=("$id|$title|$v|$exp|$act|${shotp:-$LAST_SHOT}")
}
# Verdicts needing visual judgement are recorded as REVIEW then set by reviewer via verdicts.txt (id=VERDICT|actual)
apply_verdicts() { :; }
write_results() {
  local pass=0 fail=0 blk=0 rev=0
  { echo "# inway product smoke results"; echo; echo "Run: $(date)  Device: $SZ  Folder: $RUN"; echo
    echo "| ID | Test | Verdict | Expected | Actual | Screenshot |"; echo "|---|---|---|---|---|---|"
    for r in "${RESULTS[@]}"; do IFS='|' read -r id t v e a s <<<"$r"; echo "| $id | $t | $v | $e | $a | $s |"; done; } > "$RUN/results.md"
  echo; echo "---------- SUMMARY ----------"; printf "%-5s %-45s %s\n" ID TEST VERDICT
  for r in "${RESULTS[@]}"; do IFS='|' read -r id t v e a s <<<"$r"; printf "%-5s %-45s %s\n" "$id" "$t" "$v"; done
  echo "results: $RUN/results.md"
}

# ---- uiautomator helpers (accessibility tree of the foreground inway window only) ----
UI=""
dump() { focus_guard; A shell uiautomator dump /sdcard/inway_ui.xml >/dev/null 2>&1; UI=$(A exec-out cat /sdcard/inway_ui.xml); }
# nodes: prints "text|desc|id|x1 y1 x2 y2" lines
nodes() { echo "$UI" | python3 -c "
import re,sys
x=sys.stdin.read()
for n in re.findall(r'<node[^>]*>',x):
    g=lambda k:(re.search(r' '+k+r'=\"([^\"]*)\"',n) or [0,''])[1]
    b=re.findall(r'\d+',g('bounds'))
    print('|'.join([g('text'),g('content-desc'),g('resource-id').split('/')[-1],' '.join(b)]))
"; }
# find PATTERN (case-insens regex over text/desc/id) -> first matching line, rc 0/1
find_node() { nodes | grep -iE -- "$1" | head -1 | grep .; }
has() { dump; find_node "$1" >/dev/null; }
# tap_text PATTERN [wait]: dump, tap center of first node whose text/desc/id matches
tap_text() {
  dump; local l; l=$(find_node "$1") || { echo "  (no node matching '$1')"; return 1; }
  local b=(${l##*|}); tap_xy $(( (${b[0]}+${b[2]})/2 )) $(( (${b[1]}+${b[3]})/2 )) ${2:-1.5}
}
# reveal bottom bar (scroll up on page) then act within 1s
reveal_bar() { focus_guard; A shell input swipe 636 1200 636 1800 150; sleep 0.6; }
# native-only helpers
tap_menu() { tap_text "^$1\|[^|]*\|menu_item_text\|"; }   # exact menu row text
open_menu() { reveal_bar; tap_text '\|Menu\|' 1.5; }
tap_last() { dump; local l; l=$(nodes | grep -iE -- "$1" | tail -1 | grep .) || { echo "  (no node matching '$1')"; return 1; }
  local b=(${l##*|}); tap_xy $(( (${b[0]}+${b[2]})/2 )) $(( (${b[1]}+${b[3]})/2 )) ${2:-1.5}; }
open_menu() { reveal_bar; tap bar_menu 1.5; }
open_switcher() { reveal_bar; tap bar_tabs 1.5; }
