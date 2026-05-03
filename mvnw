#!/bin/sh
# ----------------------------------------------------------------------------
# Apache Maven Wrapper startup script (only-script distribution).
# Downloads and uses the Maven version pinned in .mvn/wrapper/maven-wrapper.properties.
# ----------------------------------------------------------------------------

set -e

WRAPPER_PROPERTIES="$(dirname "$0")/.mvn/wrapper/maven-wrapper.properties"
if [ ! -f "$WRAPPER_PROPERTIES" ]; then
  echo "Cannot find $WRAPPER_PROPERTIES" >&2
  exit 1
fi

DISTRIBUTION_URL="$(grep '^distributionUrl=' "$WRAPPER_PROPERTIES" | cut -d= -f2-)"
MAVEN_HOME="$HOME/.m2/wrapper/dists/$(echo "$DISTRIBUTION_URL" | sed 's|.*/||; s|\.zip$||')"

if [ ! -d "$MAVEN_HOME" ]; then
  echo "Downloading Maven from $DISTRIBUTION_URL" >&2
  TMPZIP="$(mktemp)"
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$DISTRIBUTION_URL" -o "$TMPZIP"
  elif command -v wget >/dev/null 2>&1; then
    wget -q "$DISTRIBUTION_URL" -O "$TMPZIP"
  else
    echo "Need curl or wget to bootstrap Maven" >&2
    exit 1
  fi
  mkdir -p "$(dirname "$MAVEN_HOME")"
  unzip -q "$TMPZIP" -d "$(dirname "$MAVEN_HOME")"
  rm -f "$TMPZIP"
fi

exec "$MAVEN_HOME/bin/mvn" "$@"
