package jp.nihongonyuryoku.client.compat;

import com.mojang.logging.LogUtils;
import jp.nihongonyuryoku.client.ImeState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Notes mod のノート編集画面の入力欄(タイトル欄 NotesTitleField / 本文欄 NotesTextField)との互換。
 * <p>
 * どちらも vanilla の描画処理を使わず、独自に文字とキャレットを描いているため、vanilla 用の処理(EditBoxMixin)では
 * キャレット位置を取れない。Notes の描画の先頭で、この mod のキャレット位置だけを報告する(描画は ImeRenderHook)。
 * <p>
 * Notes の型はコンパイル時には参照できないため、フィールド・メソッドはリフレクションで最初の 1 回だけ探してキャッシュする。
 * 探せなかった場合は警告を 1 回出して無効になるだけで、ゲームは止まらない。
 * 本文欄は行の折り返し計算が重いため、文字・キャレット・スクロール位置が変わったときだけ Notes のメソッドを呼び、
 * それ以外のフレームでは前回の結果を使い回す。
 */
public final class NotesCompat {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_FAILURES = 5;

    // ---- 本文欄(NotesTextField) ----
    private static boolean bodyInitialized;
    private static boolean bodyUnavailable;
    private static int bodyFailures;
    private static Field bodyText, bodyCursorPos, bodyTopLine, bodyMargin;
    private static Method bodyCursorWidth, bodyCursorLine, bodyCursorVisible;
    // 前回の計算結果(入力欄の左上からの相対位置)と、その計算に使った状態
    private static WeakReference<Object> bodyCachedWidget = new WeakReference<>(null);
    private static String bodyCachedText;
    private static int bodyCachedCursor, bodyCachedTopLine;
    private static boolean bodyCachedVisible;
    private static int bodyOffsetX, bodyOffsetY;

    // ---- タイトル欄(NotesTitleField) ----
    private static boolean titleInitialized;
    private static Field titleScrollOffset;   // 表示開始位置(Notes が描画に使っているもの)
    private static Field titleBordered;       // 背景を描くか(= テキストの余白があるか)

    private NotesCompat() {}

    /** 本文欄(複数行)の描画の先頭から呼ぶ。 */
    public static void trackBody(Object widget, GuiGraphics g) {
        AbstractWidget w = (AbstractWidget) widget;
        if (!syncFocus(w)) return;
        if (bodyUnavailable) return;
        try {
            if (!bodyInitialized) initBody(widget.getClass());
            if (bodyUnavailable) return;

            String text = (String) bodyText.get(widget);
            int cursor = bodyCursorPos.getInt(widget);
            int topLine = bodyTopLine.getInt(widget);
            if (bodyCachedWidget.get() != widget || text != bodyCachedText
                    || cursor != bodyCachedCursor || topLine != bodyCachedTopLine) {
                // 変更があったときだけ、Notes に行の折り返しを計算させる
                int lineHeight = Minecraft.getInstance().font.lineHeight;
                boolean visible = (Boolean) bodyCursorVisible.invoke(widget);
                if (visible) {
                    int margin = bodyMargin.getInt(widget);
                    bodyOffsetX = margin + (Integer) bodyCursorWidth.invoke(widget);
                    bodyOffsetY = margin + (Integer) bodyCursorLine.invoke(widget) * lineHeight;
                }
                bodyCachedVisible = visible;
                bodyCachedText = text;
                bodyCachedCursor = cursor;
                bodyCachedTopLine = topLine;
                bodyCachedWidget = new WeakReference<>(widget);
            }
            bodyFailures = 0;

            if (bodyCachedVisible) {
                ImeState.setCaret(widget, g, w.getX() + bodyOffsetX, w.getY() + bodyOffsetY,
                        Minecraft.getInstance().font.lineHeight);
            } else if (ImeState.isOwner(widget)) {
                ImeState.clearCaret(); // キャレットが表示範囲の外にある間は、変換中の文字を出さない
            }
        } catch (Throwable t) {
            bodyCachedWidget.clear();
            if (++bodyFailures >= MAX_FAILURES) {
                bodyUnavailable = true;
                LOGGER.warn("[nihongo_nyuryoku] Notes text field caret lookup keeps failing; Notes support is disabled.", t);
            }
        }
    }

    /** タイトル欄(1 行)の描画の先頭から呼ぶ。 */
    public static void trackTitle(Object widget, GuiGraphics g) {
        EditBox box = (EditBox) widget;
        if (!syncFocus(box)) return;
        try {
            if (!titleInitialized) initTitle(widget.getClass());
            int scrollOffset = titleScrollOffset != null ? titleScrollOffset.getInt(widget) : 0;
            boolean bordered = titleBordered == null || titleBordered.getBoolean(widget);

            Font font = Minecraft.getInstance().font;
            String value = box.getValue();
            int cursor = Mth.clamp(box.getCursorPosition(), 0, value.length());
            int from = Mth.clamp(scrollOffset, 0, cursor);
            // Notes の描画と同じ位置: 枠ありなら x+4、縦は (高さ - 8) / 2。キャレットが文字の途中にあるときは 1px 左に描かれる
            int x = bordered ? box.getX() + 4 : box.getX();
            int y = bordered ? box.getY() + (box.getHeight() - 8) / 2 : box.getY();
            int caretX = x + font.width(value.substring(from, cursor));
            if (cursor < value.length()) caretX -= 1;
            caretX = Math.min(caretX, box.getX() + box.getWidth());

            ImeState.setCaret(widget, g, caretX, y, font.lineHeight);
        } catch (Throwable t) {
            LOGGER.warn("[nihongo_nyuryoku] Could not read the Notes title field state.", t);
        }
    }

    /** フォーカスを IME に同期する。フォーカスがあれば true。 */
    private static boolean syncFocus(AbstractWidget w) {
        if (w.isFocused()) {
            if (!ImeState.isOwner(w)) ImeState.setFocus(w, true);
            return true;
        }
        if (ImeState.isOwner(w)) ImeState.setFocus(w, false);
        return false;
    }

    private static void initBody(Class<?> cls) {
        bodyInitialized = true;
        try {
            bodyText = field(cls, "text");
            bodyCursorPos = field(cls, "cursorPos");
            bodyTopLine = field(cls, "topVisibleLine");
            bodyMargin = field(cls, "margin");
            bodyCursorWidth = cls.getMethod("getCursorWidth");
            bodyCursorLine = cls.getMethod("getRenderSafeCursorY");
            bodyCursorVisible = cls.getMethod("cursorIsValid");
        } catch (Throwable t) {
            bodyUnavailable = true;
            LOGGER.warn("[nihongo_nyuryoku] Could not hook into the Notes text field; Notes support is disabled.", t);
        }
    }

    private static void initTitle(Class<?> cls) {
        titleInitialized = true;
        try {
            titleScrollOffset = field(cls, "pseudoLineScrollOffset");
            titleBordered = field(cls, "pseudoEnableBackgroundDrawing");
        } catch (Throwable t) {
            // 見つからなくても、表示開始位置 0・枠あり(Notes の既定)として動く
            titleScrollOffset = null;
            titleBordered = null;
            LOGGER.warn("[nihongo_nyuryoku] Could not read the Notes title field internals; using defaults.", t);
        }
    }

    private static Field field(Class<?> cls, String name) throws NoSuchFieldException {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                // 親クラスも探す
            }
        }
        throw new NoSuchFieldException(name);
    }
}
