package dev.cosmic;

import dev.cosmic.gui.ClickGui;
import dev.cosmic.module.*;import dev.cosmic.module.Module;
import dev.cosmic.util.ChunkScanner;
import dev.cosmic.util.KeyUtil;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;

public class CosmicClient implements ClientModInitializer {
    private static boolean menuPrev;
    private static final Map<Module, Boolean> PREV = new HashMap<>();
    private static ClientWorld greetedWorld;

    @Override
    public void onInitializeClient() {
        System.out.println("[Cosmic] Initializing Cosmic Client");
        ModuleManager.init();
        Config.load();
        ClientTickEvents.END_CLIENT_TICK.register(CosmicClient::tick);
        HudRenderCallback.EVENT.register((ctx, tc) -> {
            for (Module m : ModuleManager.all()) if (m.enabled) m.onHud(ctx);
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> Config.save());
    }

    private static void tick(MinecraftClient mc) {
        boolean menuDown = KeyUtil.down(Config.menuKey);
        boolean listening = mc.currentScreen instanceof ClickGui g && g.isListening();
        if (menuDown && !menuPrev && !listening) {
            if (mc.currentScreen instanceof ClickGui) mc.setScreen(null);
            else if (mc.currentScreen == null && mc.world != null) mc.setScreen(new ClickGui());
        }
        menuPrev = menuDown;

        for (Module m : ModuleManager.all()) {
            boolean d = KeyUtil.down(m.key);
            if (d && !PREV.getOrDefault(m, false) && mc.currentScreen == null && mc.world != null && mc.player != null) m.toggle();
            PREV.put(m, d);
        }

        if (mc.world == null || mc.player == null) return;
        if (greetedWorld != mc.world) {
            greetedWorld = mc.world;
            Config.applyPending();
            mc.player.sendMessage(Text.literal("§d[Cosmic] §fLoaded. Press §d" + KeyUtil.name(Config.menuKey) + "§f for the menu."), false);
        }
        if (ModuleManager.get(SusChunk.class).enabled || ModuleManager.get(BaseFinder.class).enabled
                || ModuleManager.get(ChunkRadar.class).enabled) ChunkScanner.tick();
        for (Module m : ModuleManager.all()) if (m.enabled) m.onTick();
    }
}
