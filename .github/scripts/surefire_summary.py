#!/usr/bin/env python3

import html
import json
import os
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path
from urllib.parse import urlparse


DEFAULT_REPORT_DIR = "target/surefire-reports"
DEFAULT_API_TIMING_DIR = "target/api-timing"
DEFAULT_SUMMARY_FILE = "github-step-summary.md"

DEFAULT_SLOWEST_TEST_LIMIT = 5
DEFAULT_SLOW_API_REQUEST_LIMIT = 10
DEFAULT_ENDPOINT_TIMING_LIMIT = 10

DEFAULT_SLOW_TEST_THRESHOLD_SECONDS = 10.0
DEFAULT_SUITE_DURATION_THRESHOLD_SECONDS = 120.0

DEFAULT_OPENAPI_SPEC_PATH = "src/test/resources/openapi/restful-booker-openapi.yaml"

DEFAULT_ENDPOINT_TIMING_BASELINE_FILE = ".ci-history/endpoint-timing-baseline.json"
DEFAULT_ENDPOINT_TIMING_CURRENT_FILE = ".ci-history/endpoint-timing-current.json"
DEFAULT_ENDPOINT_TIMING_REGRESSION_PERCENT = 50.0

MAX_MESSAGE_LENGTH = 220
MAX_URI_LENGTH = 140


def main() -> int:
    suite_name = sys.argv[1] if len(sys.argv) > 1 else os.environ.get("SUITE_NAME", "unknown-suite")
    target_environment = sys.argv[2] if len(sys.argv) > 2 else os.environ.get("TARGET_ENVIRONMENT", "unknown-env")

    report_dir = Path(os.environ.get("SUREFIRE_REPORT_DIR", DEFAULT_REPORT_DIR))
    api_timing_dir = Path(os.environ.get("API_TIMING_DIR", DEFAULT_API_TIMING_DIR))
    summary_file = Path(os.environ.get("GITHUB_STEP_SUMMARY_FILE", DEFAULT_SUMMARY_FILE))

    slowest_test_limit = get_int_environment_variable(
        "SLOWEST_TEST_LIMIT",
        DEFAULT_SLOWEST_TEST_LIMIT,
    )

    slow_api_request_limit = get_int_environment_variable(
        "SLOW_API_REQUEST_LIMIT",
        DEFAULT_SLOW_API_REQUEST_LIMIT,
    )

    endpoint_timing_limit = get_int_environment_variable(
        "ENDPOINT_TIMING_LIMIT",
        DEFAULT_ENDPOINT_TIMING_LIMIT,
    )

    slow_test_threshold_seconds = get_float_environment_variable(
        "SLOW_TEST_THRESHOLD_SECONDS",
        DEFAULT_SLOW_TEST_THRESHOLD_SECONDS,
    )

    suite_duration_threshold_seconds = get_float_environment_variable(
        "SUITE_DURATION_THRESHOLD_SECONDS",
        DEFAULT_SUITE_DURATION_THRESHOLD_SECONDS,
    )

    summary, summary_result = build_summary(
        suite_name=suite_name,
        target_environment=target_environment,
        report_dir=report_dir,
        api_timing_dir=api_timing_dir,
        slowest_test_limit=slowest_test_limit,
        slow_api_request_limit=slow_api_request_limit,
        endpoint_timing_limit=endpoint_timing_limit,
        slow_test_threshold_seconds=slow_test_threshold_seconds,
        suite_duration_threshold_seconds=suite_duration_threshold_seconds,
    )

    summary_file.write_text(summary, encoding="utf-8")
    print(summary)

    github_step_summary = os.environ.get("GITHUB_STEP_SUMMARY")

    if github_step_summary:
        with open(github_step_summary, "a", encoding="utf-8") as file:
            file.write(summary)
            file.write("\n")

    if should_fail_on_slow_tests(summary_result):
        print("Failing workflow because slow test threshold was exceeded.")
        return 1

    if should_fail_on_slow_suite(summary_result):
        print("Failing workflow because suite duration threshold was exceeded.")
        return 1

    return 0


