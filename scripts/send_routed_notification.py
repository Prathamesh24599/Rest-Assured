#!/usr/bin/env python3

import json
import os
import urllib.error
import urllib.request
from pathlib import Path


def main() -> int:
    routing_file = Path("config/notification-routing.json")

    if not routing_file.exists():
        print("Routing config not found. Skipping routed notification.")
        return 0

    routing_config = json.loads(routing_file.read_text(encoding="utf-8"))

    context = {
        "workflow": os.environ.get("GITHUB_WORKFLOW", ""),
        "suite": os.environ.get("SUITE_NAME", ""),
        "environment": os.environ.get("TARGET_ENVIRONMENT", ""),
        "status": os.environ.get("JOB_STATUS", ""),
        "text": load_summary_text(),
    }

    route = find_route(routing_config, context)
    webhook_env_name = route.get("slackSecretName")
    webhook_url = os.environ.get(webhook_env_name, "") if webhook_env_name else ""

    if not webhook_url:
        print(f"No webhook value found for route env var: {webhook_env_name}")
        return 0

    message = build_message(context, route)

    post_json(webhook_url, {"text": message})

    print(f"Notification sent using route: {route.get('name', 'default')}")

    return 0


def load_summary_text() -> str:
    summary_file = Path("github-step-summary.md")

    if summary_file.exists():
        return summary_file.read_text(encoding="utf-8", errors="ignore")

    return ""


def find_route(routing_config: dict, context: dict) -> dict:
    for route in routing_config.get("routes", []):
        if route_matches(route.get("match", {}), context):
            return route

    default_route = dict(routing_config.get("default", {}))
    default_route["name"] = "default"

    return default_route


def route_matches(match: dict, context: dict) -> bool:
    workflow = match.get("workflow")
    suite = match.get("suite")
    environment = match.get("environment")
    statuses = match.get("statuses", [])
    text_contains = match.get("textContains", [])

    if workflow and workflow != context["workflow"]:
        return False

    if suite and suite != context["suite"]:
        return False

    if environment and environment != context["environment"]:
        return False

    if statuses and context["status"] not in statuses:
        return False

    if text_contains:
        text = context["text"].lower()
        return any(value.lower() in text for value in text_contains)

    return True


def build_message(context: dict, route: dict) -> str:
    repository = os.environ.get("GITHUB_REPOSITORY", "local")
    run_id = os.environ.get("GITHUB_RUN_ID", "local")
    server_url = os.environ.get("GITHUB_SERVER_URL", "https://github.com")
    run_url = f"{server_url}/{repository}/actions/runs/{run_id}"

    return (
        f"API automation notification\n"
        f"Route: {route.get('name', 'default')}\n"
        f"Status: {context['status']}\n"
        f"Workflow: {context['workflow']}\n"
        f"Suite: {context['suite']}\n"
        f"Environment: {context['environment']}\n"
        f"Run: {run_url}"
    )


def post_json(webhook_url: str, payload: dict) -> None:
    request = urllib.request.Request(
        webhook_url,
        data=json.dumps(payload).encode("utf-8"),
        headers={"Content-Type": "application/json"},
        method="POST",
    )

    try:
        with urllib.request.urlopen(request, timeout=15) as response:
            print(f"Notification response status: {response.status}")
    except urllib.error.HTTPError as error:
        print(f"Routed notification failed with HTTP {error.code}.")
        print(error.read().decode("utf-8", errors="replace"))
    except Exception as exception:
        print(f"Routed notification failed: {exception}")


if __name__ == "__main__":
    raise SystemExit(main())
