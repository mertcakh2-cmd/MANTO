
from __future__ import annotations

import re
import sys

TOKEN_PATTERN = re.compile(
    r"\d+(?:\.\d+)?|[A-Za-z]+(?:['’][A-Za-z]+)?|[^\w\s]",
    re.UNICODE,
)


def tokenize(text: str) -> list[str]:
    """Split a sentence into words, numbers, and punctuation tokens."""
    return TOKEN_PATTERN.findall(text)


if __name__ == "__main__":
    sample = " ".join(sys.argv[1:]) or input("Text > ")
    print(tokenize(sample))