def build_summary(
    suite_name: str,
    target_environment: str,
    report_dir: Path,
    api_timing_dir: Path,
    slowest_test_limit: int,
    slow_api_request_limit: int,
    endpoint_timing_limit: int,
    slow_test_threshold_seconds: float,
    suite_duration_threshold_seconds: float,
) -> tuple[str, dict]:
    test_results = parse_surefire_reports(report_dir)

    total_tests = len(test_results)
    failed_tests = [test for test in test_results if test["status"] in ("failed", "error")]
    skipped_tests = [test for test in test_results if test["status"] == "skipped"]
    passed_tests = [test for test in test_results if test["status"] == "passed"]

    total_duration_seconds = sum(test["duration"] for test in test_results)

    slow_tests = [
        test for test in test_results
        if test["duration"] >= slow_test_threshold_seconds
    ]

    slowest_tests = sorted(
        test_results,
        key=lambda item: item["duration"],
        reverse=True,
    )[:slowest_test_limit]

    slow_api_requests = load_slow_api_requests(api_timing_dir)
    api_timing_entries = load_api_timing_entries(api_timing_dir)

    openapi_spec_path = Path(os.environ.get(
        "OPENAPI_SPEC_PATH",
        DEFAULT_OPENAPI_SPEC_PATH,
    ))
    openapi_endpoint_patterns = load_openapi_endpoint_patterns(openapi_spec_path)

    endpoint_timing_stats = aggregate_endpoint_timing(
        api_timing_entries,
        openapi_endpoint_patterns,
    )

    baseline_file = Path(os.environ.get(
        "ENDPOINT_TIMING_BASELINE_FILE",
        DEFAULT_ENDPOINT_TIMING_BASELINE_FILE,
    ))

    current_file = Path(os.environ.get(
        "ENDPOINT_TIMING_CURRENT_FILE",
        DEFAULT_ENDPOINT_TIMING_CURRENT_FILE,
    ))

    regression_percent = get_float_environment_variable(
        "ENDPOINT_TIMING_REGRESSION_PERCENT",
        DEFAULT_ENDPOINT_TIMING_REGRESSION_PERCENT,
    )

    baseline_stats = load_endpoint_timing_baseline(baseline_file)
    endpoint_timing_trends = build_endpoint_timing_trend(
        baseline_stats,
        endpoint_timing_stats,
        regression_percent,
    )

    write_endpoint_timing_current_file(endpoint_timing_stats, current_file)

    suite_duration_exceeded = total_duration_seconds >= suite_duration_threshold_seconds

    summary_result = {
        "slow_test_count": len(slow_tests),
        "suite_duration_exceeded": suite_duration_exceeded,
        "failed_test_count": len(failed_tests),
    }

    lines = [
        "# API Test Summary",
        "",
        f"- **Suite:** `{suite_name}`",
        f"- **Environment:** `{target_environment}`",
        "",
        "## Result Counts",
        "",
        "| Total | Passed | Failed/Error | Skipped | Duration |",
        "|---:|---:|---:|---:|---:|",
        (
            f"| {total_tests} | {len(passed_tests)} | {len(failed_tests)} | "
            f"{len(skipped_tests)} | {total_duration_seconds:.2f}s |"
        ),
        "",
    ]

    if failed_tests:
        lines.extend(build_failed_tests_table(failed_tests))
        lines.append("")

    if slowest_test_limit > 0:
        lines.extend(build_slowest_tests_table(slowest_tests))
        lines.append("")

    lines.extend(build_slow_test_warnings_table(slow_tests, slow_test_threshold_seconds))
    lines.append("")

    lines.extend(
        build_suite_duration_warning(
            total_duration_seconds,
            suite_duration_threshold_seconds,
        )
    )
    lines.append("")

    if slow_api_request_limit > 0:
        lines.extend(build_slow_api_requests_table(slow_api_requests, slow_api_request_limit))
        lines.append("")

    if endpoint_timing_limit > 0:
        lines.extend(build_endpoint_timing_table(endpoint_timing_stats, endpoint_timing_limit))
        lines.append("")

    lines.extend(build_endpoint_timing_trend_table(endpoint_timing_trends))
    lines.append("")

    if not failed_tests:
        lines.append("✅ All tests passed.")
    else:
        lines.append("❌ One or more tests failed.")

    lines.append("")

    return "\n".join(lines), summary_result


