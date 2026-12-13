package jp.nihongonyuryoku.client.compat;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * REI のウィジェットの範囲(getBounds())を取り出す。
 * 範囲を表す Rectangle クラスは REI(Cloth Config 同梱の math ライブラリ)のもので、コンパイル時には参照できないため、
 * リフレクションで x / y / width / height を読む。メソッド・フィールドは最初の 1 回だけ探してキャッシュする。
 */
public final class ReiBounds {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static Method getBounds;
    private static Field fieldX, fieldY, fieldWidth, fieldHeight;
    private static boolean failed;

    private ReiBounds() {}

    /** {x, y, width, height} を返す。取得できなければ null。 */
    public static int[] of(Object widget) {
        if (failed) return null;
        try {
            if (getBounds == null) {
                getBounds = widget.getClass().getMethod("getBounds");
                Class<?> rect = getBounds.getReturnType();
                fieldX = rect.getField("x");
                fieldY = rect.getField("y");
                fieldWidth = rect.getField("width");
                fieldHeight = rect.getField("height");
            }
            Object r = getBounds.invoke(widget);
            return new int[] {fieldX.getInt(r), fieldY.getInt(r), fieldWidth.getInt(r), fieldHeight.getInt(r)};
        } catch (Throwable t) {
            failed = true;
            LOGGER.warn("[nihongo_nyuryoku] Could not read REI widget bounds; REI search field support is disabled.", t);
            return null;
        }
    }
}
