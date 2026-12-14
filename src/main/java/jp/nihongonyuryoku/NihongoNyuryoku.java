package jp.nihongonyuryoku;

import jp.nihongonyuryoku.client.ClientInit;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/** クライアント専用 Mod。サーバー側ではこのクラスは読み込まれない。 */
@Mod(value = NihongoNyuryoku.MOD_ID, dist = Dist.CLIENT)
public class NihongoNyuryoku {
    public static final String MOD_ID = "nihongo_nyuryoku";

    public NihongoNyuryoku(IEventBus modEventBus, ModContainer container) {
        ClientInit.register(modEventBus, container);
    }
}
