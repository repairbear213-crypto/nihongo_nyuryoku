package jp.nihongonyuryoku.client;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientInit {
    private ClientInit() {}

    public static void register(IEventBus modEventBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        modEventBus.addListener(ClientInit::onClientSetup);
        // 他の Mod の画面描画後の描画(REI のオーバーレイなど)に隠されないよう、最後に実行する
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ImeRenderHook::onScreenRenderPost);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        // ウィンドウ生成後・メインスレッドで WndProc をサブクラス化する
        event.enqueueWork(() -> ImeBridge.init(Minecraft.getInstance().getWindow().getWindow()));
    }
}
