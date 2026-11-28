
from __future__ import annotations

import json
import re
import sys
import urllib.parse
import urllib.request
from pathlib import Path

OUT = Path(__file__).resolve().parent / "training_data"
API = "https://en.wikipedia.org/api/rest_v1/page/summary/"


def main() -> None:
    topic = " ".join(sys.argv[1:]).strip() or input("Wikipedia topic > ").strip()

    if not topic:
        raise SystemExit("Please enter a topic.")

    url = API + urllib.parse.quote(topic.replace(" ", "_"))
    request = urllib.request.Request(
        url,
        headers={"User-Agent": "MantoLearningBot/1.0 (educational project)"},
    )

    try:
        with urllib.request.urlopen(request, timeout=15) as response:
            data = json.load(response)
    except Exception as exc:
        raise SystemExit(f"Research failed: {exc}")

    summary = data.get("extract")
    if not summary:
        raise SystemExit("Wikipedia did not return a summary for that topic.")

    OUT.mkdir(parents=True, exist_ok=True)
    safe = re.sub(
        r"[^a-zA-Z0-9_-]+", "_", topic.lower()
    ).strip("_")[:60]

    target = OUT / f"{safe or 'topic'}.txt"
    title = data.get("title", topic)

    target.write_text(
        f"{title}\n\n{summary}\n",
        encoding="utf-8",
    )

    print(f"Saved: {target}")
    print("Review the information and source before relying on it.")
    print("Run TrainManto-overall.py to rebuild the local knowledge index.")


if __name__ == "__main__":
    main()
