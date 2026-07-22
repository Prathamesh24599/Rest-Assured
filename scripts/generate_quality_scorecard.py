import json
from pathlib import Path


def main() -> int:
    ownership_file = Path("config/service-ownership.json")

    if not ownership_file.exists():
        print("config/service-ownership.json not found. Cannot generate scorecard.")
        return 1

    ownership = json.loads(ownership_file.read_text(encoding="utf-8"))
    endpoint_timing = load_json(".ci-history/endpoint-timing-current.json", [])
    flaky_tests = load_json("target/flaky-tests.json", [])

    scorecards = []

    for service in ownership.get("services", []):
        scorecards.append(build_scorecard(service, endpoint_timing, flaky_tests))

    Path("target").mkdir(exist_ok=True)
    Path("target/quality-scorecard.json").write_text(
        json.dumps(scorecards, indent=2),
        encoding="utf-8",
    )

    markdown = to_markdown(scorecards)

    Path("target/quality-scorecard.md").write_text(
        markdown,
        encoding="utf-8",
    )

    print(markdown)

    return 0


def build_scorecard(service: dict,
                    endpoint_timing: list[dict],
                    flaky_tests: list[dict]) -> dict:
    score = 100
    reasons = []

    service_endpoints = service.get("endpoints", [])

    slow_endpoints = [
        item for item in endpoint_timing
        if endpoint_matches_service(item.get("endpoint", ""), service_endpoints)
        and int(item.get("p95DurationMs", 0)) > int(service.get("p95ThresholdMs", 1500))
    ]

    flaky_count = sum(
        1 for item in flaky_tests
        if item.get("classification") in ("possibly-flaky", "highly-flaky")
        and service_matches_test(service, item.get("test", ""))
    )

    consistently_failing_count = sum(
        1 for item in flaky_tests
        if item.get("classification") == "consistently-failing"
        and service_matches_test(service, item.get("test", ""))
    )

    if slow_endpoints:
        penalty = min(20, len(slow_endpoints) * 5)
        score -= penalty
        reasons.append(f"{len(slow_endpoints)} slow endpoint(s) over p95 threshold")

    if flaky_count:
        penalty = min(20, flaky_count * 5)
        score -= penalty
        reasons.append(f"{flaky_count} flaky test(s)")

    if consistently_failing_count:
        penalty = min(30, consistently_failing_count * 10)
        score -= penalty
        reasons.append(f"{consistently_failing_count} consistently failing test(s)")

    return {
        "service": service["service"],
        "team": service["team"],
        "score": max(score, 0),
        "reasons": reasons or ["No major issues detected"],
    }


def endpoint_matches_service(endpoint: str, service_endpoints: list[str]) -> bool:
    return any(service_endpoint in endpoint for service_endpoint in service_endpoints)


def service_matches_test(service: dict, test_name: str) -> bool:
    test_name_lower = test_name.lower()

    explicit_patterns = service.get("testNamePatterns", [])

    if explicit_patterns:
        return any(pattern.lower() in test_name_lower for pattern in explicit_patterns)

    service_token = service["service"].split("-")[0].lower()

    return service_token in test_name_lower


def load_json(path: str, default):
    file_path = Path(path)

    if not file_path.exists():
        return default

    try:
        return json.loads(file_path.read_text(encoding="utf-8"))
    except json.JSONDecodeError:
        return default


def to_markdown(scorecards: list[dict]) -> str:
    lines = [
        "# Quality Scorecard",
        "",
        "| Service | Team | Score | Notes |",
        "|---|---|---:|---|",
    ]

    for scorecard in scorecards:
        lines.append(
            f"| `{scorecard['service']}` | {scorecard['team']} | "
            f"{scorecard['score']} | {', '.join(scorecard['reasons'])} |"
        )

    lines.append("")

    return "\n".join(lines)


if __name__ == "__main__":
    raise SystemExit(main())
