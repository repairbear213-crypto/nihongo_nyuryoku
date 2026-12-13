package jp.nihongonyuryoku.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public final class ClientInit {
    private ClientInit() {}

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(ClientInit::onClientSetup);
        // 他の Mod の画面描画後の描画(REI のオーバーレイなど)に隠されないよう、最後に実行する
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, ImeRenderHook::onScreenRenderPost);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        // ウィンドウ生成後・メインスレッドで WndProc をサブクラス化する
        event.enqueueWork(() -> ImeBridge.init(Minecraft.getInstance().getWindow().getWindow()));
    }
}