def parse_surefire_reports(report_dir: Path) -> list[dict]:
    if not report_dir.exists() or not report_dir.is_dir():
        return []

    test_results = []

    for xml_file in sorted(report_dir.glob("TEST-*.xml")):
        try:
            root = ET.parse(xml_file).getroot()
        except ET.ParseError:
            continue

        for testcase in root.findall("testcase"):
            classname = testcase.attrib.get("classname", "")
            name = testcase.attrib.get("name", "")
            duration = to_float(testcase.attrib.get("time", "0"))

            status = "passed"
            message = ""

            failure = testcase.find("failure")
            error = testcase.find("error")
            skipped = testcase.find("skipped")

            if failure is not None:
                status = "failed"
                message = failure.attrib.get("message", "") or (failure.text or "")
            elif error is not None:
                status = "error"
                message = error.attrib.get("message", "") or (error.text or "")
            elif skipped is not None:
                status = "skipped"
                message = skipped.attrib.get("message", "") or (skipped.text or "")

            test_results.append(
                {
                    "class": classname,
                    "name": name,
                    "test": f"{classname}.{name}",
                    "duration": duration,
                    "status": status,
                    "message": truncate(clean_text(message), MAX_MESSAGE_LENGTH),
                    "source": str(xml_file),
                }
            )

    return test_results


def build_failed_tests_table(failed_tests: list[dict]) -> list[str]:
    lines = [
        "## Failed Tests",
        "",
        "| Test | Status | Message |",
        "|---|---|---|",
    ]

    for test in failed_tests:
        lines.append(
            f"| `{escape_markdown_table_cell(test['test'])}` | "
            f"{escape_markdown_table_cell(test['status'])} | "
            f"{escape_markdown_table_cell(test['message'])} |"
        )

    return lines


def build_slowest_tests_table(slowest_tests: list[dict]) -> list[str]:
    lines = [
        "## Slowest Tests",
        "",
    ]

    if not slowest_tests:
        lines.append("ℹ️ No test results were found.")
        return lines

    lines.extend(
        [
            "| Test | Duration | Status |",
            "|---|---:|---|",
        ]
    )

    for test in slowest_tests:
        lines.append(
            f"| `{escape_markdown_table_cell(test['test'])}` | "
            f"{test['duration']:.2f}s | "
            f"{escape_markdown_table_cell(test['status'])} |"
        )

    return lines


def build_slow_test_warnings_table(
    slow_tests: list[dict],
    threshold_seconds: float,
) -> list[str]:
    lines = [
        "## Slow Test Warnings",
        "",
    ]

    if not slow_tests:
        lines.append(f"✅ No tests exceeded `{threshold_seconds:.2f}s`.")
        return lines

    lines.extend(
        [
            f"⚠️ `{len(slow_tests)}` test(s) exceeded `{threshold_seconds:.2f}s`.",
            "",
            "| Test | Duration |",
            "|---|---:|",
        ]
    )

    for test in sorted(slow_tests, key=lambda item: item["duration"], reverse=True):
        lines.append(
            f"| `{escape_markdown_table_cell(test['test'])}` | {test['duration']:.2f}s |"
        )

    return lines


def build_suite_duration_warning(
    total_duration_seconds: float,
    threshold_seconds: float,
) -> list[str]:
    lines = [
        "## Suite Duration Warning",
        "",
    ]

    if total_duration_seconds >= threshold_seconds:
        lines.append(
            f"⚠️ Suite duration `{total_duration_seconds:.2f}s` exceeded threshold `{threshold_seconds:.2f}s`."
        )
    else:
        lines.append(
            f"✅ Suite duration `{total_duration_seconds:.2f}s` is within threshold `{threshold_seconds:.2f}s`."
        )

    return lines


def load_slow_api_requests(api_timing_dir: Path) -> list[dict]:
    slow_api_file = api_timing_dir / "slow-api-requests.json"

    if not slow_api_file.exists() or not slow_api_file.is_file():
        return []

    try:
        with slow_api_file.open("r", encoding="utf-8") as file:
            data = json.load(file)
    except (json.JSONDecodeError, OSError):
        return []

    if not isinstance(data, list):
        return []

    return [entry for entry in data if isinstance(entry, dict)]


