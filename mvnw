#!/bin/sh
# Apache Maven Wrapper startup script, version 3.3.2

if [ -z "$JAVA_HOME" ] ; then
  JAVACMD=$(which java 2>/dev/null)
  if [ -z "$JAVACMD" ]; then
    echo "Error: JAVA_HOME is not set and no 'java' found in PATH." >&2
    echo "Please set JAVA_HOME to your JDK 17+ installation." >&2
    exit 1
  fi
else
  JAVACMD="$JAVA_HOME/bin/java"
fi

# Find base dir containing .mvn
MAVEN_PROJECTBASEDIR="${MAVEN_BASEDIR:-}"
if [ -z "$MAVEN_PROJECTBASEDIR" ]; then
  WDIR="$(pwd)"
  while [ ! -d "$WDIR/.mvn" ]; do
    WDIR=$(dirname "$WDIR")
    if [ "$WDIR" = "/" ]; then
      WDIR="$(pwd)"
      break
    fi
  done
  MAVEN_PROJECTBASEDIR="$WDIR"
fi

WRAPPER_JAR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"

if [ -f "$WRAPPER_JAR" ]; then
  exec "$JAVACMD" \
    "-Dmaven.multiModuleProjectDirectory=$MAVEN_PROJECTBASEDIR" \
    -jar "$WRAPPER_JAR" "$@"
fi

# No wrapper jar — fall back to system Maven
if command -v mvn >/dev/null 2>&1; then
  exec mvn "$@"
fi

echo "Maven wrapper jar not found and 'mvn' not in PATH." >&2
echo "Run 'mvn -N wrapper:wrapper' to download the wrapper jar." >&2
exit 1
