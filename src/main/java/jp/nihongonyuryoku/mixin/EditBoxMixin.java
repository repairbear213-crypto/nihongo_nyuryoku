package jp.nihongonyuryoku.mixin;

import jp.nihongonyuryoku.client.ClientConfig;
import jp.nihongonyuryoku.client.ImeBridge;
import jp.nihongonyuryoku.client.ImeState;
import jp.nihongonyuryoku.client.PreeditRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EditBox.class)
public abstract class EditBoxMixin extends AbstractWidget {
    @Shadow private Font font;
    @Shadow private String value;
    @Shadow private int cursorPos;
    @Shadow private int displayPos;
    @Shadow private boolean bordered;

    // Mixin 用のダミーコンストラクタ(実際には呼ばれない)
    private EditBoxMixin() {
        super(0, 0, 0, 0, CommonComponents.EMPTY);
    }

    /** vanilla の EditBox(チャット・看板・金床など)のフォーカスで IME を ON/OFF する。 */
    @Inject(method = "setFocused", at = @At("TAIL"))
    private void nihongo_nyuryoku$onFocus(boolean focused, CallbackInfo ci) {
        ImeState.setFocus(this, focused);
    }

    @Inject(method = "renderWidget", at = @At("TAIL"))
    private void nihongo_nyuryoku$renderPreedit(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        // フォーカス状態を描画時にも同期(画面を開く前にフォーカスされた場合などの取りこぼし対策)
        if (this.isFocused()) {
            if (!ImeState.isOwner(this)) ImeState.setFocus(this, true);
        } else {
            if (ImeState.isOwner(this)) ImeState.setFocus(this, false);
            return;
        }

        int x = this.bordered ? this.getX() + 4 : this.getX();
        int y = this.bordered ? this.getY() + (this.height - 8) / 2 : this.getY();
        int from = Mth.clamp(this.displayPos, 0, this.value.length());
        int to = Mth.clamp(this.cursorPos, from, this.value.length());
        int caretX = x + this.font.width(this.value.substring(from, to));

        int w = ImeState.hasPreedit() ? PreeditRenderer.draw(g, this.font, caretX, y) : 0;
        ImeBridge.updateCandidateWindow(caretX, y, Math.max(w, 1), this.font.lineHeight);
    }
}
