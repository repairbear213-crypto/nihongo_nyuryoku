package jp.nihongonyuryoku.client;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * IME の入力モードを切り替えたとき(半角/全角キーなど)に、切り替え前のモードから切り替え後のモードへ
 * 滑らかに入れ替わる小さな表示を、入力位置(キャレット)の近くに一瞬だけ出す。
 * 入れ替わりの間は、箱の幅がなめらかに変化し、古い文字は左へ消え、新しい文字は右から左へ現れる。
 */
public final class ImeModeIndicator {
    private static final long FADE_IN_MS = 120L;
    private static final long SWAP_MS = 200L;
    private static final long VISIBLE_MS = 1500L;
    private static final long FADE_OUT_MS = 350L;

    private static final float SLIDE_X = 5.0F; // 文字が左右に動く量(表示倍率をかける前の px)

    private static String lastLabel;  // 直近に確認したモード
    private static String fromLabel;  // 入れ替え前の文字
    private static String toLabel;    // 入れ替え後の文字(表示中のモード。なければ null)
    private static long swapStart;
    private static long shownStart;
    private static long expireAt;

    private ImeModeIndicator() {}

    /** 入力欄に入った時点のモードを記録する(表示はしない)。 */
    static void initialize(String label) {
        lastLabel = label;
    }

    /**
     * モード変更の通知。explicitToggle(IME の ON/OFF 通知)のときは必ず表示し、
     * それ以外(変換モードの通知)はモードが実際に変わったときだけ表示する。
     */
    static void onModeEvent(String label, boolean explicitToggle) {
        if (label == null) return;
        String previous = lastLabel;
        lastLabel = label;
        if (!explicitToggle && label.equals(previous)) return;

        long now = Util.getMillis();
        boolean visible = toLabel != null && now < expireAt;
        fromLabel = visible ? toLabel : previous; // 表示中なら、その文字から滑らかにつなぐ
        toLabel = label;
        swapStart = now;
        if (!visible) shownStart = now;
        expireAt = now + VISIBLE_MS + FADE_OUT_MS;
    }

    static void clear() {
        fromLabel = null;
        toLabel = null;
    }

    /** (x, y) は入力位置の画面(GUI)座標。表示の大きさは入力欄の拡大率に関係なく、設定の倍率で一定にする。 */
    public static void draw(GuiGraphics g, Font font, int x, int y, float inputScale) {
        String to = toLabel;
        if (to == null || !ClientConfig.showModeIndicator()) return;

        long now = Util.getMillis();
        if (now >= expireAt) {
            clear();
            return;
        }

        float fadeIn = clamp01((now - shownStart) / (float) FADE_IN_MS);
        long remaining = expireAt - now;
        float fadeOut = remaining >= FADE_OUT_MS ? 1.0F : remaining / (float) FADE_OUT_MS;
        float boxAlpha = fadeIn * fadeOut;
        if (boxAlpha < 0.03F) return;

        float t = clamp01((now - swapStart) / (float) SWAP_MS);
        float e = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t); // ease-out
        String from = fromLabel;
        boolean swapping = from != null && !from.equals(to) && t < 1.0F;

        float toW = font.width(to);
        float labelW = swapping ? lerp(font.width(from), toW, e) : toW;
        int w = Math.round(labelW) + 6;
        int h = font.lineHeight + 3;

        float s = (float) ClientConfig.modeIndicatorScale();
        float boxW = w * s;
        float boxH = h * s;
        int lineH = Math.round(font.lineHeight * inputScale);
        int screenW = Minecraft.getInstance().getWindow().getGuiScaledWidth();

        float bx = Math.max(0.0F, Math.min(x, screenW - boxW));
        float by = y - boxH - 3.0F;            // 入力位置の少し上
        if (by < 0.0F) by = y + lineH + 3.0F;  // 上に入らなければ下

        g.pose().pushPose();
        g.pose().translate(bx, by, 400.0F);
        g.pose().scale(s, s, 1.0F);

        g.fill(-1, -1, w + 1, h + 1, argb(boxAlpha, 0x707070));
        g.fill(0, 0, w, h, argb(boxAlpha * 0.94F, 0x181818));

        if (swapping) {
            drawGlyph(g, font, from, w, h, -e * SLIDE_X, boxAlpha * (1.0F - e));         // 古い文字は左へ消える
            drawGlyph(g, font, to, w, h, (1.0F - e) * SLIDE_X, boxAlpha * e);            // 新しい文字は右から左へ現れる
        } else {
            drawGlyph(g, font, to, w, h, 0.0F, boxAlpha);
        }
        g.pose().popPose();
    }

    private static void drawGlyph(GuiGraphics g, Font font, String text, int boxW, int boxH, float offsetX, float alpha) {
        if (alpha < 0.03F) return;
        float gx = (boxW - font.width(text)) / 2.0F + offsetX;
        float gy = (boxH - font.lineHeight) / 2.0F + 0.5F;
        g.pose().pushPose();
        g.pose().translate(gx, gy, 0.0F);
        g.drawString(font, text, 0, 0, argb(alpha, 0xFFFFFF), false);
        g.pose().popPose();
    }

    private static int argb(float alpha, int rgb) {
        return (Math.round(clamp01(alpha) * 255.0F) << 24) | rgb;
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float clamp01(float v) {
        return v < 0.0F ? 0.0F : Math.min(v, 1.0F);
    }
}