def load_api_timing_entries(api_timing_dir: Path) -> list[dict]:
    api_timing_file = api_timing_dir / "api-timing.json"

    if not api_timing_file.exists() or not api_timing_file.is_file():
        return []

    try:
        with api_timing_file.open("r", encoding="utf-8") as file:
            data = json.load(file)
    except (json.JSONDecodeError, OSError):
        return []

    if not isinstance(data, list):
        return []

    return [entry for entry in data if isinstance(entry, dict)]


def build_slow_api_requests_table(
    slow_api_requests: list[dict],
    limit: int,
) -> list[str]:
    lines = [
        "## Slow API Requests",
        "",
    ]

    if not slow_api_requests:
        lines.append("✅ No slow API requests were recorded.")
        return lines

    limited_requests = sorted(
        slow_api_requests,
        key=lambda item: to_int(item.get("durationMs")),
        reverse=True,
    )[:limit]

    lines.extend(
        [
            f"Showing top `{len(limited_requests)}` slow API request(s).",
            "",
            "| Test | Request | Status | Duration | Threshold |",
            "|---|---|---:|---:|---:|",
        ]
    )

    for request in limited_requests:
        test_method = escape_markdown_table_cell(str(request.get("testMethod", "")))
        http_method = escape_markdown_table_cell(str(request.get("httpMethod", "")))
        uri = truncate(str(request.get("uri", "")), MAX_URI_LENGTH)
        uri = escape_markdown_table_cell(uri)
        status_code = request.get("statusCode", "")
        duration = request.get("durationMs", "")
        threshold = request.get("thresholdMs", "")

        lines.append(
            f"| `{test_method}` | `{http_method} {uri}` | {status_code} | {duration} ms | {threshold} ms |"
        )

    if len(slow_api_requests) > limit:
        remaining = len(slow_api_requests) - limit
        lines.append("")
        lines.append(
            f"> `{remaining}` more slow API request(s) are available in `slow-api-requests.json`."
        )

    return lines


def load_openapi_endpoint_patterns(openapi_spec_path: Path) -> list[dict]:
    if not openapi_spec_path.exists() or not openapi_spec_path.is_file():
        return []

    patterns = []
    current_path = None

    try:
        lines = openapi_spec_path.read_text(encoding="utf-8").splitlines()
    except OSError:
        return []

    in_paths_section = False

    for line in lines:
        stripped = line.strip()

        if stripped == "paths:":
            in_paths_section = True
            continue

        if in_paths_section and line and not line.startswith(" ") and stripped.endswith(":"):
            in_paths_section = False
            current_path = None

        if not in_paths_section:
            continue

        if line.startswith("  /") and stripped.endswith(":"):
            current_path = stripped[:-1]
            continue

        if current_path and line.startswith("    "):
            method_candidate = stripped.rstrip(":").lower()

            if method_candidate in (
                "get",
                "post",
                "put",
                "patch",
                "delete",
                "head",
                "options",
                "trace",
            ):
                patterns.append(
                    {
                        "method": method_candidate.upper(),
                        "template": current_path,
                        "regex": compile_openapi_path_template(current_path),
                    }
                )

    return patterns


def compile_openapi_path_template(path_template: str):
    if path_template == "/":
        return re.compile(r"^/$")

    regex = "^"

    for segment in path_template.strip("/").split("/"):
        regex += "/"

        if segment.startswith("{") and segment.endswith("}"):
            regex += r"[^/]+"
        else:
            regex += re.escape(segment)

    regex += "$"

    return re.compile(regex)


def normalize_endpoint(
    http_method: str,
    uri: str,
    openapi_endpoint_patterns: list[dict],
) -> str:
    method = str(http_method or "UNKNOWN").upper()
    path = extract_path(uri)

    openapi_match = find_openapi_endpoint_match(
        method,
        path,
        openapi_endpoint_patterns,
    )

    if openapi_match:
        return f"{method} {openapi_match}"

    normalized_path = normalize_path_ids(path)

    return f"{method} {normalized_path}"


def find_openapi_endpoint_match(
    method: str,
    path: str,
    openapi_endpoint_patterns: list[dict],
) -> str | None:
    for pattern in openapi_endpoint_patterns:
        if pattern["method"] != method:
            continue

        if pattern["regex"].match(path):
            return pattern["template"]

    return None


def extract_path(uri: str) -> str:
    if not uri:
        return "/unknown"

    parsed_uri = urlparse(uri)

    if parsed_uri.path:
        return parsed_uri.path

    if uri.startswith("/"):
        return uri.split("?", 1)[0]

    return "/unknown"


