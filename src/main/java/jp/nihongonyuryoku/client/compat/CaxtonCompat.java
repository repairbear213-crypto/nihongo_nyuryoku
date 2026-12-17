package jp.nihongonyuryoku.client.compat;

import com.mojang.logging.LogUtils;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Caxton(TTF / OTF フォントを使えるようにする Mod)との互換。
 * <p>
 * Caxton は EditBox の描画を丸ごと置き換え、文字列全体を 1 回で整形(カーニング・合字・双方向テキストなど)して描き、
 * キャレットも整形結果(CaxtonText)から求めた位置に描く。vanilla と同じ「先頭〜キャレットまでの部分文字列の幅」で
 * 求めたキャレット位置では、フォントによっては Caxton の描く位置とずれるため、Caxton と同じ式で求める。
 * <p>
 * Caxton の型はコンパイル時には参照できないため、リフレクションで使う(メソッド・フィールドは最初の 1 回だけ探してキャッシュ)。
 * Caxton が無い環境では、最初の 1 回の確認だけで以後は何もしない。
 */
public final class CaxtonCompat {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_FAILURES = 5;

    private static boolean initialized;
    private static boolean unavailable;      // Caxton が無い、または必要な API を取得できなかった
    private static Field caxtonTextField;    // EditBox に Caxton が追加するフィールド caxtonText
    private static Method getRenderer;       // Font#getCaxtonTextRenderer()
    private static Method getHandler;        // CaxtonTextRenderer#getHandler()
    private static Method getOffsetAtIndex;  // CaxtonTextHandler#getOffsetAtIndex(CaxtonText, int, DirectionSetting)
    private static Object directionAuto;
    private static Object directionForceLtr;
    private static int failures;
    private static float bookXScale = Float.NaN; // 本のキャレット位置の倍率(NaN = まだ調べていない)

    private CaxtonCompat() {}

    /**
     * 入力欄の表示開始位置(displayPos)からキャレット(cursorPos)までの横方向の距離(GUI px)を、Caxton の文字配置で返す。
     * Caxton が無い・取得できないときは NaN を返すので、呼び出し側は vanilla の計算に戻すこと。
     */
    public static float cursorOffset(EditBox box, Font font, int displayPos, int cursorPos) {
        if (unavailable) return Float.NaN;
        try {
            if (!initialized) init(font);
            if (unavailable) return Float.NaN;

            Object text = caxtonTextField.get(box);
            if (text == null) return Float.NaN; // まだ Caxton が文字列を整形していない

            Object handler = getHandler.invoke(getRenderer.invoke(font));
            // Caxton の描画と同じ式: 表示開始位置は FORCE_LTR、キャレットは AUTO で求めた位置
            float first = (Float) getOffsetAtIndex.invoke(handler, text, displayPos, directionForceLtr);
            float cursor = (Float) getOffsetAtIndex.invoke(handler, text, cursorPos, directionAuto);
            float offset = cursor - first;
            failures = 0;
            return Float.isFinite(offset) ? offset : Float.NaN;
        } catch (Throwable t) {
            // 文字列の更新直後など、一時的に失敗することがある。その描画だけ vanilla の計算にし、続く場合は無効にする
            if (++failures >= MAX_FAILURES) {
                unavailable = true;
                LOGGER.warn("[nihongo_nyuryoku] Caxton text layout lookup keeps failing; Caxton caret support is disabled.", t);
            }
            return Float.NaN;
        }
    }

    /**
     * Caxton は本のページのキャレット位置(BookEditScreen の Pos2i の x)を、小数を持てるように 16 倍した整数で持っている。
     * その倍率を返す(本来の位置 = x / 倍率)。Caxton が無ければ 1。
     */
    public static float bookXScale(Font font) {
        float cached = bookXScale;
        if (cached == cached) return cached; // NaN ではない = 調べ済み
        float scale = 1.0F;
        try {
            Field f = BookEditScreen.class.getDeclaredField("XSCALE"); // Caxton が BookEditScreen に追加する定数
            f.setAccessible(true);
            scale = f.getFloat(null);
        } catch (NoSuchFieldException e) {
            try {
                // 定数が見つからなくても Caxton が入っていれば、本の処理は同じ(16 倍)
                font.getClass().getMethod("getCaxtonTextRenderer");
                scale = 16.0F;
            } catch (NoSuchMethodException ignored) {
                // Caxton が無い通常の環境
            }
        } catch (Throwable t) {
            LOGGER.warn("[nihongo_nyuryoku] Could not read Caxton's book cursor scale.", t);
        }
        if (!(scale > 0.0F)) scale = 1.0F;
        bookXScale = scale;
        return scale;
    }

    private static void init(Font font) {
        initialized = true;
        try {
            // Caxton が入っていれば、Font に HasCaxtonTextRenderer が実装されている。無ければ通常の環境なので、静かに無効にする
            getRenderer = font.getClass().getMethod("getCaxtonTextRenderer");
        } catch (NoSuchMethodException e) {
            unavailable = true;
            return;
        }
        try {
            getHandler = getRenderer.getReturnType().getMethod("getHandler");
            Class<?> handlerClass = getHandler.getReturnType();
            for (Method m : handlerClass.getMethods()) {
                if (m.getName().equals("getOffsetAtIndex") && m.getParameterCount() == 3) {
                    getOffsetAtIndex = m;
                    break;
                }
            }
            if (getOffsetAtIndex == null) throw new NoSuchMethodException("CaxtonTextHandler#getOffsetAtIndex");
            for (Object constant : getOffsetAtIndex.getParameterTypes()[2].getEnumConstants()) {
                String name = ((Enum<?>) constant).name();
                if (name.equals("AUTO")) directionAuto = constant;
                else if (name.equals("FORCE_LTR")) directionForceLtr = constant;
            }
            if (directionAuto == null || directionForceLtr == null) throw new NoSuchFieldException("DirectionSetting.AUTO / FORCE_LTR");
            caxtonTextField = EditBox.class.getDeclaredField("caxtonText");
            caxtonTextField.setAccessible(true);
        } catch (Throwable t) {
            unavailable = true;
            LOGGER.warn("[nihongo_nyuryoku] Could not hook into Caxton; Caxton caret support is disabled.", t);
        }
    }
}
