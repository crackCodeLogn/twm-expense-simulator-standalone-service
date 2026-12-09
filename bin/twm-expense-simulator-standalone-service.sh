#!/bin/zsh

if [[ $# -ne 2 ]]; then
    echo "Error: Exactly one argument is required - host and port number of twm-bank-service" >&2
    exit 1
fi

APP_NAME="twm-expense-simulator-standalone-service"
JAVA_PARAM="-Xmx101m"

BIN_PATH=$TWM_HOME_PARENT/TWM/$APP_NAME/bin     #TWM_HOME_PARENT :: exported in .bashrc
JAR_PATH=$BIN_PATH/../target/quarkus-app/quarkus-run.jar
JAVA_PATH=$HOME/.jdks/jdk-current/bin/java

APP_PARAMS=(
  "-Dexpense-simulator.banks-file-location=${BIN_PATH}/../landing/banks.active.json"
  "-Dexpense-simulator.transactions-file-location=${BIN_PATH}/../landing/transactions.active.json"
  "-Dexpense-simulator.simulator-csv-file-location=${BIN_PATH}/../landing/"
  "-Dexpense-simulator.remote-twm-bank-http-host=$1"
  "-Dexpense-simulator.remote-twm-bank-http-port=$2"
)

# set -x # for debugging
echo "Starting '$APP_NAME' with java param: '$JAVA_PARAM', app params: '$APP_PARAMS' at '$JAR_PATH'"
$JAVA_PATH $JAVA_PARAM "${APP_PARAMS[@]}" -jar $JAR_PATH

echo "Finding the latest updated simulator result into the dashboard folder"
LATEST_FILE_NAME=$(ls -t "${BIN_PATH}/../landing/" | head -n 1)
LATEST_FILE=$BIN_PATH/../landing/$LATEST_FILE_NAME
echo "Found latest file: $LATEST_FILE"
cp -uv $LATEST_FILE $DASHBOARD_UI/public/SimulatorResult.csv
echo "Done copying"
