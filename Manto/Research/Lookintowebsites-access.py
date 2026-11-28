
from __future__ import annotations

import html
import ipaddress
import re
import socket
import urllib.parse
import urllib.request


def _validate_public_https(url: str) -> str:
    parsed = urllib.parse.urlparse(url)

    if parsed.scheme != "https" or not parsed.hostname:
        raise ValueError("Only complete HTTPS URLs are accepted.")

    host = parsed.hostname.lower()

    if host in {"localhost", "localhost.localdomain"}:
        raise ValueError("Local addresses are not allowed.")

    try:
        addresses = socket.getaddrinfo(
            host, 443, type=socket.SOCK_STREAM
        )
    except socket.gaierror as exc:
        raise ValueError("Could not resolve that website.") from exc

    for item in addresses:
        address = ipaddress.ip_address(item[4][0])

        if not address.is_global:
            raise ValueError("Private or local network addresses are not allowed.")

    return url


def extract_text(page: str) -> str:
    page = re.sub(
        r"(?is)<(script|style|noscript).*?>.*?</\1>",
        " ",
        page
    )

    page = re.sub(r"(?s)<[^>]+>", " ", page)

    return re.sub(
        r"\s+",
        " ",
        html.unescape(page)
    ).strip()


def read_website(url: str, max_chars: int = 5000) -> str:
    safe_url = _validate_public_https(url)

    request = urllib.request.Request(
        safe_url,
        headers={"User-Agent": "MantoResearch/1.0"}
    )

    with urllib.request.urlopen(request, timeout=12) as response:
        if response.status != 200:
            raise RuntimeError(f"Website returned HTTP {response.status}")

        content_type = response.headers.get("Content-Type", "")

        if "text/html" not in content_type.lower():
            raise ValueError("That address did not return an HTML page.")

        body = response.read(1_000_000).decode(
            "utf-8",
            errors="replace"
        )

    return extract_text(body)[:max(100, min(max_chars, 10000))]


if __name__ == "__main__":
    import sys

    if len(sys.argv) != 2:
        raise SystemExit(
            "Usage: python Lookintowebsites-access.py https://example.com"
        )

    try:
        print(read_website(sys.argv[1]))
    except Exception as exc:
        raise SystemExit(f"Could not read page: {exc}")
