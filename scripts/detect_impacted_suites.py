#!/usr/bin/env python3

import json
import subprocess
import sys
from pathlib import Path


DEFAULT_SUITES = ["api-smoke"]

RULES = [
    {
        "name": "authentication changes",
        "patterns": [
            "src/test/java/api/tests/Auth",
            "src/test/java/api/services/Auth",
            "src/test/java/api/client/Auth",
            "src/test/java/api/manager/Authentication",
            "src/test/java/api/manager/Token",
            "src/test/java/api/models/auth",
            "src/test/java/api/data/Auth",
        ],
        "suites": ["api-smoke", "api-regression"],
    },
    {
        "name": "booking changes",
        "patterns": [
            "src/test/java/api/tests/Booking",
            "src/test/java/api/services/Booking",
            "src/test/java/api/client/Booking",
            "src/test/java/api/models/booking",
            "src/test/java/api/data/Booking",
            "src/test/resources/testdata/booking",
        ],
        "suites": ["api-crud", "api-regression"],
    },
    {
        "name": "contract changes",
        "patterns": [
            "schema",
            "schemas",
            "contract",
            "openapi",
            "src/test/resources/openapi",
            "src/test/resources/schemas",
        ],
        "suites": ["api-contract"],
    },
    {
        "name": "negative test changes",
        "patterns": [
            "Negative",
            "negative",
            "invalid",
            "src/test/resources/testdata/invalid",
        ],
        "suites": ["api-negative"],
    },
    {
        "name": "security test changes",
        "patterns": [
            "Security",
            "security",
            "src/test/resources/testdata/security",
        ],
        "suites": ["api-negative", "api-regression"],
    },
    {
        "name": "framework core changes",
        "patterns": [
            "src/test/java/api/base",
            "src/test/java/api/config",
            "src/test/java/api/filters",
            "src/test/java/api/listeners",
            "src/test/java/api/retry",
            "src/test/java/api/timing",
            "src/test/java/api/capture",
            "src/test/java/api/reporting",
            "src/test/java/api/utils",
        ],
        "suites": ["api-smoke", "api-contract", "api-regression"],
    },
    {
        "name": "suite or config changes",
        "patterns": [
            "src/test/resources/suites",
            "src/test/resources/config",
            "src/test/resources/application.properties",
            "src/test/resources/log4j2.xml",
            "src/test/resources/allure.properties",
        ],
        "suites": ["api-smoke", "api-regression"],
    },
    {
        "name": "build changes",
        "patterns": [
            "pom.xml",
            "Dockerfile",
            "docker-compose",
            ".github/workflows/api-tests.yml",
        ],
        "suites": ["api-smoke", "api-contract", "api-regression"],
    },
]


def main() -> int:
    base_ref = sys.argv[1] if len(sys.argv) > 1 else "origin/main"
    changed_files = get_changed_files(base_ref)

    impacted_suites = set()

    for changed_file in changed_files:
        for rule in RULES:
            if matches_any_pattern(changed_file, rule["patterns"]):
                impacted_suites.update(rule["suites"])

    if not impacted_suites and should_run_default(changed_files):
        impacted_suites.update(DEFAULT_SUITES)

    result = sorted(impacted_suites)

    print(json.dumps(result))

    return 0


def get_changed_files(base_ref: str) -> list[str]:
    command = ["git", "diff", "--name-only", f"{base_ref}...HEAD"]

    try:
        completed_process = subprocess.run(
            command,
            check=True,
            capture_output=True,
            text=True,
        )
    except subprocess.CalledProcessError:
        fallback_command = ["git", "diff", "--name-only", "HEAD~1", "HEAD"]

        completed_process = subprocess.run(
            fallback_command,
            check=False,
            capture_output=True,
            text=True,
        )

        if completed_process.returncode != 0:
            return []

    return [
        line.strip()
        for line in completed_process.stdout.splitlines()
        if line.strip()
    ]


def matches_any_pattern(file_path: str, patterns: list[str]) -> bool:
    normalized_path = file_path.replace("\\", "/").lower()

    return any(pattern.lower() in normalized_path for pattern in patterns)


def should_run_default(changed_files: list[str]) -> bool:
    if not changed_files:
        return True

    documentation_only_patterns = [
        ".md",
        "docs/",
        "README.md",
    ]

    for changed_file in changed_files:
        normalized_path = changed_file.replace("\\", "/")

        if not any(pattern in normalized_path for pattern in documentation_only_patterns):
            return True

    return False


if __name__ == "__main__":
    raise SystemExit(main())
