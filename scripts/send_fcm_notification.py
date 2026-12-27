#!/usr/bin/env python3
"""
Send native Android push notifications for English Yatra via Firebase Cloud Messaging (HTTP v1).

Security rules:
- Credentials are read strictly from the FIREBASE_SERVICE_ACCOUNT_JSON environment variable.
- No secrets, private keys, or access tokens are hardcoded or printed.
- Uses OAuth 2.0 bearer auth with the narrow firebase.messaging scope.
- Sends BOTH `notification` and `data` blocks so Android displays notifications automatically
  when backgrounded or terminated, while foreground delivery and tap routing stay consistent.
"""

from __future__ import annotations

import argparse
import json
import os
import pathlib
import sys
from typing import Any

FCM_SCOPE = "https://www.googleapis.com/auth/firebase.messaging"

CATEGORY_CONFIG = {
    "release": {
        "topic": "ey_all_releases",
        "channel_id": "english_yatra_releases",
        "default_target": "changelog",
        "priority": "HIGH",
    },
    "update": {
        "topic": "ey_all_releases",
        "channel_id": "english_yatra_releases",
        "default_target": "changelog",
        "priority": "HIGH",
    },
    "announcement": {
        "topic": "ey_announcements",
        "channel_id": "english_yatra_announcements",
        "default_target": "learn",
        "priority": "HIGH",
    },
    "feature": {
        "topic": "ey_new_features",
        "channel_id": "english_yatra_features",
        "default_target": "changelog",
        "priority": "NORMAL",
    },
}

ALLOWED_TARGETS = {
    "changelog", "settings", "home", "learn", "vocab", "tutor",
    "speaking", "stories", "clinic", "achievements", "leaderboard",
    "circles", "offline_packs", "shop", "assessments", "analytics",
    "roleplay", "photo_translator", "message_writer",
}


def parse_semver(version: str) -> tuple[int, ...]:
    cleaned = version.lstrip("vV").split("-")[0]
    parts: list[int] = []
    for seg in cleaned.split("."):
        digits = "".join(ch for ch in seg if ch.isdigit())
        parts.append(int(digits) if digits else 0)
    while len(parts) < 3:
        parts.append(0)
    return tuple(parts)


def load_latest_release(changelog_path: pathlib.Path) -> dict[str, Any]:
    data = json.loads(changelog_path.read_text(encoding="utf-8"))
    published = [
        r for r in data.get("releases", [])
        if r.get("published") and r.get("version")
    ]
    if not published:
        raise ValueError(f"No published releases found in {changelog_path}")
    published.sort(key=lambda r: parse_semver(str(r["version"])), reverse=True)
    return published[0]


def sanitize_target(target: str | None, default_target: str) -> str:
    if not target:
        return default_target
    candidate = target.strip().lower()
    if candidate in {"whats_new", "whatsnew", "release", "releases", "release_notes", "update", "updates"}:
        return "changelog"
    if candidate in {"announcement", "announcements"}:
        return "learn"
    return candidate if candidate in ALLOWED_TARGETS else default_target


def build_fcm_message(
    *,
    notif_type: str,
    title: str,
    body: str,
    topic: str | None = None,
    target: str | None = None,
    version: str | None = None,
    version_code: str | None = None,
    dedupe_id: str | None = None,
) -> dict[str, Any]:
    cfg = CATEGORY_CONFIG[notif_type]
    resolved_topic = (topic or cfg["topic"]).strip()
    resolved_target = sanitize_target(target, cfg["default_target"])
    clean_title = title.strip()[:120]
    clean_body = body.strip()[:600]
    clean_dedupe = (
        dedupe_id.strip()[:96]
        if dedupe_id and dedupe_id.strip()
        else (f"release_{version}_{version_code or '0'}" if version else f"{notif_type}_{abs(hash(clean_title + clean_body))}")
    )

    if not clean_title:
        raise ValueError("Notification title must not be empty.")
    if not clean_body:
        raise ValueError("Notification body must not be empty.")

    data_payload: dict[str, str] = {
        "type": notif_type,
        "target": resolved_target,
        "title": clean_title,
        "body": clean_body,
        "notificationId": clean_dedupe,
    }
    if version:
        data_payload["version"] = str(version).strip()[:32]
    if version_code:
        data_payload["versionCode"] = str(version_code).strip()[:16]

    return {
        "message": {
            "topic": resolved_topic,
            "notification": {
                "title": clean_title,
                "body": clean_body,
            },
            "data": data_payload,
            "android": {
                "priority": cfg["priority"],
                "ttl": "604800s",
                "collapse_key": clean_dedupe,
                "notification": {
                    "channel_id": cfg["channel_id"],
                    "icon": "ic_stat_yatra",
                    "color": "#1E3F35",
                    "tag": clean_dedupe,
                    "sound": "default",
                    "visibility": "PUBLIC",
                    "notification_priority": "PRIORITY_HIGH" if cfg["priority"] == "HIGH" else "PRIORITY_DEFAULT",
                },
            },
        }
    }