def normalize_path_ids(path: str) -> str:
    if not path:
        return "/unknown"

    path_segments = path.strip("/").split("/")

    if not path_segments or path_segments == [""]:
        return "/"

    normalized_segments = []

    for segment in path_segments:
        normalized_segments.append(normalize_path_segment(segment))

    return "/" + "/".join(normalized_segments)


def normalize_path_segment(segment: str) -> str:
    if is_numeric_id(segment):
        return "{id}"

    if is_uuid(segment):
        return "{id}"

    return segment


def is_numeric_id(value: str) -> bool:
    return bool(re.fullmatch(r"\d+", value or ""))


def is_uuid(value: str) -> bool:
    return bool(
        re.fullmatch(
            r"[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}",
            value or "",
        )
    )


def aggregate_endpoint_timing(
    api_timing_entries: list[dict],
    openapi_endpoint_patterns: list[dict],
) -> list[dict]:
    grouped_entries = {}

    for entry in api_timing_entries:
        endpoint = normalize_endpoint(
            entry.get("httpMethod", "UNKNOWN"),
            entry.get("uri", ""),
            openapi_endpoint_patterns,
        )

        duration_ms = to_int(entry.get("durationMs"))
        is_slow = bool(entry.get("slow", False))

        if endpoint not in grouped_entries:
            grouped_entries[endpoint] = {
                "endpoint": endpoint,
                "durationsMs": [],
                "slowCount": 0,
            }

        stats = grouped_entries[endpoint]
        stats["durationsMs"].append(duration_ms)

        if is_slow:
            stats["slowCount"] += 1

    endpoint_stats = []

    for stats in grouped_entries.values():
        durations = stats["durationsMs"]
        count = len(durations)

        endpoint_stats.append(
            {
                "endpoint": stats["endpoint"],
                "count": count,
                "averageDurationMs": round(sum(durations) / count) if count else 0,
                "p50DurationMs": percentile(durations, 50),
                "p90DurationMs": percentile(durations, 90),
                "p95DurationMs": percentile(durations, 95),
                "minDurationMs": min(durations) if durations else 0,
                "maxDurationMs": max(durations) if durations else 0,
                "slowCount": stats["slowCount"],
            }
        )

    return sorted(
        endpoint_stats,
        key=lambda endpoint: (
            endpoint["maxDurationMs"],
            endpoint["averageDurationMs"],
            endpoint["count"],
        ),
        reverse=True,
    )


def percentile(values: list[int], percentile_value: int) -> int:
    if not values:
        return 0

    sorted_values = sorted(values)

    if len(sorted_values) == 1:
        return sorted_values[0]

    rank = round((percentile_value / 100) * (len(sorted_values) - 1))

    return sorted_values[rank]


def build_endpoint_timing_table(
    endpoint_timing_stats: list[dict],
    limit: int,
) -> list[str]:
    lines = [
        "## API Timing by Endpoint",
        "",
    ]

    if not endpoint_timing_stats:
        lines.append("✅ No API timing entries were recorded.")
        return lines

    limited_stats = endpoint_timing_stats[:limit]

    lines.extend(
        [
            f"Showing top `{len(limited_stats)}` endpoint timing row(s), sorted by max duration.",
            "",
            "| Endpoint | Count | Avg | P50 | P90 | P95 | Min | Max | Slow |",
            "|---|---:|---:|---:|---:|---:|---:|---:|---:|",
        ]
    )

    for stats in limited_stats:
        endpoint = escape_markdown_table_cell(stats["endpoint"])

        lines.append(
            f"| `{endpoint}` | {stats['count']} | "
            f"{stats['averageDurationMs']} ms | "
            f"{stats['p50DurationMs']} ms | "
            f"{stats['p90DurationMs']} ms | "
            f"{stats['p95DurationMs']} ms | "
            f"{stats['minDurationMs']} ms | "
            f"{stats['maxDurationMs']} ms | "
            f"{stats['slowCount']} |"
        )

    if len(endpoint_timing_stats) > limit:
        remaining = len(endpoint_timing_stats) - limit
        lines.append("")
        lines.append(
            f"> `{remaining}` more endpoint timing row(s) are available in `api-timing.json`."
        )

    return lines


