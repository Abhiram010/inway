#!/bin/bash
# Run inside chromium/src after the patches. Points the browser's built-in Google
# service addresses at ".invalid", a domain that can never resolve.
# Web pages you visit are not affected, only addresses written into the browser.
# Left alone on purpose: www.google.com (search) and type.googleapis.com (not a server).
set -euo pipefail

HOSTS='accounts\.google\.com|clients[0-9]*\.google\.com|dl\.google\.com|mtalk\.google\.com|connectivitycheck\.gstatic\.com|[a-z0-9-]+-pa\.googleapis\.com|(www|update|safebrowsing|translate|fcm|aida|generativelanguage|oauthaccountmanager|youtubemediaconnect|maps|storage|commondatastorage)\.googleapis\.com'

FILES=$(git grep -lIE "$HOSTS" -- chrome components content services net google_apis \
  | grep -E '\.(cc|h|mm|java)$' \
  | grep -vE '(^|/)(test|tests|testing)/|_(unittest|browsertest|test)\.|Test\.java$' || true)

if [ -z "$FILES" ]; then
  echo "No addresses found: the list or the source layout changed" >&2
  exit 1
fi

echo "$FILES" | HOSTS="$HOSTS" xargs perl -pi -e 's/(?<![A-Za-z0-9.-])($ENV{HOSTS})(?![A-Za-z0-9-]|\.[A-Za-z0-9])/$1.invalid/g'
echo "Blocked Google service addresses in $(echo "$FILES" | wc -l | tr -d ' ') files"