def send_message(payload: dict[str, Any], service_account_raw: str) -> dict[str, Any]:
    import requests
    from google.auth.transport.requests import Request
    from google.oauth2 import service_account

    info = json.loads(service_account_raw)
    project_id = info.get("project_id")
    if not project_id:
        raise ValueError("Service account JSON is missing project_id.")

    creds = service_account.Credentials.from_service_account_info(info, scopes=[FCM_SCOPE])
    creds.refresh(Request())
    if not creds.token:
        raise RuntimeError("Failed to obtain OAuth 2.0 access token for FCM.")

    url = f"https://fcm.googleapis.com/v1/projects/{project_id}/messages:send"
    response = requests.post(
        url,
        headers={
            "Authorization": f"Bearer {creds.token}",
            "Content-Type": "application/json; charset=UTF-8",
        },
        json=payload,
        timeout=20,
    )
    if response.status_code >= 400:
        raise RuntimeError(f"FCM HTTP v1 error {response.status_code}: {response.text[:400]}")
    return response.json()


def main() -> int:
    parser = argparse.ArgumentParser(description="Send English Yatra FCM push notifications.")
    parser.add_argument("--from-changelog", action="store_true", help="Build release alert from latest published entry in changelog.json")
    parser.add_argument("--changelog-path", default="app/src/main/assets/changelog.json")
    parser.add_argument("--type", choices=sorted(CATEGORY_CONFIG.keys()), default="release")
    parser.add_argument("--topic", default=None)
    parser.add_argument("--title", default=None)
    parser.add_argument("--body", default=None)
    parser.add_argument("--target", default=None)
    parser.add_argument("--version", default=None)
    parser.add_argument("--version-code", default=None)
    parser.add_argument("--dedupe-id", default=None)
    parser.add_argument("--dry-run", action="store_true", help="Validate and print payload without sending")
    args = parser.parse_args()

    notif_type = args.type
    title = args.title
    body = args.body
    version = args.version
    version_code = args.version_code
    dedupe_id = args.dedupe_id
    target = args.target

    if args.from_changelog:
        latest = load_latest_release(pathlib.Path(args.changelog_path))
        version = version or str(latest["version"])
        version_code = version_code or str(latest.get("versionCode", ""))
        release_title = str(latest.get("title", "New Update Available")).strip()
        summary = str(latest.get("summary", "")).strip()
        title = title or f"English Yatra v{version} is here"
        body = body or (summary if summary else f"{release_title}. Tap to see what's new.")
        target = target or "changelog"
        notif_type = "release"
        dedupe_id = dedupe_id or f"release_{version}"

    if not title or not body:
        print("Error: --title and --body are required unless --from-changelog is used.", file=sys.stderr)
        return 2

    payload = build_fcm_message(
        notif_type=notif_type,
        title=title,
        body=body,
        topic=args.topic,
        target=target,
        version=version,
        version_code=version_code,
        dedupe_id=dedupe_id,
    )

    if args.dry_run:
        print(json.dumps(payload, indent=2, ensure_ascii=False))
        return 0

    service_account_raw = os.environ.get("FIREBASE_SERVICE_ACCOUNT_JSON", "").strip()
    if not service_account_raw:
        print(
            "Error: FIREBASE_SERVICE_ACCOUNT_JSON environment variable is not set.",
            file=sys.stderr,
        )
        return 3

    result = send_message(payload, service_account_raw)
    msg_name = result.get("name", "<unknown>")
    print(f"FCM notification sent successfully (topic={payload['message']['topic']}, name={msg_name}).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
