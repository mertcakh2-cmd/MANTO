from __future__ import annotations

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
if str(HERE) not in sys.path:
    sys.path.insert(0, str(HERE))

from brain import MantoBrain


def main() -> None:
    brain = MantoBrain()
    print("\n M A N T O")
    print("A curious little assistant")
    print("Type 'help' for examples. Type 'exit' to leave.\n")

    while True:
        try:
            prompt = input("You  > ").strip()
        except (EOFError, KeyboardInterrupt):
            print("\nManto > See you next time!")
            break

        if not prompt:
            continue
        if prompt.lower() in {"exit", "quit", "bye"}:
            print("Manto > See you next time. Stay curious!")
            break

        print(f"Manto > {brain.reply(prompt)}\n")


if __name__ == "__main__":
    main()
