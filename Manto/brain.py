from __future__ import annotations

import ast
import json
import operator
import random
import re
from datetime import datetime
from pathlib import Path
from typing import Any

BASE = Path(__file__).resolve().parent
DATA_DIR = BASE / "V1"
MEMORY_FILE = DATA_DIR / "storage.json"
SETTINGS_FILE = DATA_DIR / "Ram.json"
KNOWLEDGE_FILE = DATA_DIR / "knowledge.json"

_BINARY = {
    ast.Add: operator.add,
    ast.Sub: operator.sub,
    ast.Mult: operator.mul,
    ast.Div: operator.truediv,
    ast.FloorDiv: operator.floordiv,
    ast.Mod: operator.mod,
}
_UNARY = {ast.UAdd: operator.pos, ast.USub: operator.neg}


def safe_math(expression: str) -> int | float:
    """Evaluate a small arithmetic language without eval()."""
    tree = ast.parse(expression, mode="eval")

    def visit(node: ast.AST) -> int | float:
        if isinstance(node, ast.Expression):
            return visit(node.body)
        if isinstance(node, ast.Constant) and type(node.value) in (int, float):
            return node.value
        if isinstance(node, ast.BinOp):
            left, right = visit(node.left), visit(node.right)
            if isinstance(node.op, ast.Pow):
                if abs(right) > 8:
                    raise ValueError("Exponent is too large.")
                result = left ** right
            elif type(node.op) in _BINARY:
                if isinstance(node.op, (ast.Div, ast.FloorDiv, ast.Mod)) and right == 0:
                    raise ZeroDivisionError
                result = _BINARY[type(node.op)](left, right)
            else:
                raise ValueError("Unsupported operator.")
            if not isinstance(result, (int, float)) or abs(result) > 10**15:
                raise ValueError("Result is outside the calculator limit.")
            return result
        if isinstance(node, ast.UnaryOp) and type(node.op) in _UNARY:
            return _UNARY[type(node.op)](visit(node.operand))
        raise ValueError("Use numbers, brackets, and + - * / // % ** only.")

    return visit(tree)


