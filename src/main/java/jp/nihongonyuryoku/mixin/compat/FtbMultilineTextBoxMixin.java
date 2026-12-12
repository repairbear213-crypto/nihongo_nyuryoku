package jp.nihongonyuryoku.mixin.compat;

import jp.nihongonyuryoku.client.ClientConfig;
import jp.nihongonyuryoku.client.ImeBridge;
import jp.nihongonyuryoku.client.ImeState;
import jp.nihongonyuryoku.client.PreeditRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.MultilineTextField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * FTB Library の複数行テキストボックス(FTB Quests のクエスト説明文エディタ等)。
 * 内部で vanilla の MultilineTextField を使っているので、カーソル行・桁はそこから取る。
 */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftblibrary.ui.MultilineTextBox", remap = false)
public abstract class FtbMultilineTextBoxMixin {
    @Shadow private boolean isFocused;
    @Shadow private Font font;
    @Shadow private MultilineTextField textField;

    @Inject(method = "setFocused", at = @At("TAIL"), remap = false)
    private void nihongo_nyuryoku$onFocus(boolean focused, CallbackInfo ci) {
        ImeState.setFocus(this, focused);
    }

    @Inject(method = "draw", at = @At("TAIL"), remap = false)
    private void nihongo_nyuryoku$renderPreedit(GuiGraphics g, @Coerce Object theme,
                                                int x, int y, int w, int h, CallbackInfo ci) {
        // MultilineTextEditorScreen はコンストラクタ内で setFocused(true) するため、描画時にも同期する
        if (this.isFocused) {
            if (!ImeState.isOwner(this)) ImeState.setFocus(this, true);
        } else {
            if (ImeState.isOwner(this)) ImeState.setFocus(this, false);
            return;
        }

        String value = this.textField.value();
        int cursor = Math.min(this.textField.cursor(), value.length());
        int line = this.textField.getLineAtCursor();
        MultilineTextField.StringView view = this.textField.getLineView(line);
        int begin = Math.min(view.beginIndex(), cursor);

        // FTB の MultilineTextBox は innerPadding = 4 で、1 行の高さは font.lineHeight
        int caretX = x + 4 + this.font.width(value.substring(begin, cursor));
        int caretY = y + 4 + line * this.font.lineHeight;

        int pw = ImeState.hasPreedit() ? PreeditRenderer.draw(g, this.font, caretX, caretY) : 0;
        ImeBridge.updateCandidateWindow(caretX, caretY, Math.max(pw, 1), this.font.lineHeight);
    }
}
