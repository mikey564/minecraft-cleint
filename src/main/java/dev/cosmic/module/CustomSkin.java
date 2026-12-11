package dev.cosmic.module;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Put a 64x64 skin PNG at .minecraft/config/cosmic/skin.png, then enable this module. */
public class CustomSkin extends Module {
    public static CustomSkin I;
    public static final Identifier TEX = Identifier.of("cosmic", "custom_skin");
    public final Setting slim = bool("Slim arms", false);

    public CustomSkin() { super("CustomSkin", "Visual", "Client-side skin override (config/cosmic/skin.png)"); I = this; }
    public static boolean active() { return I != null && I.enabled; }

    @Override protected void onEnable() {
        Path p = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("cosmic/skin.png");
        try {
            if (!Files.exists(p)) { Files.createDirectories(p.getParent());
                if (mc.player != null) mc.player.sendMessage(Text.literal("§d[Cosmic] §fPut your skin at " + p), false);
                enabled = false; return; }
            try (InputStream in = Files.newInputStream(p)) {
                NativeImage img = NativeImage.read(in);
                mc.getTextureManager().registerTexture(TEX, new NativeImageBackedTexture(() -> "cosmic_skin", img));
            }
        } catch (Exception e) { e.printStackTrace(); enabled = false; }
    }
}
