package jp.nihongonyuryoku.client;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * IME の入力モードを切り替えたとき(半角/全角キーなど)に、現在のモードを 1 文字で小さく一瞬だけ表示する。
 * 表示は入力位置(キャレット)の近くに出し、時間が経つとフェードアウトする。
 */
public final class ImeModeIndicator {
    private static final long DURATION_MS = 1600L;
    private static final long FADE_MS = 400L;

    private static String lastLabel;   // 直近に確認したモード
    private static String shownLabel;  // 表示中のモード(なければ null)
    private static long shownAt;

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
        boolean changed = !label.equals(lastLabel);
        lastLabel = label;
        if (explicitToggle || changed) {
            shownLabel = label;
            shownAt = Util.getMillis();
        }
    }

    static void clear() {
        shownLabel = null;
    }

    /** (x, y) は入力位置の画面(GUI)座標。表示の大きさは拡大率に関係なく一定にする。 */
    public static void draw(GuiGraphics g, Font font, int x, int y, float scale) {
        String label = shownLabel;
        if (label == null || !ClientConfig.showModeIndicator()) return;

        long age = Util.getMillis() - shownAt;
        if (age >= DURATION_MS) {
            shownLabel = null;
            return;
        }
        int alpha = age < DURATION_MS - FADE_MS ? 255 : (int) (255L * (DURATION_MS - age) / FADE_MS);
        if (alpha < 8) return;

        int w = font.width(label) + 8;
        int h = font.lineHeight + 4;
        int lineH = Math.round(font.lineHeight * scale);
        int screenW = Minecraft.getInstance().getWindow().getGuiScaledWidth();

        int bx = Math.max(0, Math.min(x, screenW - w));
        int by = y - h - 3;          // 入力位置の少し上
        if (by < 0) by = y + lineH + 3; // 上に入らなければ下

        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, 400.0F);
        g.fill(bx - 1, by - 1, bx + w + 1, by + h + 1, (alpha << 24) | 0x707070);
        g.fill(bx, by, bx + w, by + h, (alpha << 24) | 0x181818);
        g.drawString(font, label, bx + 4, by + 2, (alpha << 24) | 0xFFFFFF, false);
        g.pose().popPose();
    }
}
