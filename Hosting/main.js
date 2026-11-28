
import { MantoAgent } from "./Agent.js";

const agent = new MantoAgent();
const form = document.querySelector("#chat-form");
const input = document.querySelector("#prompt");
const messages = document.querySelector("#messages");
const intro = document.querySelector("#intro");

function addMessage(role, text) {
  const bubble = document.createElement("article");
  bubble.className = `message ${role}`;

  const label = document.createElement("span");
  label.className = "label";
  label.textContent = role === "user" ? "YOU" : "MANTO";

  const body = document.createElement("div");
  body.textContent = text;

  bubble.append(label, body);
  messages.appendChild(bubble);
  messages.scrollTop = messages.scrollHeight;
}

function ask(text) {
  const clean = text.trim();

  if (!clean) return;

  intro.hidden = true;
  addMessage("user", clean);

  window.setTimeout(() => {
    addMessage("bot", agent.reply(clean));
  }, 160);
}

form.addEventListener("submit", event => {
  event.preventDefault();

  const value = input.value;

  if (!value.trim()) return;

  input.value = "";
  input.style.height = "auto";

  ask(value);
  input.focus();
});

input.addEventListener("input", () => {
  input.style.height = "auto";
  input.style.height = Math.min(input.scrollHeight, 130) + "px";
});

input.addEventListener("keydown", event => {
  if (event.key === "Enter" && !event.shiftKey) {
    event.preventDefault();
    form.requestSubmit();
  }
});

document.querySelectorAll(".suggestion").forEach(button => {
  button.addEventListener("click", () => {
    ask(button.dataset.prompt || button.textContent);
  });
});

addMessage(
  "bot",
  "Hey! I'm Manto. Ask me a question, give me a calculation, or choose one of the ideas above."
);
