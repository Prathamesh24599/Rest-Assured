#!/usr/bin/env python3

import json
import os
import statistics
import xml.etree.ElementTree as ET
from pathlib import Path


def main() -> int:
    report_dir = Path(os.environ.get("SUREFIRE_REPORT_DIR", "target/surefire-reports"))
    output_file = Path(os.environ.get("FLAKY_ANALYSIS_FILE", "target/flaky-tests.json"))
    history_file = Path(os.environ.get("TEST_HISTORY_FILE", ".ci-history/test-history.json"))

    current_results = parse_surefire_reports(report_dir)
    historical_results = load_history(history_file)

    updated_history = historical_results + current_results
    updated_history = updated_history[-1000:]

    analysis = analyze(updated_history)

    output_file.parent.mkdir(parents=True, exist_ok=True)
    output_file.write_text(json.dumps(analysis, indent=2), encoding="utf-8")

    history_file.parent.mkdir(parents=True, exist_ok=True)
    history_file.write_text(
        json.dumps(updated_history, indent=2),
        encoding="utf-8",
    )

    print(json.dumps(analysis, indent=2))

    return 0


def parse_surefire_reports(report_dir: Path) -> list[dict]:
    results = []

    if not report_dir.exists():
        return results

    for xml_file in report_dir.glob("TEST-*.xml"):
        root = ET.parse(xml_file).getroot()

        for testcase in root.findall("testcase"):
            classname = testcase.attrib.get("classname", "")
            name = testcase.attrib.get("name", "")
            duration = float(testcase.attrib.get("time", "0"))

            status = "passed"

            if testcase.find("failure") is not None:
                status = "failed"
            elif testcase.find("error") is not None:
                status = "error"
            elif testcase.find("skipped") is not None:
                status = "skipped"

            results.append(
                {
                    "test": f"{classname}.{name}",
                    "status": status,
                    "duration": duration,
                    "runId": os.environ.get("GITHUB_RUN_ID", "local"),
                    "branch": os.environ.get("GITHUB_REF_NAME", "local"),
                }
            )

    return results


def load_history(history_file: Path) -> list[dict]:
    if not history_file.exists():
        return []

    try:
        data = json.loads(history_file.read_text(encoding="utf-8"))
    except json.JSONDecodeError:
        return []

    if not isinstance(data, list):
        return []

    return data


def analyze(results: list[dict]) -> list[dict]:
    grouped = {}

    for result in results:
        grouped.setdefault(result["test"], []).append(result)

    analysis = []

    for test_name, test_results in grouped.items():
        total = len(test_results)
        failures = sum(1 for item in test_results if item["status"] in ("failed", "error"))
        passes = sum(1 for item in test_results if item["status"] == "passed")
        skips = sum(1 for item in test_results if item["status"] == "skipped")
        failure_rate = failures / total if total else 0
        durations = [float(item.get("duration", 0)) for item in test_results]
        average_duration = statistics.mean(durations) if durations else 0
        duration_std_dev = statistics.pstdev(durations) if len(durations) > 1 else 0

        classification = classify(total, passes, failures, failure_rate)

        analysis.append(
            {
                "test": test_name,
                "totalRuns": total,
                "passes": passes,
                "failures": failures,
                "skips": skips,
                "failureRate": round(failure_rate, 3),
                "averageDurationSeconds": round(average_duration, 3),
                "durationStdDevSeconds": round(duration_std_dev, 3),
                "classification": classification,
            }
        )

    classification_rank = {
        "highly-flaky": 4,
        "possibly-flaky": 3,
        "consistently-failing": 2,
        "insufficient-data": 1,
        "stable": 0,
    }

    return sorted(
        analysis,
        key=lambda item: (
            classification_rank.get(item["classification"], 0),
            item["failureRate"],
            item["durationStdDevSeconds"],
        ),
        reverse=True,
    )


def classify(total: int, passes: int, failures: int, failure_rate: float) -> str:
    if total < 5:
        return "insufficient-data"

    if failures > 0 and passes > 0 and failure_rate < 0.5:
        return "possibly-flaky"

    if failures > 0 and passes > 0 and failure_rate >= 0.5:
        return "highly-flaky"

    if failures > 0 and passes == 0:
        return "consistently-failing"

    return "stable"


if __name__ == "__main__":
    raise SystemExit(main())
