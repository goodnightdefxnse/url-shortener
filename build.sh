#!/bin/bash
set -e

echo Downloading dependencies...
lein deps

echo Building standalone JAR...
lein uberjar

echo Build completed!