def write_endpoint_timing_current_file(endpoint_timing_stats: list[dict], output_file: Path) -> None:
    output_file.parent.mkdir(parents=True, exist_ok=True)

    with output_file.open("w", encoding="utf-8") as file:
        json.dump(endpoint_timing_stats, file, indent=2)
        file.write("\n")


def load_endpoint_timing_baseline(baseline_file: Path) -> list[dict]:
    if not baseline_file.exists() or not baseline_file.is_file():
        return []

    try:
        with baseline_file.open("r", encoding="utf-8") as file:
            data = json.load(file)
    except (json.JSONDecodeError, OSError):
        return []

    if not isinstance(data, list):
        return []

    return [entry for entry in data if isinstance(entry, dict)]


def build_endpoint_timing_trend(
    baseline_stats: list[dict],
    current_stats: list[dict],
    regression_percent: float,
) -> list[dict]:
    baseline_by_endpoint = {
        entry.get("endpoint"): entry
        for entry in baseline_stats
        if entry.get("endpoint")
    }

    trends = []

    for current in current_stats:
        endpoint = current.get("endpoint")
        baseline = baseline_by_endpoint.get(endpoint)

        if not baseline:
            continue

        previous_avg = to_int(baseline.get("averageDurationMs"))
        current_avg = to_int(current.get("averageDurationMs"))

        if previous_avg <= 0:
            continue

        change_percent = ((current_avg - previous_avg) / previous_avg) * 100

        trends.append(
            {
                "endpoint": endpoint,
                "previousAvgMs": previous_avg,
                "currentAvgMs": current_avg,
                "changePercent": change_percent,
                "regressed": change_percent >= regression_percent,
            }
        )

    return sorted(
        trends,
        key=lambda trend: abs(trend["changePercent"]),
        reverse=True,
    )


def build_endpoint_timing_trend_table(trends: list[dict]) -> list[str]:
    lines = [
        "## API Timing Trend",
        "",
    ]

    if not trends:
        lines.append("ℹ️ No endpoint timing baseline was available for comparison.")
        return lines

    lines.extend(
        [
            "| Endpoint | Previous Avg | Current Avg | Change |",
            "|---|---:|---:|---:|",
        ]
    )

    for trend in trends:
        endpoint = escape_markdown_table_cell(trend["endpoint"])
        marker = " ⚠️" if trend["regressed"] else ""

        lines.append(
            f"| `{endpoint}` | {trend['previousAvgMs']} ms | "
            f"{trend['currentAvgMs']} ms | "
            f"{trend['changePercent']:+.1f}%{marker} |"
        )

    return lines


def should_fail_on_slow_tests(summary_result: dict) -> bool:
    fail_on_slow_tests = os.environ.get("FAIL_ON_SLOW_TESTS", "false").lower() == "true"
    return fail_on_slow_tests and summary_result.get("slow_test_count", 0) > 0


def should_fail_on_slow_suite(summary_result: dict) -> bool:
    fail_on_slow_suite = os.environ.get("FAIL_ON_SLOW_SUITE", "false").lower() == "true"
    return fail_on_slow_suite and summary_result.get("suite_duration_exceeded", False)


def get_int_environment_variable(name: str, default_value: int) -> int:
    value = os.environ.get(name)

    if value is None or value.strip() == "":
        return default_value

    try:
        return int(value)
    except ValueError:
        return default_value


def get_float_environment_variable(name: str, default_value: float) -> float:
    value = os.environ.get(name)

    if value is None or value.strip() == "":
        return default_value

    try:
        return float(value)
    except ValueError:
        return default_value


def to_int(value) -> int:
    try:
        return int(value)
    except (TypeError, ValueError):
        return 0


def to_float(value) -> float:
    try:
        return float(value)
    except (TypeError, ValueError):
        return 0.0


def clean_text(value: str) -> str:
    return html.escape(str(value or "").replace("\r", " ").replace("\n", " ").strip())


def truncate(value: str, max_length: int) -> str:
    if value is None:
        return ""

    if len(value) <= max_length:
        return value

    return value[: max_length - 3] + "..."


def escape_markdown_table_cell(value: str) -> str:
    return str(value or "").replace("|", "\\|").replace("\r", " ").replace("\n", " ")


if __name__ == "__main__":
    raise SystemExit(main())
