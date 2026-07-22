#!/usr/bin/env python3

import json
import os
from pathlib import Path

import psycopg


CREATE_TABLE_SQL = """
CREATE TABLE IF NOT EXISTS api_endpoint_timing (
    id BIGSERIAL PRIMARY KEY,
    repository TEXT NOT NULL,
    branch TEXT NOT NULL,
    workflow_run_id TEXT NOT NULL,
    suite_name TEXT NOT NULL,
    environment_name TEXT NOT NULL,
    endpoint TEXT NOT NULL,
    request_count INTEGER NOT NULL,
    average_duration_ms INTEGER NOT NULL,
    p50_duration_ms INTEGER NOT NULL,
    p90_duration_ms INTEGER NOT NULL,
    p95_duration_ms INTEGER NOT NULL,
    min_duration_ms INTEGER NOT NULL,
    max_duration_ms INTEGER NOT NULL,
    slow_count INTEGER NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
)
"""

INSERT_SQL = """
INSERT INTO api_endpoint_timing (
    repository,
    branch,
    workflow_run_id,
    suite_name,
    environment_name,
    endpoint,
    request_count,
    average_duration_ms,
    p50_duration_ms,
    p90_duration_ms,
    p95_duration_ms,
    min_duration_ms,
    max_duration_ms,
    slow_count
) VALUES (
    %(repository)s,
    %(branch)s,
    %(workflow_run_id)s,
    %(suite_name)s,
    %(environment_name)s,
    %(endpoint)s,
    %(request_count)s,
    %(average_duration_ms)s,
    %(p50_duration_ms)s,
    %(p90_duration_ms)s,
    %(p95_duration_ms)s,
    %(min_duration_ms)s,
    %(max_duration_ms)s,
    %(slow_count)s
)
"""


def main() -> int:
    database_url = os.environ.get("PERFORMANCE_DB_URL")

    if not database_url:
        print("PERFORMANCE_DB_URL is not set. Skipping external performance baseline storage.")
        return 0

    endpoint_timing_file = Path(os.environ.get(
        "ENDPOINT_TIMING_CURRENT_FILE",
        ".ci-history/endpoint-timing-current.json",
    ))

    if not endpoint_timing_file.exists():
        print(f"Endpoint timing file not found: {endpoint_timing_file}")
        return 0

    suite_name = os.environ.get("SUITE_NAME", "unknown-suite")
    environment_name = os.environ.get("TARGET_ENVIRONMENT", "unknown-env")
    repository = os.environ.get("GITHUB_REPOSITORY", "local")
    branch = os.environ.get("GITHUB_REF_NAME", "local")
    workflow_run_id = os.environ.get("GITHUB_RUN_ID", "local")

    endpoint_stats = json.loads(endpoint_timing_file.read_text(encoding="utf-8"))

    if not isinstance(endpoint_stats, list):
        print("Endpoint timing file did not contain a list. Skipping DB insert.")
        return 0

    with psycopg.connect(database_url) as connection:
        with connection.cursor() as cursor:
            cursor.execute(CREATE_TABLE_SQL)

            for stat in endpoint_stats:
                cursor.execute(
                    INSERT_SQL,
                    {
                        "repository": repository,
                        "branch": branch,
                        "workflow_run_id": workflow_run_id,
                        "suite_name": suite_name,
                        "environment_name": environment_name,
                        "endpoint": stat.get("endpoint", "unknown"),
                        "request_count": int(stat.get("count", 0)),
                        "average_duration_ms": int(stat.get("averageDurationMs", 0)),
                        "p50_duration_ms": int(stat.get("p50DurationMs", 0)),
                        "p90_duration_ms": int(stat.get("p90DurationMs", 0)),
                        "p95_duration_ms": int(stat.get("p95DurationMs", 0)),
                        "min_duration_ms": int(stat.get("minDurationMs", 0)),
                        "max_duration_ms": int(stat.get("maxDurationMs", 0)),
                        "slow_count": int(stat.get("slowCount", 0)),
                    },
                )

        connection.commit()

    print(f"Stored {len(endpoint_stats)} endpoint timing row(s).")

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
