#!/usr/bin/env bash
# 项目局部 JDK/Gradle：不动全局 JAVA_HOME
set -euo pipefail
cd "$(dirname "$0")/.."
export JAVA_HOME="$PWD/.tools/jdk21/jdk-21.0.13.1+2"
export ANDROID_HOME="D:/Android/Sdk"
export ANDROID_SDK_ROOT="D:/Android/Sdk"
exec ./gradlew "$@"
