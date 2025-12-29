#!/bin/sh
# Maven Wrapper script

set -e

# Find project base dir
SCRIPT_DIR=$(dirname "$0")
cd "$SCRIPT_DIR"
BASE_DIR=$(pwd)

# Maven wrapper jar location
WRAPPER_JAR="$BASE_DIR/.mvn/wrapper/maven-wrapper.jar"
WRAPPER_PROPERTIES="$BASE_DIR/.mvn/wrapper/maven-wrapper.properties"

# Download wrapper jar if not present
if [ ! -f "$WRAPPER_JAR" ]; then
    echo "Downloading Maven Wrapper..."

    if [ -f "$WRAPPER_PROPERTIES" ]; then
        WRAPPER_URL=$(grep "wrapperUrl" "$WRAPPER_PROPERTIES" | cut -d'=' -f2-)
    fi

    if [ -z "$WRAPPER_URL" ]; then
        WRAPPER_URL="https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar"
    fi

    if command -v curl > /dev/null 2>&1; then
        curl -sL -o "$WRAPPER_JAR" "$WRAPPER_URL"
    elif command -v wget > /dev/null 2>&1; then
        wget -q -O "$WRAPPER_JAR" "$WRAPPER_URL"
    else
        echo "Error: curl or wget is required to download Maven Wrapper"
        exit 1
    fi
fi

# Get Maven distribution URL
if [ -f "$WRAPPER_PROPERTIES" ]; then
    MAVEN_URL=$(grep "distributionUrl" "$WRAPPER_PROPERTIES" | cut -d'=' -f2-)
fi

if [ -z "$MAVEN_URL" ]; then
    MAVEN_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip"
fi

# Maven home directory
MAVEN_HOME="$HOME/.m2/wrapper/dists/apache-maven-3.9.6"

# Download and extract Maven if not present
if [ ! -d "$MAVEN_HOME" ]; then
    echo "Downloading Maven..."
    mkdir -p "$HOME/.m2/wrapper/dists"
    MAVEN_ZIP="$HOME/.m2/wrapper/apache-maven.zip"

    if command -v curl > /dev/null 2>&1; then
        curl -sL -o "$MAVEN_ZIP" "$MAVEN_URL"
    elif command -v wget > /dev/null 2>&1; then
        wget -q -O "$MAVEN_ZIP" "$MAVEN_URL"
    fi

    echo "Extracting Maven..."
    unzip -q "$MAVEN_ZIP" -d "$HOME/.m2/wrapper/dists"
    rm "$MAVEN_ZIP"
fi

# Run Maven
export MAVEN_HOME
export PATH="$MAVEN_HOME/bin:$PATH"
exec "$MAVEN_HOME/bin/mvn" "$@"
