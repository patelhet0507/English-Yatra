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
GEMINI_RELEASE_MODEL = "gemini-3.5-flash-lite"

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
    "changelog", "settings", "notification_history", "home", "learn", "vocab", "tutor",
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


def generate_ai_release_copy(release: dict[str, Any], api_key: str) -> tuple[str, str] | None:
    """
    Generate crisp, accurate release push copy strictly from verified changelog.json fields.
    Returns (title, body) or None on error so caller falls back cleanly to verified changelog text.
    """
    import urllib.error
    import urllib.request

    version = str(release.get("version", "")).strip()
    release_title = str(release.get("title", "")).strip()
    summary = str(release.get("summary", "")).strip()
    items = [
        f"- {str(it.get('type', 'update')).strip()}: {str(it.get('text', '')).strip()}"
        for it in release.get("items", [])[:8]
        if str(it.get("text", "")).strip()
    ]
    if not items and not summary:
        return None

    prompt = (
        "Write one short, warm, human Android release notification for the English Yatra app "
        "using ONLY the verified release facts below. Do NOT invent features, metrics, or claims. "
        "Return strict JSON with keys 'title' (max 52 chars) and 'body' (max 150 chars).\n\n"
        f"Version: {version}\n"
        f"Title: {release_title}\n"
        f"Summary: {summary}\n"
        "Changes:\n" + "\n".join(items)
    )
    url = f"https://generativelanguage.googleapis.com/v1beta/models/{GEMINI_RELEASE_MODEL}:generateContent?key={api_key}"
    body_bytes = json.dumps({
        "contents": [{"parts": [{"text": prompt}]}],
        "generationConfig": {
            "responseMimeType": "application/json",
            "temperature": 0.4,
            "maxOutputTokens": 256,
        },
    }).encode("utf-8")
    req = urllib.request.Request(
        url,
        data=body_bytes,
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    try:
        with urllib.request.urlopen(req, timeout=15) as resp:
            parsed = json.loads(resp.read().decode("utf-8"))
        text = parsed["candidates"][0]["content"]["parts"][0]["text"]
        out = json.loads(text)
        ai_title = str(out.get("title", "")).strip().replace("\n", " ")[:52]
        ai_body = str(out.get("body", "")).strip().replace("\n", " ")[:150]
        if ai_title and ai_body:
            return ai_title, ai_body
    except (urllib.error.URLError, KeyError, IndexError, ValueError, TimeoutError) as exc:
        print(f"Note: AI release note generation fell back to changelog summary ({exc}).", file=sys.stderr)
    return None


def build_fcm_message(
    *,
    notif_type: str,
    title: str,
    body: str,
    topic: str | None = None,
    device_token: str | None = None,
    target: str | None = None,
    version: str | None = None,
    version_code: str | None = None,
    dedupe_id: str | None = None,
    ai_source: str | None = None,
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
    if ai_source:
        data_payload["source"] = ai_source

    message: dict[str, Any] = {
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
    if device_token and device_token.strip():
        message["token"] = device_token.strip()
    else:
        message["topic"] = resolved_topic

    return {"message": message}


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
        err_text = response.text[:400]
        if "UNREGISTERED" in err_text or "INVALID_ARGUMENT" in err_text:
            raise RuntimeError(f"FCM token invalid or expired ({response.status_code}): {err_text}")
        raise RuntimeError(f"FCM HTTP v1 error {response.status_code}: {err_text}")
    return response.json()


def main() -> int:
    parser = argparse.ArgumentParser(description="Send English Yatra FCM push notifications.")
    parser.add_argument("--from-changelog", action="store_true", help="Build release alert from latest published entry in changelog.json")
    parser.add_argument("--ai-release-notes", action="store_true", help="Use GEMINI_API_KEY (if set) to write a natural release alert grounded strictly in changelog.json")
    parser.add_argument("--changelog-path", default="app/src/main/assets/changelog.json")
    parser.add_argument("--type", choices=sorted(CATEGORY_CONFIG.keys()), default="release")
    parser.add_argument("--topic", default=None)
    parser.add_argument("--token", default=None, help="Optional single FCM device token instead of topic")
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
    ai_source: str | None = None

    if args.from_changelog:
        latest = load_latest_release(pathlib.Path(args.changelog_path))
        version = version or str(latest["version"])
        version_code = version_code or str(latest.get("versionCode", ""))
        release_title = str(latest.get("title", "New Update Available")).strip()
        summary = str(latest.get("summary", "")).strip()
        if args.ai_release_notes and (not title or not body):
            gemini_key = os.environ.get("GEMINI_API_KEY", "").strip()
            if gemini_key:
                generated = generate_ai_release_copy(latest, gemini_key)
                if generated:
                    title = title or generated[0]
                    body = body or generated[1]
                    ai_source = "ai_coach"
            else:
                print("Note: GEMINI_API_KEY not set; using verified changelog summary.", file=sys.stderr)
        title = title or f"English Yatra v{version} is here"
        body = body or (summary if summary else f"{release_title}. Tap to see what's new.")
        ai_source = ai_source or "fallback"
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
        device_token=args.token,
        target=target,
        version=version,
        version_code=version_code,
        dedupe_id=dedupe_id,
        ai_source=ai_source,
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
    dest = "token" if "token" in payload["message"] else f"topic={payload['message']['topic']}"
    print(f"FCM notification sent successfully ({dest}, name={msg_name}).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
