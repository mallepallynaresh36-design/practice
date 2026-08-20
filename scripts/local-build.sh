#!/bin/bash
set -e
mvn -B clean test package
echo "WAR created:"
ls -lh target/*.war
