#!/usr/bin/env bash
set -euo pipefail

APP_NAME="courier-tracking"
MVN_CMD="${MVN_CMD:-mvn}"
PROFILE="${PROFILE:-default}"

echo "==> [$APP_NAME] Running unit tests..."
$MVN_CMD -q -DskipITs=true test

echo "==> [$APP_NAME] Building artifact..."
$MVN_CMD -q -DskipTests package

JAR_PATH="$(ls -1S target/*.jar 2>/dev/null | grep -vE '(original|sources|javadoc)\.jar$' | head -n 1 || true)"

if [[ -z "${JAR_PATH:-}" ]]; then
  echo "ERROR: Could not find built jar under target/*.jar"
  exit 1
fi

echo "==> [$APP_NAME] Starting: $JAR_PATH"
echo "==> Profile: $PROFILE"
echo "==> Press Ctrl+C to stop (graceful)"

JAVA_OPTS="${JAVA_OPTS:--Xms256m -Xmx512m}"

SPRING_PROFILE_OPT="--spring.profiles.active=$PROFILE"
SPRING_OPTS="${SPRING_OPTS:-$SPRING_PROFILE_OPT}"

cleanup() {
  echo
  echo "==> [$APP_NAME] Shutdown signal received. Sending SIGTERM to app (graceful)..."
  if [[ -n "${APP_PID:-}" ]] && kill -0 "$APP_PID" 2>/dev/null; then
    kill -TERM "$APP_PID"
    echo "==> [$APP_NAME] Waiting for process to exit..."
    wait "$APP_PID" || true
  fi
  echo "==> [$APP_NAME] Stopped."
}

trap cleanup INT TERM

java $JAVA_OPTS -jar "$JAR_PATH" $SPRING_OPTS &
APP_PID=$!

wait "$APP_PID"
