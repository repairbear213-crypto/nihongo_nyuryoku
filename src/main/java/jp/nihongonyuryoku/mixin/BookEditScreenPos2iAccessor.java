package jp.nihongonyuryoku.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** BookEditScreen の非公開クラス Pos2i(本の中の位置)の x / y を読むためのアクセサ。 */
@Mixin(targets = "net.minecraft.client.gui.screens.inventory.BookEditScreen$Pos2i")
public interface BookEditScreenPos2iAccessor {
    @Accessor("x")
    int nihongo_nyuryoku$getX();

    @Accessor("y")
    int nihongo_nyuryoku$getY();
}
