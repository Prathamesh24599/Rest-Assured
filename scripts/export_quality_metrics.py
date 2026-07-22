#!/usr/bin/env python3

import json
import os
from datetime import datetime, timezone
from pathlib import Path


def main() -> int:
    scorecard_file = Path("target/quality-scorecard.json")
    output_file = Path("target/quality-metrics.json")

    if not scorecard_file.exists():
        print("No scorecard file found. Run generate_quality_scorecard.py first.")
        return 0

    scorecards = json.loads(scorecard_file.read_text(encoding="utf-8"))

    metrics = []

    for scorecard in scorecards:
        metrics.append(
            {
                "repository": os.environ.get("GITHUB_REPOSITORY", "local"),
                "service": scorecard["service"],
                "team": scorecard["team"],
                "timestamp": datetime.now(timezone.utc).isoformat(),
                "qualityScore": scorecard["score"],
                "notes": scorecard["reasons"],
                "branch": os.environ.get("GITHUB_REF_NAME", "local"),
                "runId": os.environ.get("GITHUB_RUN_ID", "local"),
            }
        )

    output_file.parent.mkdir(parents=True, exist_ok=True)
    output_file.write_text(json.dumps(metrics, indent=2), encoding="utf-8")

    print(json.dumps(metrics, indent=2))

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
