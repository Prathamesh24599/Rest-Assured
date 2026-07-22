#!/usr/bin/env python3

import json
import os
import urllib.error
import urllib.request


def main() -> int:
    environment_name = os.environ.get("TARGET_ENVIRONMENT", "local")
    provisioner_url = os.environ.get("ENV_PROVISIONER_URL")
    provisioner_token = os.environ.get("ENV_PROVISIONER_TOKEN")

    if not provisioner_url:
        print("ENV_PROVISIONER_URL is not set. Skipping environment deprovisioning.")
        return 0

    payload = {
        "environment": environment_name,
        "repository": os.environ.get("GITHUB_REPOSITORY", "local"),
        "runId": os.environ.get("GITHUB_RUN_ID", "local"),
        "requestedBy": os.environ.get("GITHUB_ACTOR", "local-user"),
        "workflow": os.environ.get("GITHUB_WORKFLOW", "local-workflow"),
        "ref": os.environ.get("GITHUB_REF_NAME", "local"),
    }

    try:
        response = post_json(
            url=f"{provisioner_url.rstrip('/')}/deprovision",
            token=provisioner_token,
            payload=payload,
        )

        print("Deprovisioning response:")
        print(response)

    except urllib.error.HTTPError as error:
        print(f"Environment deprovisioning failed with HTTP {error.code}.")
        print(error.read().decode("utf-8", errors="replace"))
        print("Deprovisioning failure will not fail the workflow.")
    except Exception as exception:
        print(f"Environment deprovisioning failed but will not fail workflow: {exception}")

    return 0


def post_json(url: str, token: str | None, payload: dict) -> str:
    headers = {
        "Content-Type": "application/json",
    }

    if token:
        headers["Authorization"] = f"Bearer {token}"

    request = urllib.request.Request(
        url,
        data=json.dumps(payload).encode("utf-8"),
        headers=headers,
        method="POST",
    )

    with urllib.request.urlopen(request, timeout=60) as response:
        return response.read().decode("utf-8", errors="replace")


if __name__ == "__main__":
    raise SystemExit(main())
