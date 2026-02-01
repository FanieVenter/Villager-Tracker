package com.fanieventer.villagertracker;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.DeltaTracker;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.util.math.ColorHelper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

public class VillagerTrackerHud implements HudElement {

    // ---- toggle state ------------------------------------------------
    private boolean visible = true;

    // ---- layout constants --------------------------------------------
    private static final int PAD     = 4;
    private static final int LINE_H  = 11;   // text height + 1

    // ---- colours (ARGB) ---------------------------------------------
    private static final int BG_COLOR      = ColorHelper.color(160, 0, 0, 0);       // semi-transparent black
    private static final int TITLE_COLOR   = 0xFF_FF_FF_FF;                          // white
    private static final int HEADER_COLOR  = 0xFF_AA_AA_AA;                          // light grey
    private static final int UNEMPLOYED_C  = 0xFF_FF_AA_00;                          // orange
    private static final int TRADING_C     = 0xFF_00_FF_88;                          // green-ish
    private static final int NORMAL_C      = 0xFF_DD_DD_DD;                          // off-white
    private static final int TITLE_BG      = ColorHelper.color(200, 30, 60, 100);    // dark blue tint

    // ------------------------------------------------------------------
    // Main render entry – called every frame by Fabric's HUD layer system
    // ------------------------------------------------------------------
    @Override
    public void render(DrawContext ctx, DeltaTracker delta) {
        MinecraftClient mc = MinecraftClient.getInstance();

        // --- consume keybind clicks ---------------------------------------
        while (TOGGLE_KEY != null && TOGGLE_KEY.consumeClick()) {
            visible = !visible;
        }

        // bail early when hidden or no world loaded
        if (!visible || mc.world == null || mc.player == null) return;

        // --- collect villager data ----------------------------------------
        List<VillagerData> villagers = collectVillagers(mc);

        // --- layout metrics -----------------------------------------------
        int maxWidth = measureMaxWidth(mc, villagers);
        int panelW   = maxWidth + PAD * 2;
        int headerH  = LINE_H + PAD;                        // title row
        int rowCount = villagers.size();
        int bodyH    = rowCount * LINE_H + PAD;
        int panelH   = headerH + bodyH;

        // --- draw background ----------------------------------------------
        int x = 5, y = 5;   // top-left corner of the panel

        // title bar background
        ctx.fill(x, y, x + panelW, y + headerH, TITLE_BG);
        // body background
        ctx.fill(x, y + headerH, x + panelW, y + panelH, BG_COLOR);

        // --- title text ---------------------------------------------------
        String title = "Villager Tracker  [" + rowCount + "]";
        ctx.drawText(mc.textRenderer, title, x + PAD, y + PAD, TITLE_COLOR, true);

        // --- rows ---------------------------------------------------------
        int rowY = y + headerH + PAD / 2;
        for (VillagerData v : villagers) {
            int textColor = chooseColor(v);

            // profession + level
            String left = formatLeft(v);
            ctx.drawText(mc.textRenderer, left, x + PAD, rowY, textColor, true);

            // coordinates (right-aligned)
            String right = formatRight(v);
            int rightX   = x + panelW - PAD - mc.textRenderer.getWidth(right);
            ctx.drawText(mc.textRenderer, right, rightX, rowY, HEADER_COLOR, true);

            rowY += LINE_H;
        }
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Iterate over every entity in the client world; keep VillagerEntity only. */
    private List<VillagerData> collectVillagers(MinecraftClient mc) {
        List<VillagerData> list = new ArrayList<>();
        mc.world.getEntities().forEach(e -> {
            if (e instanceof VillagerEntity v) {
                String name = v.getCustomName() != null
                        ? v.getCustomName().getString()
                        : "Villager";

                String profession = formatProfession(v);
                int level = v.getLevel();   // trade tier 1-5; 0 if no trades set yet

                list.add(new VillagerData(
                        v.getId(), name, profession, level,
                        v.getBlockX(), v.getBlockY(), v.getBlockZ(),
                        v.isTradingWith(mc.player)
                ));
            }
        });

        // Sort: unemployed last, then alphabetically by profession
        list.sort(Comparator.comparing((VillagerData d) -> d.profession().equals("Unemployed") ? 1 : 0)
                .thenComparing(VillagerData::profession)
                .thenComparing(VillagerData::name));
        return list;
    }

    /** Pretty-print the profession enum value. */
    private String formatProfession(VillagerEntity v) {
        // getProfession() returns a VillagerProfession; its toString() is the registry path
        // e.g. "minecraft:farmer" → we capitalise the path segment.
        String raw = v.getProfession().toString(); // "minecraft:farmer"
        if (raw.contains(":")) {
            raw = raw.substring(raw.indexOf(':') + 1);
        }
        if (raw.isEmpty()) return "Unemployed";
        return Character.toUpperCase(raw.charAt(0)) + raw.substring(1).replace('_', ' ');
    }

    /** Left column: name + profession + trade level */
    private String formatLeft(VillagerData v) {
        String lvlStr = v.level() > 0 ? " Lv." + v.level() : "";
        String tradingTag = v.isTradingNow() ? " §a[Trading]§r" : "";
        return v.name() + " — " + v.profession() + lvlStr + tradingTag;
    }

    /** Right column: coordinates */
    private String formatRight(VillagerData v) {
        return v.x() + ", " + v.y() + ", " + v.z();
    }

    /** Pick text colour based on villager state */
    private int chooseColor(VillagerData v) {
        if (v.isTradingNow())              return TRADING_C;
        if (v.profession().equals("Unemployed")) return UNEMPLOYED_C;
        return NORMAL_C;
    }

    /**
     * Measure the widest row so the panel can auto-size.
     * Each row is: left text + 20px gap + right text.
     */
    private int measureMaxWidth(MinecraftClient mc, List<VillagerData> villagers) {
        int titleW = mc.textRenderer.getWidth("Villager Tracker  [" + villagers.size() + "]");
        int maxRow = 0;
        for (VillagerData v : villagers) {
            int w = mc.textRenderer.getWidth(formatLeft(v))
                  + 20
                  + mc.textRenderer.getWidth(formatRight(v));
            maxRow = Math.max(maxRow, w);
        }
        return Math.max(titleW, maxRow);
    }

    // make the private field accessible to the inner render loop
    private static KeyBinding TOGGLE_KEY;
    static { TOGGLE_KEY = null; } // set in onInitializeClient via reflection-free approach below

    // Called once by the client entrypoint after keybind registration
    public static void setToggleKey(KeyBinding key) { TOGGLE_KEY = key; }
}