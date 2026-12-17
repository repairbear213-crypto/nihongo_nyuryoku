package jp.nihongonyuryoku.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import jp.nihongonyuryoku.client.ImeState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * vanilla の看板(立て看板・壁看板・吊り看板)の編集画面。
 * 入力欄(EditBox)ではなく、画面自身が TextFieldHelper で文字を受け取って描画しているため、
 * 画面そのものを IME の入力対象にして、描画の先頭で編集中の行のキャレット位置を報告する(描画は ImeRenderHook)。
 */
@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenMixin extends Screen {
    @Shadow @Final private SignBlockEntity sign;
    @Shadow @Final private String[] messages;
    @Shadow private int line;
    @Shadow private TextFieldHelper signField;

    @Shadow protected abstract Vector3f getSignTextScale();

    // Mixin 用のダミーコンストラクタ(実際には呼ばれない)
    private AbstractSignEditScreenMixin() {
        super(CommonComponents.EMPTY);
    }

    @Inject(method = "renderSignText", at = @At("HEAD"))
    private void nihongo_nyuryoku$trackCaret(GuiGraphics g, CallbackInfo ci) {
        if (this.signField == null) return;
        // この画面にいる間は、画面全体を入力対象にする(画面を閉じると MinecraftMixin が IME を OFF にする)
        if (!ImeState.isOwner(this)) ImeState.setFocus(this, true);

        String s = this.messages[this.line];
        if (s == null) return;
        if (this.font.isBidirectional()) s = this.font.bidirectionalShaping(s);

        // vanilla の描画と同じ位置: 行の中央揃えで、先頭からキャレットまでの幅だけ右
        int cursor = Mth.clamp(this.signField.getCursorPos(), 0, s.length());
        int lineHeight = this.sign.getTextLineHeight();
        int x = this.font.width(s.substring(0, cursor)) - this.font.width(s) / 2;
        int y = this.line * lineHeight - 4 * lineHeight / 2;

        // この時点では、看板の文字用の移動・拡大(renderSignText の冒頭の処理)がまだ掛かっていないので、同じ変換を掛けて報告する
        Vector3f scale = this.getSignTextScale();
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(0.0F, 0.0F, 4.0F);
        pose.scale(scale.x(), scale.y(), scale.z());
        ImeState.setCaret(this, g, x, y, this.font.lineHeight);
        pose.popPose();
    }
}
