package jp.nihongonyuryoku;

import jp.nihongonyuryoku.client.ClientInit;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;

/** クライアント専用 Mod。サーバー側では何もしない。 */
@Mod(NihongoNyuryoku.MOD_ID)
public class NihongoNyuryoku {
    public static final String MOD_ID = "nihongo_nyuryoku";

    public NihongoNyuryoku() {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientInit::register);
    }
}
