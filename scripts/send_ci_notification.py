#!/usr/bin/env python3

import json
import os
import urllib.error
import urllib.request


def main() -> int:
    status = os.environ.get("JOB_STATUS", "unknown")
    repository = os.environ.get("GITHUB_REPOSITORY", "local")
    branch = os.environ.get("GITHUB_REF_NAME", "local")
    run_id = os.environ.get("GITHUB_RUN_ID", "local")
    server_url = os.environ.get("GITHUB_SERVER_URL", "https://github.com")
    suite_name = os.environ.get("SUITE_NAME", "unknown-suite")
    target_environment = os.environ.get("TARGET_ENVIRONMENT", "unknown-env")

    run_url = f"{server_url}/{repository}/actions/runs/{run_id}"

    message = (
        f"API tests finished with status: {status}\n"
        f"Repository: {repository}\n"
        f"Branch: {branch}\n"
        f"Suite: {suite_name}\n"
        f"Environment: {target_environment}\n"
        f"Run: {run_url}"
    )

    slack_webhook_url = os.environ.get("SLACK_WEBHOOK_URL")
    teams_webhook_url = os.environ.get("TEAMS_WEBHOOK_URL")

    sent_any = False

    if slack_webhook_url:
        post_json(
            slack_webhook_url,
            {
                "text": message,
            },
        )
        sent_any = True

    if teams_webhook_url:
        post_json(
            teams_webhook_url,
            build_teams_payload(message),
        )
        sent_any = True

    if not sent_any:
        print("No Slack or Teams webhook configured. Skipping notification.")

    return 0


def build_teams_payload(message: str) -> dict:
    return {
        "type": "message",
        "attachments": [
            {
                "contentType": "application/vnd.microsoft.card.adaptive",
                "content": {
                    "$schema": "http://adaptivecards.io/schemas/adaptive-card.json",
                    "type": "AdaptiveCard",
                    "version": "1.4",
                    "body": [
                        {
                            "type": "TextBlock",
                            "text": "API Test Result",
                            "weight": "Bolder",
                            "size": "Medium",
                        },
                        {
                            "type": "TextBlock",
                            "text": message,
                            "wrap": True,
                        },
                    ],
                },
            }
        ],
    }


def post_json(webhook_url: str, payload: dict) -> None:
    data = json.dumps(payload).encode("utf-8")

    request = urllib.request.Request(
        webhook_url,
        data=data,
        headers={
            "Content-Type": "application/json",
        },
        method="POST",
    )

    try:
        with urllib.request.urlopen(request, timeout=15) as response:
            print(f"Notification sent. HTTP status: {response.status}")
    except urllib.error.HTTPError as error:
        print(f"Notification failed with HTTP {error.code}.")
        print(error.read().decode("utf-8", errors="replace"))
    except Exception as exception:
        print(f"Notification failed: {exception}")


if __name__ == "__main__":
    raise SystemExit(main())
