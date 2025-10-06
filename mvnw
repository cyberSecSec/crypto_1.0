#!/bin/sh
# Apache Maven Wrapper startup script for POSIX shells
set -e

WRAPPER_DIR="$(dirname "$0")/.mvn/wrapper"
WRAPPER_JAR="$WRAPPER_DIR/maven-wrapper.jar"
WRAPPER_PROPS="$WRAPPER_DIR/maven-wrapper.properties"

if [ ! -f "$WRAPPER_JAR" ]; then
  if [ -f "$WRAPPER_PROPS" ]; then
    . "$WRAPPER_PROPS"
  fi
  jarUrl=${wrapperUrl:-"https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar"}
  mkdir -p "$WRAPPER_DIR"
  echo "Downloading Maven Wrapper jar from $jarUrl" >&2
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL -o "$WRAPPER_JAR" "$jarUrl"
  elif command -v wget >/dev/null 2>&1; then
    wget -q -O "$WRAPPER_JAR" "$jarUrl"
  else
    echo "Error: curl or wget is required to download the Maven Wrapper" >&2
    exit 1
  fi
fi

JAVA_EXEC="${JAVA_HOME:+$JAVA_HOME/bin/}java"
exec "$JAVA_EXEC" -cp "$WRAPPER_JAR" org.apache.maven.wrapper.MavenWrapperMain "$@"

