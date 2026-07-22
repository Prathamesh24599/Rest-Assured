#!/usr/bin/env python3

import os
import subprocess


def main() -> int:
    suite_name = os.environ.get("SUITE_NAME", "api-smoke")
    target_environment = os.environ.get("TARGET_ENVIRONMENT", "stage")

    print(f"Running chaos validation suite: {suite_name} / {target_environment}")

    run_command([
        "mvn",
        "clean",
        "test",
        f"-P{suite_name}",
        f"-Denv={target_environment}",
    ])

    print("Chaos validation completed successfully.")

    return 0


def run_command(command: list[str]) -> None:
    print("Executing command:")
    print(" ".join(command))

    completed_process = subprocess.run(command)

    if completed_process.returncode != 0:
        raise SystemExit(completed_process.returncode)


if __name__ == "__main__":
    raise SystemExit(main())
