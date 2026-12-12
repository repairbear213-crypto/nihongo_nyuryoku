package jp.nihongonyuryoku.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

import java.util.List;

/** 変換中の文字列(preedit)と候補リストを (x, y) 付近に描画する。preedit の幅(GUI px)を返す。 */
public final class PreeditRenderer {
    private static final int BG = 0xFF202020;
    private static final int FG = 0xFFFFFFFF;
    private static final int UNDERLINE = 0xFFAAAAAA;
    private static final int UNDERLINE_TARGET = 0xFFFFFF55; // 変換対象の文節
    private static final int LIST_BG = 0xF0181818;
    private static final int LIST_BORDER = 0xFF707070;
    private static final int LIST_SELECTED = 0xFF3A6EA5;

    // IMM32 の ATTR_*
    private static final int ATTR_TARGET_CONVERTED = 1;
    private static final int ATTR_CONVERTED = 2;
    private static final int ATTR_TARGET_NOTCONVERTED = 3;

    private PreeditRenderer() {}

    public static int draw(GuiGraphics g, Font font, int x, int y) {
        int width = 0;
        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, 400.0F); // 他のウィジェットより手前に描く
        try {
            if (ClientConfig.drawInlinePreedit()) width = drawPreedit(g, font, x, y);
            if (ClientConfig.drawInlineCandidates()) drawCandidates(g, font, x, y);
        } finally {
            g.pose().popPose();
        }
        return width;
    }

    private static int drawPreedit(GuiGraphics g, Font font, int x, int y) {
        String s = ImeState.preedit();
        if (s.isEmpty()) return 0;
        int width = font.width(s);
        int lh = font.lineHeight;

        g.fill(x, y - 1, x + width + 1, y + lh + 2, BG);
        g.drawString(font, s, x, y, FG, false);

        byte[] attrs = ImeState.attrs();
        boolean converting = false;
        int i = 0;
        while (i < s.length()) {
            int a = i < attrs.length ? attrs[i] : 0;
            if (a == ATTR_TARGET_CONVERTED || a == ATTR_CONVERTED) converting = true;
            boolean target = isTarget(a);
            int j = i + 1;
            while (j < s.length() && isTarget(j < attrs.length ? attrs[j] : 0) == target) j++;
            int x0 = x + font.width(s.substring(0, i));
            int x1 = x + font.width(s.substring(0, j));
            g.fill(x0, y + lh, x1, y + lh + (target ? 2 : 1), target ? UNDERLINE_TARGET : UNDERLINE);
            i = j;
        }

        if (!converting) { // 変換中(候補選択中)は文字列内のカーソルを描かない
            int cx = x + font.width(s.substring(0, Math.min(ImeState.cursor(), s.length())));
            g.fill(cx, y - 1, cx + 1, y + lh + 1, FG);
        }
        return width;
    }

    private static void drawCandidates(GuiGraphics g, Font font, int x, int y) {
        List<String> items = ImeState.candidates();
        if (items.isEmpty()) return;

        int rowH = font.lineHeight + 2;
        int numW = font.width("9 ");
        int textW = 0;
        for (String it : items) textW = Math.max(textW, font.width(it));
        int boxW = numW + textW + 8;
        int boxH = items.size() * rowH + 4;

        int screenW = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int screenH = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        int bx = Mth.clamp(x, 0, Math.max(0, screenW - boxW));
        int by = y + font.lineHeight + 4;
        if (by + boxH > screenH) by = Math.max(0, y - boxH - 2); // 下に入らなければ上に出す

        g.fill(bx - 1, by - 1, bx + boxW + 1, by + boxH + 1, LIST_BORDER);
        g.fill(bx, by, bx + boxW, by + boxH, LIST_BG);

        int sel = ImeState.candidateSelection();
        for (int i = 0; i < items.size(); i++) {
            int ry = by + 2 + i * rowH;
            if (i == sel) g.fill(bx + 1, ry - 1, bx + boxW - 1, ry + rowH - 1, LIST_SELECTED);
            g.drawString(font, String.valueOf(i + 1), bx + 4, ry, 0xFFAAAAAA, false);
            g.drawString(font, items.get(i), bx + 4 + numW, ry, FG, false);
        }
    }

    private static boolean isTarget(int a) {
        return a == ATTR_TARGET_CONVERTED || a == ATTR_TARGET_NOTCONVERTED;
    }
}
