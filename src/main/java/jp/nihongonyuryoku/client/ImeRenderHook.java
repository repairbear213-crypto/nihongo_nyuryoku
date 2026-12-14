package jp.nihongonyuryoku.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * 変換中の文字・候補リストの描画。
 * 入力欄ごとの描画処理の末尾に差し込む方式だと、Modern UI のように EditBox の描画を丸ごと置き換えて
 * キャンセルする Mod があると一度も実行されない。そのため、入力欄は描画時にキャレット位置を報告するだけにし、
 * 実際の描画は画面の描画がすべて終わった後(ScreenEvent.Render.Post)にここでまとめて行う。
 */
public final class ImeRenderHook {
    private ImeRenderHook() {}

    public static void onScreenRenderPost(ScreenEvent.Render.Post event) {
        if (!ImeState.hasCaret()) return;
        int x = ImeState.caretX();
        int y = ImeState.caretY();
        float scale = ImeState.caretScale();
        ImeState.clearCaret(); // 入力欄が今フレーム描画されなければ、次フレームは何も描かない

        Font font = Minecraft.getInstance().font;
        int width = ImeState.hasPreedit() ? PreeditRenderer.draw(event.getGuiGraphics(), font, x, y, scale) : 0;
        ImeBridge.updateCandidateWindow(x, y, Math.max(width, 1), Math.round(font.lineHeight * scale));
        ImeModeIndicator.draw(event.getGuiGraphics(), font, x, y, scale);
    }
}