class MantoBrain:
    def __init__(self) -> None:
        DATA_DIR.mkdir(parents=True, exist_ok=True)
        self.memory: dict[str, Any] = self._load(
            MEMORY_FILE, {"notes": [], "facts": {}}
        )
        self.settings = self._load(
            SETTINGS_FILE,
            {"name": "Manto", "level": "middle-school", "max_notes": 100},
        )
        self.knowledge: dict[str, str] = {
            "photosynthesis": (
                "Photosynthesis is how plants make food. They use sunlight, "
                "water, and carbon dioxide to make sugar, and release oxygen."
            ),
            "gravity": (
                "Gravity is a force that attracts objects with mass. Earth's "
                "gravity keeps us on the ground and makes dropped objects fall."
            ),
            "atom": (
                "An atom is a tiny building block of matter. It has a nucleus "
                "containing protons and usually neutrons, with electrons around it."
            ),
            "cell": (
                "A cell is the smallest basic unit of life. Your body contains "
                "trillions of cells, and different cells do different jobs."
            ),
            "solar system": (
                "Our solar system has the Sun at its centre, eight planets, "
                "dwarf planets, moons, asteroids, and comets."
            ),
            "water cycle": (
                "The water cycle moves water around Earth: water evaporates, "
                "cools and condenses into clouds, then falls as precipitation."
            ),
            "democracy": (
                "Democracy is a way of governing where people have a say, "
                "often by voting for leaders or decisions."
            ),
            "fraction": (
                "A fraction shows part of a whole. In 3/4, 3 is the numerator "
                "and 4 is the denominator."
            ),
            "energy": (
                "Energy is the ability to cause change or do work. Light, heat, "
                "movement, and stored chemical energy are examples."
            ),
            "internet": (
                "The internet is a worldwide network of connected devices that "
                "share information using agreed communication rules."
            ),
            "evaporation": (
                "Evaporation happens when a liquid gains enough energy for some "
                "of its particles to become gas, like a puddle drying in sunlight."
            ),
            "renewable energy": (
                "Renewable energy comes from sources that naturally replenish, "
                "such as sunlight, wind, and flowing water."
            ),
        }
        self._load_extra_knowledge()

    @staticmethod
    def _load(path: Path, default: dict) -> dict:
        try:
            value = json.loads(path.read_text(encoding="utf-8"))
            return value if isinstance(value, dict) else default.copy()
        except (OSError, json.JSONDecodeError):
            return default.copy()

    @staticmethod
    def _save(path: Path, data: dict) -> None:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(
            json.dumps(data, indent=2, ensure_ascii=False) + "\n",
            encoding="utf-8",
        )

    def _load_extra_knowledge(self) -> None:
        try:
            entries = json.loads(KNOWLEDGE_FILE.read_text(encoding="utf-8"))
        except (OSError, json.JSONDecodeError):
            return

        if isinstance(entries, dict):
            for key, value in entries.items():
                if isinstance(key, str) and isinstance(value, str):
                    self.knowledge[key.lower()] = value

        elif isinstance(entries, list):
            for entry in entries:
                if isinstance(entry, dict):
                    title = entry.get("title")
                    text = entry.get("text")
                    if isinstance(title, str) and isinstance(text, str):
                        self.knowledge[title.lower()] = text

    def remember(self, note: str) -> str:
        note = note.strip()
        if not note:
            return "Tell me what you want me to remember."

        notes = self.memory.setdefault("notes", [])
        notes.append({
            "text": note[:500],
            "created": datetime.now().isoformat(timespec="seconds"),
        })

        limit = int(self.settings.get("max_notes", 100))
        self.memory["notes"] = notes[-max(1, limit):]
        self._save(MEMORY_FILE, self.memory)

        return f"I saved that note: “{note[:160]}”"

    def _notes_reply(self) -> str:
        notes = self.memory.get("notes", [])
        if not notes:
            return "I don't have any saved notes yet. Say 'remember ...' to add one."

        return "Here are your latest notes:\n" + "\n".join(
            f"{i}. {item.get('text', '')}"
            for i, item in enumerate(notes[-10:], 1)
        )

    def reply(self, prompt: str) -> str:
        text = prompt.strip()
        low = text.lower()

        if not text:
            return "I'm listening. What are you curious about?"

        if low in {"help", "commands"} or "what can you do" in low:
            return (
                "I can chat, explain topics, solve basic maths, and save notes.\n"
                "Try: 'explain gravity', '144 / 12', 'remember ...', "
                "'show my notes', or 'clear my notes'."
            )

        if re.match(r"^(remember|save this|note that)\s+", low):
            note = re.sub(
                r"^(remember|save this|note that)\s+", "", text, flags=re.I
            )
            return self.remember(note)

        if low in {"show my notes", "list my notes", "what do you remember?"}:
            return self._notes_reply()

        if low in {"clear my notes", "forget all notes"}:
            self.memory["notes"] = []
            self._save(MEMORY_FILE, self.memory)
            return "Done. I cleared your saved notes."

        math_text = re.sub(
            r"^(what is|calculate|solve)\s+", "", text, flags=re.I
        )
        math_text = math_text.rstrip(" ?")

        if re.fullmatch(r"[\d\s.+\-*/()%]+", math_text):
            try:
                answer = safe_math(math_text)
                return f"The answer is {answer:g}." if isinstance(answer, float) else f"The answer is {answer}."
            except ZeroDivisionError:
                return "You can't divide by zero."
            except (ValueError, SyntaxError, OverflowError):
                pass

        if re.fullmatch(r"(hi|hello|hey|yo)[!. ]*", low):
            return random.choice([
                "Hey! What are we learning today?",
                "Hello! Ask me something interesting.",
                "Hi there. I'm ready when you are.",
            ])

        if "how are you" in low:
            return "I'm doing well for a little collection of code. How can I help?"

        if "your name" in low or "who are you" in low:
            return "I'm Manto, a small assistant that tries to explain things clearly."

        if "thank" in low:
            return "You're welcome! Keep asking questions."

        if "joke" in low:
            return random.choice([
                "Why did the maths book look sad? It had too many problems.",
                "Why was the computer cold? It left its Windows open.",
                "What do you call a bear with no teeth? A gummy bear.",
            ])

        for topic in sorted(self.knowledge, key=len, reverse=True):
            if topic in low:
                return self.knowledge[topic]

        if low.startswith(("what is ", "what are ", "explain ", "define ")):
            topic = re.sub(
                r"^(what is|what are|explain|define)\s+", "", text, flags=re.I
            ).rstrip("?. ")
            return (
                f"I don't have a reliable explanation for '{topic}' in my "
                "starter knowledge yet. You can add a lesson in "
                "Manto/training_data and rebuild the knowledge index."
            )

        if low.endswith("?"):
            return (
                "That's a good question. I don't know the answer confidently "
                "yet, and I don't want to make something up. Try adding a "
                "lesson about that topic to my knowledge files."
            )

        return (
            "I might be missing what you mean. Try asking a clear question, "
            "asking me to explain a topic, or giving me a maths problem."
        )
