#!/usr/bin/env bash

set -euo pipefail

echo "Running API smoke suite..."
mvn clean test -Papi-smoke -Denv=local

echo "Running API contract suite..."
mvn clean test -Papi-contract -Denv=local

echo "Running API negative suite..."
mvn clean test -Papi-negative -Denv=local

echo "Running API regression suite..."
mvn clean test -Papi-regression -Denv=local

echo "Generating GitHub-style summary..."
python3 .github/scripts/surefire_summary.py api-regression local

echo "Generating Allure report..."
mvn allure:report

echo "Building Docker image..."
docker build -t api-automation-tests .

echo "Running Docker smoke suite..."
docker run --rm api-automation-tests mvn clean test -Papi-smoke -Denv=local

echo "Framework verification completed successfully."
