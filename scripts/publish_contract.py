#!/usr/bin/env python3

import json
import os
import urllib.error
import urllib.request
from pathlib import Path


def main() -> int:
    registry_url = os.environ.get("CONTRACT_REGISTRY_URL")
    registry_token = os.environ.get("CONTRACT_REGISTRY_TOKEN")

    if not registry_url:
        print("CONTRACT_REGISTRY_URL is not set. Skipping contract publishing.")
        return 0

    contract_path = Path(os.environ.get(
        "OPENAPI_SPEC_PATH",
        "src/test/resources/openapi/restful-booker-openapi.yaml",
    ))

    if not contract_path.exists():
        print(f"Contract file does not exist: {contract_path}")
        return 1

    service_name = os.environ.get("CONTRACT_SERVICE_NAME", "restful-booker")
    version = os.environ.get("CONTRACT_VERSION", os.environ.get("GITHUB_SHA", "local"))
    repository = os.environ.get("GITHUB_REPOSITORY", "local")
    git_sha = os.environ.get("GITHUB_SHA", "local")

    metadata = {
        "serviceName": service_name,
        "version": version,
        "repository": repository,
        "gitSha": git_sha,
        "format": "openapi",
        "fileName": contract_path.name,
    }

    boundary = "----contract-boundary"

    body = build_multipart_body(
        boundary=boundary,
        metadata=metadata,
        file_path=contract_path,
    )

    headers = {
        "Content-Type": f"multipart/form-data; boundary={boundary}",
    }

    if registry_token:
        headers["Authorization"] = f"Bearer {registry_token}"

    request = urllib.request.Request(
        f"{registry_url.rstrip('/')}/contracts",
        data=body,
        headers=headers,
        method="POST",
    )

    try:
        with urllib.request.urlopen(request, timeout=60) as response:
            print("Contract publishing response:")
            print(response.read().decode("utf-8", errors="replace"))
    except urllib.error.HTTPError as error:
        print(f"Contract publishing failed with HTTP {error.code}.")
        print(error.read().decode("utf-8", errors="replace"))
        return 1
    except Exception as exception:
        print(f"Contract publishing failed: {exception}")
        return 1

    return 0


def build_multipart_body(boundary: str,
                         metadata: dict,
                         file_path: Path) -> bytes:
    lines = []

    lines.append(f"--{boundary}")
    lines.append('Content-Disposition: form-data; name="metadata"')
    lines.append("Content-Type: application/json")
    lines.append("")
    lines.append(json.dumps(metadata))

    lines.append(f"--{boundary}")
    lines.append(
        f'Content-Disposition: form-data; name="contract"; filename="{file_path.name}"'
    )
    lines.append("Content-Type: application/yaml")
    lines.append("")
    lines.append(file_path.read_text(encoding="utf-8"))

    lines.append(f"--{boundary}--")
    lines.append("")

    return "\r\n".join(lines).encode("utf-8")


if __name__ == "__main__":
    raise SystemExit(main())
