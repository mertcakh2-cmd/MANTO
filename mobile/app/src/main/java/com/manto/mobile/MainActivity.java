package com.manto.mobile;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.content.SharedPreferences;

import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {

    private static final int BG = Color.rgb(16, 19, 28);
    private static final int PANEL = Color.rgb(24, 29, 42);
    private static final int USER_BUBBLE = Color.rgb(43, 52, 70);
    private static final int TEXT = Color.rgb(239, 243, 250);
    private static final int MUTED = Color.rgb(151, 164, 185);
    private static final int MINT = Color.rgb(166, 240, 208);
    private static final int PURPLE = Color.rgb(184, 185, 255);

    private LinearLayout conversation;
    private ScrollView scroll;
    private EditText input;
    private SharedPreferences memory;
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        memory = getSharedPreferences("manto_memory", MODE_PRIVATE);

        buildScreen();

        addMessage(false,
            "Hey! I'm Manto. I'm your little learning companion. Ask me about science, maths, history, or anything you're curious about."
        );
    }

    private void buildScreen() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(12), dp(18), dp(10));
        root.setBackgroundColor(BG);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, dp(8), 0, dp(14));

        TextView logo = new TextView(this);
        logo.setText("M");
        logo.setTextColor(BG);
        logo.setTextSize(22);
        logo.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(rounded(MINT, 14));

        header.addView(logo,
            new LinearLayout.LayoutParams(dp(42), dp(42)));

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        titleBox.setPadding(dp(11), 0, 0, 0);

        titleBox.addView(label("MANTO", 16, TEXT, true));
        titleBox.addView(label("YOUR LITTLE THINKING COMPANION", 9, MUTED, true));

        header.addView(titleBox,
            new LinearLayout.LayoutParams(0, -2, 1));

        header.addView(label("●  READY", 10, MINT, true));

        root.addView(header);

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(42, 49, 65));

        root.addView(divider,
            new LinearLayout.LayoutParams(-1, dp(1)));

        TextView heading = label(
            "Let's figure something out.",
            22,
            TEXT,
            true
        );

        heading.setPadding(0, dp(18), 0, dp(4));
        root.addView(heading);

        root.addView(label(
            "Ask a question. Explore an idea. Learn something new.",
            12,
            MUTED,
            false
        ));

        HorizontalScrollView chipsScroll = new HorizontalScrollView(this);
        chipsScroll.setHorizontalScrollBarEnabled(false);

        LinearLayout chips = new LinearLayout(this);
        chips.setPadding(0, dp(14), 0, dp(14));

        addChip(chips, "Explain gravity", "Explain gravity");
        addChip(chips, "Photosynthesis", "Explain photosynthesis");
        addChip(chips, "Quick maths", "What is 144 / 12?");

        chipsScroll.addView(chips);
        root.addView(chipsScroll);

        scroll = new ScrollView(this);
        scroll.setFillViewport(false);

        conversation = new LinearLayout(this);
        conversation.setOrientation(LinearLayout.VERTICAL);
        conversation.setPadding(0, dp(4), 0, dp(16));

        scroll.addView(conversation);

        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout composer = new LinearLayout(this);
        composer.setGravity(Gravity.CENTER_VERTICAL);
        composer.setPadding(dp(10), dp(6), dp(6), dp(6));
        composer.setBackground(rounded(PANEL, 18));

        input = new EditText(this);
        input.setSingleLine(false);
        input.setMaxLines(4);
        input.setTextSize(14);
        input.setTextColor(TEXT);
        input.setHintTextColor(MUTED);
        input.setHint("Message Manto...");
        input.setBackgroundColor(Color.TRANSPARENT);
        input.setPadding(dp(8), dp(8), dp(8), dp(8));
        input.setImeOptions(EditorInfo.IME_ACTION_SEND);

        composer.addView(input,
            new LinearLayout.LayoutParams(0, -2, 1));

        Button send = new Button(this);
        send.setText("↑");
        send.setTextSize(22);
        send.setTextColor(BG);
        send.setAllCaps(false);
        send.setPadding(0, 0, 0, dp(3));
        send.setBackground(rounded(MINT, 14));

        composer.addView(send,
            new LinearLayout.LayoutParams(dp(48), dp(46)));

        send.setOnClickListener(v -> sendMessage());

        input.setOnEditorActionListener((v, action, event) -> {
            if (action == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });

        LinearLayout.LayoutParams composerParams =
            new LinearLayout.LayoutParams(-1, -2);

        composerParams.topMargin = dp(10);
        root.addView(composer, composerParams);

        TextView disclaimer = label(
            "Manto can make mistakes. Check important information.",
            10,
            MUTED,
            false
        );

        disclaimer.setGravity(Gravity.CENTER);
        disclaimer.setPadding(0, dp(9), 0, 0);

        root.addView(disclaimer);

        setContentView(root);
    }

    private void addChip(LinearLayout row, String title, String prompt) {

        TextView chip = label(title + "  ↗", 11, TEXT, true);

        chip.setPadding(dp(13), dp(10), dp(13), dp(10));
        chip.setBackground(rounded(Color.rgb(35, 42, 58), 13));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-2, -2);

        p.rightMargin = dp(8);

        row.addView(chip, p);

        chip.setOnClickListener(v -> {
            input.setText(prompt);
            sendMessage();
        });
    }

    private void sendMessage() {

        String message = input.getText().toString().trim();

        if (message.isEmpty()) return;

        input.setText("");

        addMessage(true, message);
        addMessage(false, think(message));
    }

    private void addMessage(boolean fromUser, String message) {

        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setGravity(fromUser ? Gravity.END : Gravity.START);

        TextView who = label(
            fromUser ? "YOU" : "MANTO",
            9,
            fromUser ? PURPLE : MINT,
            true
        );

        who.setPadding(dp(5), dp(4), dp(5), dp(5));
        wrap.addView(who);

        TextView bubble = label(message, 14, TEXT, false);

        bubble.setPadding(dp(14), dp(12), dp(14), dp(12));
        bubble.setBackground(
            rounded(fromUser ? USER_BUBBLE : PANEL, 16)
        );

        bubble.setMaxWidth(
            getResources().getDisplayMetrics().widthPixels - dp(70)
        );

        wrap.addView(bubble);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);

        params.bottomMargin = dp(13);

        conversation.addView(wrap, params);

        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    private String think(String raw) {

        String q = raw.trim();
        String s = q.toLowerCase(Locale.ROOT);

        if (s.equals("help") || s.contains("what can you do")) {
            return "I can explain school topics, solve arithmetic, tell simple jokes, and remember notes on this device. Try “explain gravity”, “144 / 12”, or “remember my project is Manto”.";
        }

        if (s.matches("^(hi|hello|hey|yo)[!. ]*$")) {
            String[] replies = {
                "Hey! What's on your mind?",
                "Hello! Ready to learn something?",
                "Hey there. Ask me anything."
            };

            return replies[random.nextInt(replies.length)];
        }

        if (s.contains("how are you"))
            return "I'm ready to help. My brain is small, but curiosity is unlimited.";

        if (s.contains("your name") || s.contains("who are you"))
            return "I'm Manto, a small educational assistant. I aim to explain things clearly instead of pretending to know everything.";

        if (s.contains("thank"))
            return "You're welcome! Keep being curious.";

        if (s.contains("joke"))
            return "Why did the maths book look sad? It had too many problems.";

        if (s.startsWith("remember ") ||
            s.startsWith("note that ") ||
            s.startsWith("save this ")) {

            String note = q.replaceFirst(
                "(?i)^(remember|note that|save this)\\s+",
                ""
            ).trim();

            if (note.isEmpty())
                return "Tell me what you want me to remember.";

            String old = memory.getString("notes", "");

            String updated = old.isEmpty()
                ? note
                : old + "\n" + note;

            memory.edit().putString("notes", updated).apply();

            return "Saved on this device: “" + note + "”";
        }

        if (s.equals("show my notes") ||
            s.equals("what do you remember?") ||
            s.equals("list my notes")) {

            String notes = memory.getString("notes", "");

            return notes.isEmpty()
                ? "I don't have any saved notes yet. Say “remember ...” to add one."
                : "Your saved notes:\n" + notes;
        }

        if (s.equals("clear my notes") ||
            s.equals("forget all notes")) {

            memory.edit().remove("notes").apply();

            return "Your saved notes have been cleared.";
        }

        String math = q.replaceFirst(
            "(?i)^(what is|calculate|solve)\\s+",
            ""
        ).replace("?", "").trim();

        if (math.matches("[0-9\\s.+\\-*/()%]+")) {

            try {
                double result = new MathParser(math).parse();

                if (Double.isFinite(result) &&
                    Math.abs(result) < 1.0e15) {

                    String answer = result == Math.rint(result)
                        ? String.format(Locale.US, "%.0f", result)
                        : String.format(Locale.US, "%.6f", result)
                            .replaceAll("0+$", "")
                            .replaceAll("\\.$", "");

                    return "The answer is " + answer + ".";
                }

            } catch (RuntimeException ignored) {
                if (math.contains("/0"))
                    return "You can't divide by zero.";
            }
        }

        if (s.contains("photosynthesis"))
            return "Photosynthesis is how green plants make their own food. Their leaves capture light energy and use it to turn water and carbon dioxide into sugar. Oxygen is released as a by-product. Think of it as a tiny solar-powered kitchen inside a leaf.";

        if (s.contains("gravity"))
            return "Gravity is the attraction between things that have mass. Earth's gravity pulls objects toward its centre, which is why a dropped pencil falls. The Moon also stays near Earth because of gravity.";

        if (s.contains("atom"))
            return "An atom is a tiny building block of ordinary matter. It has a nucleus made of protons and neutrons, with electrons around it. Atoms join in different ways to make the materials around us.";

        if (s.contains("cell"))
            return "A cell is the smallest unit that can carry out the basic jobs of life. Cells take in materials, use energy, and make more cells. Your body has many kinds, such as muscle cells and nerve cells.";

        if (s.contains("solar system") || s.contains("planets"))
            return "Our solar system has the Sun at its centre and eight planets orbiting it: Mercury, Venus, Earth, Mars, Jupiter, Saturn, Uranus, and Neptune. It also contains moons, dwarf planets, asteroids, and comets.";

        if (s.contains("water cycle"))
            return "The water cycle is water moving around Earth. The Sun warms water and causes evaporation. Water vapour cools and condenses into clouds, then falls as rain or snow. The process repeats.";

        if (s.contains("democracy"))
            return "Democracy is a system of government in which people have a say in decisions. In a representative democracy, people vote for leaders to make decisions on their behalf.";

        if (s.contains("fraction"))
            return "A fraction represents part of a whole. In 3/4, the bottom number (4) tells how many equal parts make the whole, and the top number (3) tells how many parts we have.";

        if (s.contains("energy"))
            return "Energy is what makes change possible. It can be stored or transferred, and it appears in forms such as movement, heat, light, sound, and chemical energy.";

        if (s.contains("evaporation"))
            return "Evaporation happens when particles at the surface of a liquid gain enough energy to escape into the air as a gas. That is why a wet floor eventually dries.";

        if (s.contains("renewable"))
            return "Renewable energy comes from sources that are naturally replenished, such as sunlight, wind, and flowing water. These sources generally create less pollution during use than fossil fuels.";

        if (s.contains("internet"))
            return "The internet is a worldwide network of connected computer networks. It lets devices exchange information. The web is one service that runs on top of the internet.";

        if (s.startsWith("what is ") ||
            s.startsWith("what are ") ||
            s.startsWith("explain ") ||
            s.startsWith("define ")) {

            String topic = q.replaceFirst(
                "(?i)^(what is|what are|explain|define)\\s+",
                ""
            ).replaceAll("[?.!]+$", "");

            return "I don't have a reliable lesson about “" + topic + "” yet. I won't make up an answer. Try asking in a different way, or add this topic to Manto's knowledge base in a future version.";
        }

        if (s.endsWith("?"))
            return "Good question. I don't know that one confidently yet. Give me a little more context and I'll try to break it into smaller parts.";

        return "I may have misunderstood. Try asking a direct question, say “explain ...”, give me a calculation, or type “help” to see what I can do.";
    }

    private static class MathParser {

        private final String text;
        private int pos = 0;

        MathParser(String text) {
            this.text = text;
        }

        double parse() {

            double value = expression();

            skip();

            if (pos != text.length())
                throw new IllegalArgumentException("Unexpected input");

            return value;
        }

        double expression() {

            double value = term();

            while (true) {
                skip();

                if (take('+'))
                    value += term();
                else if (take('-'))
                    value -= term();
                else
                    return value;
            }
        }

        double term() {

            double value = factor();

            while (true) {

                skip();

                if (take('*')) {
                    value *= factor();
                } else if (take('/')) {

                    double divisor = factor();

                    if (divisor == 0)
                        throw new ArithmeticException("division by zero");

                    value /= divisor;

                } else if (take('%')) {

                    double divisor = factor();

                    if (divisor == 0)
                        throw new ArithmeticException("division by zero");

                    value %= divisor;

                } else {
                    return value;
                }
            }
        }

        double factor() {

            skip();

            if (take('+'))
                return factor();

            if (take('-'))
                return -factor();

            if (take('(')) {

                double value = expression();

                skip();

                if (!take(')'))
                    throw new IllegalArgumentException("Missing )");

                return value;
            }

            int start = pos;

            while (pos < text.length() &&
                (Character.isDigit(text.charAt(pos)) ||
                 text.charAt(pos) == '.')) {

                pos++;
            }

            if (start == pos)
                throw new IllegalArgumentException("Number expected");

            return Double.parseDouble(text.substring(start, pos));
        }

        void skip() {
            while (pos < text.length() &&
                Character.isWhitespace(text.charAt(pos))) {
                pos++;
            }
        }

        boolean take(char c) {

            if (pos < text.length() && text.charAt(pos) == c) {
                pos++;
                return true;
            }

            return false;
        }
    }

    private TextView label(
        String text,
        int size,
        int color,
        boolean bold
    ) {

        TextView view = new TextView(this);

        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);

        if (bold)
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        return view;
    }

    private GradientDrawable rounded(int color, int radius) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private int dp(float value) {

        return (int) (
            value * getResources().getDisplayMetrics().density + 0.5f
        );
    }
}
