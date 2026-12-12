package jp.nihongonyuryoku.mixin.compat;

import jp.nihongonyuryoku.client.ClientConfig;
import jp.nihongonyuryoku.client.ImeBridge;
import jp.nihongonyuryoku.client.ImeState;
import jp.nihongonyuryoku.client.PreeditRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * FTB Library の 1行テキストボックス(FTB Quests のタイトル/ID/数値入力など。サブクラス含む)。
 * FTB Library が無ければ @Pseudo によりこの Mixin は無視される。コンパイル時の FTB 依存は無い。
 */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftblibrary.ui.TextBox", remap = false)
public abstract class FtbTextBoxMixin {
    @Shadow private boolean isFocused;
    @Shadow private String text;
    @Shadow private int displayPos;
    @Shadow private int cursorPos;

    // setFocused は final だが Mixin なら注入できる
    @Inject(method = "setFocused", at = @At("TAIL"), remap = false)
    private void nihongo_nyuryoku$onFocus(boolean focused, CallbackInfo ci) {
        ImeState.setFocus(this, focused);
    }

    // draw(GuiGraphics, Theme, int x, int y, int w, int h) — Theme 型は参照できないので @Coerce で受ける
    @Inject(method = "draw", at = @At("TAIL"), remap = false)
    private void nihongo_nyuryoku$renderPreedit(GuiGraphics g, @Coerce Object theme,
                                                int x, int y, int w, int h, CallbackInfo ci) {
        // FTB の画面は「画面を開く前(コンストラクタ内)」に setFocused(true) することがあるため、描画時にも同期する
        if (this.isFocused) {
            if (!ImeState.isOwner(this)) ImeState.setFocus(this, true);
        } else {
            if (ImeState.isOwner(this)) ImeState.setFocus(this, false);
            return;
        }

        Font font = Minecraft.getInstance().font;
        int from = Mth.clamp(this.displayPos, 0, this.text.length());
        int to = Mth.clamp(this.cursorPos, from, this.text.length());
        // FTB の TextBox は x+4 から描画し、縦は (h - 8) / 2 の位置(バイトコード上の定数から)
        int caretX = x + 4 + font.width(this.text.substring(from, to));
        int caretY = y + (h - 8) / 2 + 1;

        int pw = ImeState.hasPreedit() ? PreeditRenderer.draw(g, font, caretX, caretY) : 0;
        ImeBridge.updateCandidateWindow(caretX, caretY, Math.max(pw, 1), font.lineHeight);
    }
}
