
const knowledge = {
  photosynthesis: "Photosynthesis is how plants make food. They use sunlight, water, and carbon dioxide to make sugar, and they release oxygen.",
  gravity: "Gravity is a force that attracts objects with mass. Earth's gravity keeps us on the ground and makes a dropped ball fall.",
  atom: "An atom is a tiny building block of matter. It has a centre called a nucleus, with electrons around it.",
  cell: "A cell is the smallest basic unit of life. Your body is made of trillions of cells, and different cells do different jobs.",
  "solar system": "Our solar system has the Sun at its centre, eight planets, dwarf planets, moons, asteroids, and comets.",
  "water cycle": "The water cycle moves water around Earth: evaporation, condensation into clouds, and precipitation such as rain or snow.",
  democracy: "Democracy is a way of governing where people have a say, often by voting for leaders or decisions.",
  energy: "Energy is the ability to make things happen or change. Light, heat, movement, and stored chemical energy are examples.",
  fraction: "A fraction shows part of a whole. In 3/4, the 3 is the numerator and the 4 is the denominator.",
  internet: "The internet is a worldwide network of connected devices that share information using agreed communication rules.",
  evaporation: "Evaporation happens when a liquid gains enough energy for some of its particles to become gas, like a puddle drying in sunlight.",
  "renewable energy": "Renewable energy comes from sources that naturally replenish, such as sunlight, wind, and flowing water."
};

function calculate(input) {
  const expression = input
    .replace(/^(what is|calculate|solve)\s+/i, "")
    .replace(/[?]/g, "")
    .trim();

  if (!/^[\d\s.+\-*/()%]+$/.test(expression)) return null;

  const tokens = expression.match(/\d+(?:\.\d+)?|[()+\-*/%]/g);

  if (!tokens || tokens.join("") !== expression.replace(/\s/g, "")) {
    return null;
  }

  let index = 0;

  function primary() {
    const token = tokens[index++];

    if (token === "(") {
      const value = sum();

      if (tokens[index++] !== ")") {
        throw Error("Missing bracket");
      }

      return value;
    }

    if (token === "+" || token === "-") {
      return (token === "-" ? -1 : 1) * primary();
    }

    if (!token || !/^\d+(?:\.\d+)?$/.test(token)) {
      throw Error("Expected number");
    }

    return Number(token);
  }

  function term() {
    let value = primary();

    while (["*", "/", "%"].includes(tokens[index])) {
      const op = tokens[index++];
      const right = primary();

      if ((op === "/" || op === "%") && right === 0) {
        throw Error("Cannot divide by zero");
      }

      value = op === "*" ? value * right
        : op === "/" ? value / right
        : value % right;
    }

    return value;
  }

  function sum() {
    let value = term();

    while (tokens[index] === "+" || tokens[index] === "-") {
      const op = tokens[index++];
      const right = term();

      value = op === "+" ? value + right : value - right;
    }

    return value;
  }

  try {
    const result = sum();

    return index === tokens.length &&
      Number.isFinite(result) &&
      Math.abs(result) < 1e15
      ? result
      : null;
  } catch {
    return null;
  }
}

export class MantoAgent {
  constructor() {
    this.notes = [];
  }

  reply(message) {
    const text = String(message || "").trim();
    const q = text.toLowerCase();

    if (!text) {
      return "I'm listening. What are you curious about?";
    }

    if (/^(hi|hello|hey|yo)[!. ]*$/.test(q)) {
      return "Hey! What are we learning today?";
    }

    if (q === "help" || q.includes("what can you do")) {
      return "I can explain school topics, solve basic maths, chat, and keep notes while this page is open. Try 'explain gravity' or '144 / 12'.";
    }

    if (/^(remember|save this|note that)\s+/.test(q)) {
      const note = text.replace(
        /^(remember|save this|note that)\s+/i,
        ""
      );

      this.notes.push(note);

      return "Got it — I'll keep that note while this page stays open: “" + note + "”";
    }

    if ([
      "what do you remember?",
      "show my notes",
      "list my notes"
    ].includes(q)) {
      return this.notes.length
        ? this.notes.map((n, i) => `${i + 1}. ${n}`).join("\n")
        : "I don't have any notes yet. Say “remember ...” to add one.";
    }

    if (q === "clear my notes" || q === "forget all notes") {
      this.notes = [];
      return "All session notes cleared.";
    }

    const math = calculate(text);

    if (math !== null) {
      return "The answer is " + Number(math.toFixed(8)) + ".";
    }

    if (q.includes("how are you")) {
      return "I'm doing well for a little collection of code. What can I help with?";
    }

    if (q.includes("your name") || q.includes("who are you")) {
      return "I'm Manto, a small assistant made to explain things simply and help you think.";
    }

    if (q.includes("thank")) {
      return "You're welcome! Keep asking questions.";
    }

    if (q.includes("joke")) {
      return "Why did the maths book look sad? It had too many problems.";
    }

    for (const [topic, answer] of Object.entries(knowledge)) {
      if (q.includes(topic)) {
        return answer;
      }
    }

    if (/^(what is|what are|explain|define)\s+/.test(q)) {
      const topic = text
        .replace(/^(what is|what are|explain|define)\s+/i, "")
        .replace(/[?.!]+$/, "");

      return `I don't know enough about “${topic}” yet. My starter knowledge is limited, and I'd rather say that than invent an answer.`;
    }

    if (q.endsWith("?")) {
      return "That's a good question. I'm not sure yet. Could you give me a little more detail?";
    }

    return "I might be missing what you mean. Try asking a clear question, asking me to explain a topic, or giving me a maths problem.";
  }
}
