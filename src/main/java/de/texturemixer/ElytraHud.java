package de.texturemixer;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Elytra-Symbol am Fadenkreuz, solange man eine Elytra trägt. */
public class ElytraHud {
    public static boolean enabled = false;
    public static boolean above = false;
    public static int size = 2; // 1 bis 4

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pikachu_elytra.txt");
    private static final String[] SYMBOL = {
            ".XXXX.XXXX.",
            "XX..XXX..XX",
            "XX..XXX..XX",
            "XX...X...XX",
            ".XX.XXX.XX.",
            "..XXX.XXX.."};

    public static void register() {
        try {
            if (Files.exists(FILE)) {
                String[] p = Files.readString(FILE).trim().split(" ");
                enabled = Boolean.parseBoolean(p[0]);
                above = Boolean.parseBoolean(p[1]);
                size = Math.max(1, Math.min(4, Integer.parseInt(p[2])));
            }
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
        }
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR,
                Identifier.fromNamespaceAndPath("texturemixer", "elytra_symbol"), (ctx, delta) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (!enabled || client.player == null || !client.options.getCameraType().isFirstPerson()) return;
                    var chest = client.player.getItemBySlot(EquipmentSlot.CHEST);
                    if (!BuiltInRegistries.ITEM.getKey(chest.getItem()).getPath().equals("elytra")) return;
                    draw(ctx, ctx.guiWidth() / 2, ctx.guiHeight() / 2);
                });
    }

    /** Zeichnet das Symbol über oder unter den Punkt (cx, cy); auch für die Vorschau. */
    public static void draw(GuiGraphicsExtractor ctx, int cx, int cy) {
        int x = cx - SYMBOL[0].length() * size / 2;
        int y = above ? cy - 6 - SYMBOL.length * size : cy + 7;
        for (int row = 0; row < SYMBOL.length; row++) {
            for (int col = 0; col < SYMBOL[row].length(); col++) {
                if (SYMBOL[row].charAt(col) != 'X') continue;
                ctx.fill(x + col * size, y + row * size, x + (col + 1) * size, y + (row + 1) * size, 0xFFFFFFFF);
            }
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, enabled + " " + above + " " + size);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
