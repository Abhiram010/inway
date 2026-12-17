#!/bin/bash
# Run inside chromium/src after the patches. inway's own changes.
set -euo pipefail

# change FILE PERL_SUBSTITUTION: fail loudly if nothing was changed
change() {
  local before
  before=$(shasum "$1")
  perl -0pi -e "$2" "$1"
  [ "$before" != "$(shasum "$1")" ] || { echo "inway: nothing changed in $1 ($2)" >&2; exit 1; }
  echo "inway: changed $1"
}

# App name
change chrome/android/java/res_chromium_base/values/channel_constants.xml \
  's/(name="app_name" translatable="false">)Cromite</${1}inway</'

# Toolbar at the bottom by default. The setting to move it back stays.
change cc/base/features.cc \
  's/(BASE_FEATURE\(kMoveTopToolbarToBottom,[^;]*?)FEATURE_DISABLED_BY_DEFAULT/${1}FEATURE_ENABLED_BY_DEFAULT/'
FLAGS=$(git grep -l 'newCachedFlag(MOVE_TOP_TOOLBAR_TO_BOTTOM' -- chrome/browser)
change "$FLAGS" 's/(newCachedFlag\(MOVE_TOP_TOOLBAR_TO_BOTTOM,\s*)false/${1}true/'

# Private tabs ask for fingerprint or screen lock by default
change chrome/browser/prefs/incognito_mode_prefs.cc \
  's/(RegisterBooleanPref\(\s*prefs::kIncognitoReauthenticationForAndroid,\s*)false/${1}true/'
