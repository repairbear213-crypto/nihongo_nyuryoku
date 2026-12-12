package jp.nihongonyuryoku.client;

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

    /** テキスト入力欄がフォーカスを得た/失ったときに呼ぶ。 */
    public static void setFocus(Object widget, boolean focused) {
        if (focused) {
            ImeBridge.debug("focus ON  owner={}", widget.getClass().getName());
            owner = widget;
            ImeBridge.setEnabled(true);
        } else if (owner == widget) {
            ImeBridge.debug("focus OFF owner={}", widget.getClass().getName());
            owner = null;
            clearPreedit();
            ImeBridge.setEnabled(false);
        }
    }

    public static boolean isOwner(Object widget) {
        return owner == widget;
    }

    /** 画面切り替え時などに全てリセットする。 */
    public static void reset() {
        owner = null;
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
