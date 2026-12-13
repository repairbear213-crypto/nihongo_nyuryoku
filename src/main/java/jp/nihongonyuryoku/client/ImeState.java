package jp.nihongonyuryoku.client;

import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * IME の共有状態。全てメインスレッド(描画スレッド)からのみ触る前提。
 * FTB Library などのアダプタも、このクラスの setFocus / setPreedit 周りだけを使えば連携できる。
 */
public final class ImeState {
    private ImeState() {}

    private static Object owner;                 // 現在 IME 入力の対象になっているウィジェット
    private static String preedit = "";          // 変換中の文字列
    private static byte[] attrs = new byte[0];   // 文字ごとの変換属性(ATTR_*)
    private static int cursor;                   // preedit 内のカーソル位置(UTF-16 単位)
    private static java.util.List<String> candidates = java.util.List.of(); // 現在ページの候補
    private static int candSelection = -1;       // 現在ページ内での選択位置(なければ -1)

    // 入力欄が「今フレームの」描画時に報告したキャレット位置(GUI 座標)。描画イベントで使って消す
    private static boolean caretValid;
    private static int caretX, caretY, caretH;
    private static float caretScale = 1.0F;

    /** テキスト入力欄がフォーカスを得た/失ったときに呼ぶ。 */
    public static void setFocus(Object widget, boolean focused) {
        if (focused) {
            // Cloth Config のように毎フレーム setFocused(true) を呼ぶ Mod があるため、入力欄が切り替わったときだけ処理する
            if (owner != widget) {
                ImeBridge.debug("focus ON  owner={}", widget.getClass().getName());
                owner = widget;
                clearPreedit(); // 変換中の文字・候補は前の入力欄のもの
            }
            ImeBridge.setEnabled(true);
        } else if (owner == widget) {
            ImeBridge.debug("focus OFF owner={}", widget.getClass().getName());
            owner = null;
            clearPreedit();
            ImeBridge.setEnabled(false);
        }
    }

    /**
     * 入力欄が描画時に呼ぶ。owner 以外からの報告は無視する。
     * (lx, ly) は入力欄自身の座標系での位置。Patchouli のように画面を拡大縮小・移動した状態で入力欄を描画する
     * Mod があるため、現在の描画の変換行列を通して画面(GUI)座標と拡大率に直して保存する。
     */
    public static void setCaret(Object widget, GuiGraphics g, int lx, int ly, int height) {
        if (owner != widget) return;
        Matrix4f m = g.pose().last().pose();
        Vector4f v = new Vector4f(lx, ly, 0.0F, 1.0F);
        m.transform(v);
        float s = m.m00();
        caretScale = s > 0.0F ? s : 1.0F; // 一様な拡大縮小のみを想定
        caretX = Math.round(v.x);
        caretY = Math.round(v.y);
        caretH = height;
        caretValid = true;
    }

    public static boolean hasCaret() { return caretValid; }
    public static int caretX() { return caretX; }
    public static int caretY() { return caretY; }
    public static int caretHeight() { return caretH; }
    public static float caretScale() { return caretScale; }
    public static void clearCaret() { caretValid = false; }

    public static boolean isOwner(Object widget) {
        return owner == widget;
    }

    /** 画面切り替え時などに全てリセットする。 */
    public static void reset() {
        owner = null;
        caretValid = false;
        ImeModeIndicator.clear();
        clearPreedit();
        ImeBridge.setEnabled(false);
    }

    static void setPreedit(String text, byte[] attr, int cursorPos) {
        preedit = text;
        attrs = attr;
        cursor = cursorPos;
    }

    static void clearPreedit() {
        preedit = "";
        attrs = new byte[0];
        cursor = 0;
        clearCandidates();
    }

    static void setCandidates(java.util.List<String> items, int selection) {
        candidates = items;
        candSelection = selection;
    }

    static void clearCandidates() {
        candidates = java.util.List.of();
        candSelection = -1;
    }

    public static java.util.List<String> candidates() { return candidates; }
    public static int candidateSelection() { return candSelection; }

    public static boolean hasPreedit() { return !preedit.isEmpty(); }
    public static String preedit() { return preedit; }
    public static byte[] attrs() { return attrs; }
    public static int cursor() { return cursor; }
}
