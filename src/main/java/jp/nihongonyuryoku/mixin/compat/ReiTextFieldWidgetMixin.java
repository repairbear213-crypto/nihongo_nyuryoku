package jp.nihongonyuryoku.mixin.compat;

import jp.nihongonyuryoku.client.ImeState;
import jp.nihongonyuryoku.client.compat.ReiBounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * REI(Roughly Enough Items)の検索欄。REI は vanilla の EditBox ではなく独自の TextFieldWidget を使う。
 * REI 本体のメソッド名は、vanilla のメソッドを上書きしているもの(setFocused / render)が Forge の
 * 実行時の名前(m_93692_ / m_88315_)になっているので、その名前で指定している。
 * 検索欄(OverlaySearchField)は、どちらのメソッドも親クラスの処理を呼ぶので、この注入が実行される。
 */
@Pseudo
@Mixin(targets = "me.shedaniel.rei.impl.client.gui.widget.basewidgets.TextFieldWidget", remap = false)
public abstract class ReiTextFieldWidgetMixin {
    @Shadow private String text;
    @Shadow protected int firstCharacterIndex;
    @Shadow protected int cursorPos;
    @Shadow protected boolean editable;
    @Shadow private boolean hasBorder;
    @Shadow private boolean focused;
    @Shadow private boolean visible;

    @Inject(method = "m_93692_", at = @At("TAIL"), remap = false)
    private void nihongo_nyuryoku$onFocus(boolean focused, CallbackInfo ci) {
        ImeState.setFocus(this, focused && this.editable);
    }

    @Inject(method = "m_88315_", at = @At("HEAD"), remap = false)
    private void nihongo_nyuryoku$trackCaret(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!this.visible || !this.focused || !this.editable) {
            if (ImeState.isOwner(this)) ImeState.setFocus(this, false);
            return;
        }
        if (!ImeState.isOwner(this)) ImeState.setFocus(this, true);

        int[] b = ReiBounds.of(this); // {x, y, width, height}
        if (b == null) return;

        Font font = Minecraft.getInstance().font;
        // テキストの描画位置は、枠ありなら x+4、縦は (高さ - 8) / 2 の位置(枠なしなら範囲の左上)
        int x = this.hasBorder ? b[0] + 4 : b[0];
        int y = this.hasBorder ? b[1] + (b[3] - 8) / 2 : b[1];
        int from = Mth.clamp(this.firstCharacterIndex, 0, this.text.length());
        int to = Mth.clamp(this.cursorPos, from, this.text.length());
        int caretX = x + font.width(this.text.substring(from, to));

        ImeState.setCaret(this, g, caretX, y, font.lineHeight);
    }
}
