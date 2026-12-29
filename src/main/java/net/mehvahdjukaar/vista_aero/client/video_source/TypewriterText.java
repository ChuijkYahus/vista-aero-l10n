package net.mehvahdjukaar.vista_aero.client.video_source;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;


public class TypewriterText {
    private static final int CHANGED_COLOR = 0xffffff;
    private static final int CHANGED_TICKS = 5;
    private static final int CURSOR_BLINK_PERIOD_TICKS = 6;

    private final int textColor;
    private final int maxTypingTicks;
    private final int cursorLingerTicks;
    private final List<Row> rows = new ArrayList<>();

    private List<Component> text = List.of();
    private int keysPerTick = 1;
    private int cursorRow = 0;
    private int idleTicks = 0;

    public TypewriterText(int textColor, int maxTypingTicks, int cursorLingerTicks) {
        this.textColor = textColor;
        this.maxTypingTicks = maxTypingTicks;
        this.cursorLingerTicks = cursorLingerTicks;
    }

    public void setText(List<Component> newText) {
        if (!newText.equals(text)) {
            this.text = newText;
            while (rows.size() < newText.size()) {
                rows.add(new Row());
            }

            int keys = 0;
            for (int r = 0; r < rows.size(); r++) {
                Row row = rows.get(r);
                row.setTarget(r < newText.size() ? newText.get(r) : Component.empty());
                keys += row.countKeysLeft();
            }
            this.keysPerTick = Math.max(1, Mth.positiveCeilDiv(keys, maxTypingTicks));
        }
    }

    public void tick() {
        idleTicks++;
        for (Row row : rows) {
            row.shown.forEach(l -> l.whiteTicks--);
        }
        for (int i = 0; i < keysPerTick; i++) {
            this.pressKey();
        }
        if (!isTyping() && rows.size() > text.size()) {
            rows.subList(text.size(), rows.size()).clear();
        }
    }

    private void pressKey() {
        for (int r = 0; r < rows.size(); r++) {
            if (rows.get(r).pressKey()) {
                this.cursorRow = r;
                this.idleTicks = 0;
                return;
            }
        }
    }

    public boolean isTyping() {
        return idleTicks == 0;
    }

    // includes rows that are still being deleted
    public int getRowCount() {
        return rows.size();
    }

    public void draw(GuiGraphics graphics, Font font, int startY) {
        int lineHeight = font.lineHeight + 1;
        boolean cursorOn = idleTicks <= cursorLingerTicks && idleTicks / CURSOR_BLINK_PERIOD_TICKS % 2 == 0;

        for (int r = 0; r < rows.size(); r++) {
            FormattedCharSequence line = rows.get(r).getVisibleText();
            int w = font.width(line);
            int x = -w / 2;
            int y = startY + r * lineHeight;
            graphics.drawString(font, line, x, y, textColor, true);

            if (cursorOn && r == cursorRow) {
                graphics.fill(x + w + 1, y, x + w + font.width("_"), y + font.lineHeight - 1, textColor);
            }
        }
    }

    private static class Row {
        private final List<Letter> shown = new ArrayList<>();
        private final List<Letter> target = new ArrayList<>();

        private void setTarget(Component line) {
            target.clear();
            line.getVisualOrderText().accept((i, style, codePoint) -> target.add(new Letter(codePoint, style)));
            this.scrambleSmallChanges();
        }

        private void scrambleSmallChanges() {
            int shared = Math.min(shown.size(), target.size());
            var changed = new ArrayList<Integer>();
            for (int i = 0; i < shared; i++) {
                if (!shown.get(i).isSameAs(target.get(i))) {
                    changed.add(i);
                }
            }

            if (changed.size() * 3 <= shared) {
                for (int i : changed) {
                    Letter l = target.get(i);
                    l.whiteTicks = CHANGED_TICKS;
                    l.scrambled = true;
                    shown.set(i, l);
                }
            }
        }

        private boolean pressKey() {
            int size = shown.size();
            if (size > countMatching()) {
                shown.removeLast();
                return true;
            }
            if (size < target.size()) {
                Letter l = target.get(size);
                l.whiteTicks = CHANGED_TICKS;
                shown.add(l);
                return true;
            }
            return false;
        }

        private int countKeysLeft() {
            return shown.size() + target.size() - 2 * countMatching();
        }

        private int countMatching() {
            int i = 0;
            while (i < shown.size() && i < target.size() && shown.get(i).isSameAs(target.get(i))) {
                i++;
            }
            return i;
        }

        private FormattedCharSequence getVisibleText() {
            return FormattedCharSequence.composite(shown.stream().map(Letter::getVisibleText).toList());
        }
    }

    private static class Letter {
        private final int codePoint;
        private final Style style;
        private int whiteTicks = 0;
        private boolean scrambled = false;

        private Letter(int codePoint, Style style) {
            this.codePoint = codePoint;
            this.style = style;
        }

        private boolean isSameAs(Letter other) {
            return codePoint == other.codePoint && style.equals(other.style);
        }

        private FormattedCharSequence getVisibleText() {
            Style s = style;
            if (whiteTicks > 0) {
                s = s.withColor(CHANGED_COLOR);
                if (scrambled) {
                    s = s.withObfuscated(true);
                }
            }
            return FormattedCharSequence.codepoint(codePoint, s);
        }
    }

}
