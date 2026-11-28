from __future__ import annotations

import json
import urllib.parse
import urllib.request


def search_wikipedia(query: str, limit: int = 5) -> list[dict[str, str]]:
    """Search Wikipedia's public OpenSearch endpoint."""
    query = query.strip()

    if not query:
        return []

    limit = max(1, min(int(limit), 10))

    params = urllib.parse.urlencode({
        "action": "opensearch",
        "search": query,
        "limit": limit,
        "namespace": 0,
        "format": "json",
    })

    url = "https://en.wikipedia.org/w/api.php?" + params

    request = urllib.request.Request(
        url,
        headers={"User-Agent": "MantoLearningBot/1.0"}
    )

    with urllib.request.urlopen(request, timeout=12) as response:
        data = json.load(response)

    return [
        {"title": title, "summary": summary, "url": link}
        for title, summary, link in zip(data[1], data[2], data[3])
    ]


if __name__ == "__main__":
    import sys

    query = " ".join(sys.argv[1:]) or input("Search Wikipedia > ")

    try:
        results = search_wikipedia(query)

        if not results:
            print("No results found.")

        for item in results:
            print(f"\n{item['title']}\n{item['summary']}\n{item['url']}")

    except Exception as exc:
        raise SystemExit(f"Search failed: {exc}")
