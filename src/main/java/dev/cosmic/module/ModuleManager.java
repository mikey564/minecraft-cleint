package dev.cosmic.module;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    public static final String[] CATEGORIES = {"Combat", "Visual", "World", "Camera", "HUD"};

    public static void init() {
        MODULES.add(new KillAura()); MODULES.add(new AutoTotem()); MODULES.add(new Velocity());
        MODULES.add(new Xray()); MODULES.add(new BlockEsp()); MODULES.add(new StorageEsp());
        MODULES.add(new Fullbright()); MODULES.add(new CustomSky()); MODULES.add(new CustomSkin());
        MODULES.add(new TunnelFinder()); MODULES.add(new SusChunk()); MODULES.add(new BaseFinder());
        MODULES.add(new Freecam()); MODULES.add(new Freelook());
        MODULES.add(new InfoHud()); MODULES.add(new ModuleList()); MODULES.add(new FakeStats());
        MODULES.add(new ChunkRadar()); MODULES.add(new CaveAnalyzer()); MODULES.add(new TotemTweaks());
        get(InfoHud.class).enabled = true;
        get(ModuleList.class).enabled = true;
    }
    public static List<Module> all() { return MODULES; }
    @SuppressWarnings("unchecked")
    public static <T extends Module> T get(Class<T> c) {
        for (Module m : MODULES) if (c.isInstance(m)) return (T) m;
        return null;
    }
}
