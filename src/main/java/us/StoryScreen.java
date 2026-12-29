package us;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class StoryScreen extends Screen {
    // name, description, number sent to /trigger us_choice
    private record Entry(String name, String text, int choice) {}

    private static final String[] TABS = {"STORY", "FREEPLAY", "KITS", "CODEX"};
    private static final int[] COLORS = {0xFFE8B84A, 0xFF4AC8E8, 0xFF6AD878, 0xFFB878F0};

    private static final Entry[][] PAGES = {
        {
            new Entry("The Mafia", "They run this territory and they want your gear.", 41),
            new Entry("The Law", "You fought the Mafia. Now the Law wants you for it.", 42),
            new Entry("Cindercrest", "Civil war. Rebels are at the gates.", 43),
            new Entry("The Far Lands", "Something guards the weapon plans at the edge.", 44),
            new Entry("Orbital Strike", "Stop the gunners before they finish.", 45),
            new Entry("NULL", "The last command. Face the NULL Commander.", 46),
        },
        {
            new Entry("NULL", "Drone > Operative > Commander > Totem Holder", 21),
            new Entry("The Law", "Recruit > Officer > Marshal > Judge", 22),
            new Entry("Mafia", "Runner > Enforcer > Underboss > Boss", 23),
            new Entry("Pirates", "Deckhand > Raider > First Mate > Captain", 24),
            new Entry("Cindercrest", "Citizen > Soldier > General > Ruler", 25),
            new Entry("Cave Kingdom", "Crawler > Cave Guard > Web Knight > Cave Royal", 26),
            new Entry("Take a bounty", "Fight VexBot bots to rank up. Join a faction first.", 30),
            new Entry("My progress", "Shows your kills in chat.", 31),
        },
        {
            new Entry("Sword", "Iron armor, sword, shield and golden apples.", 50),
            new Entry("Axe", "Diamond axe and chestplate with a shield.", 51),
            new Entry("Archer", "Bow, arrows and light armor.", 52),
            new Entry("Tank", "Netherite chestplate, totem and golden apples.", 53),
        },
        {
            new Entry("Respawn bots", "Restarts the current story fight.", 9),
            new Entry("Remove all bots", "Clears every story and bounty bot.", 32),
        },
    };

    private static int tab = 0;
    private static int selected = 0;
    private int left, top;

    public StoryScreen() {
        super(Component.literal("Unstable Book"));
    }

    @Override
    protected void init() {
        left = (width - 360) / 2;
        top = (height - 220) / 2;
        for (int i = 0; i < TABS.length; i++) {
            final int t = i;
            addRenderableWidget(Button.builder(Component.literal(TABS[i]), b -> { tab = t; selected = 0; rebuildWidgets(); })
                    .bounds(left + 8 + i * 87, top + 6, 83, 20).build());
        }
        for (int i = 0; i < PAGES[tab].length; i++) {
            final int n = i;
            addRenderableWidget(Button.builder(Component.literal(PAGES[tab][i].name()), b -> { selected = n; rebuildWidgets(); })
                    .bounds(left + 10, top + 36 + i * 22, 150, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("PLAY"), b -> {
            minecraft.player.connection.sendCommand("trigger us_choice set " + PAGES[tab][selected].choice());
            onClose();
        }).bounds(left + 190, top + 180, 150, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        int color = COLORS[tab];
        g.fill(left - 2, top - 2, left + 362, top + 222, color);
        g.fill(left, top, left + 360, top + 220, 0xFF17141F);
        g.fill(left + 6, top + 30, left + 168, top + 214, 0xFF221E2E);
        g.fill(left + 176, top + 30, left + 354, top + 214, 0xFF221E2E);
        Entry e = PAGES[tab][selected];
        g.drawString(font, TABS[tab], left + 186, top + 40, color);
        g.drawString(font, e.name(), left + 186, top + 56, 0xFFFFFFFF);
        g.fill(left + 186, top + 68, left + 344, top + 69, color);
        g.drawWordWrap(font, Component.literal(e.text()), left + 186, top + 78, 156, 0xFFC8C0B0);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
