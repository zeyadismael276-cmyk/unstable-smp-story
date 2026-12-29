package us;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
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

    private static final int W = 420, H = 240;
    private static int tab = 0;
    private static int selected = 0;
    private int left, top;

    public StoryScreen() {
        super(Component.literal("Unstable Book"));
    }

    // a flat clickable area that we draw ourselves (no grey vanilla buttons)
    private class Flat extends AbstractWidget {
        private final Runnable action;
        private final int kind, index; // 0 = tab, 1 = list row, 2 = play button

        Flat(int x, int y, int w, int h, String label, int kind, int index, Runnable action) {
            super(x, y, w, h, Component.literal(label));
            this.kind = kind;
            this.index = index;
            this.action = action;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            int accent = COLORS[tab];
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean hover = isHoveredOrFocused();
            if (kind == 0) {
                boolean on = index == tab;
                if (on || hover) g.fill(x, y, x + w, y + h, 0xFF2B3550);
                if (on) g.fill(x + 6, y + h - 2, x + w - 6, y + h, accent);
                g.drawCenteredString(font, getMessage(), x + w / 2, y + 6, on ? 0xFFFFFFFF : 0xFFA89F8C);
            } else if (kind == 1) {
                boolean on = index == selected;
                if (on || hover) g.fill(x + 12, y, x + w, y + h, on ? 0xFF26304A : 0xFF232033);
                if (on) g.fill(x + 12, y, x + 14, y + h, accent);
                diamond(g, x + 4, y + h / 2, 3, on ? accent : 0xFF6E6880);
                g.drawString(font, getMessage(), x + 20, y + (h - 8) / 2, on ? 0xFFFFFFFF : 0xFFB8AE9A);
            } else {
                g.fill(x, y, x + w, y + h, accent);
                g.fill(x + 1, y + 1, x + w - 1, y + h - 1, hover ? 0xFF34405E : 0xFF1F2638);
                g.drawCenteredString(font, getMessage(), x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
            }
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            action.run();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }

    private static void diamond(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int i = -r; i <= r; i++) {
            int half = r - Math.abs(i);
            g.fill(cx - half, cy + i, cx + half + 1, cy + i + 1, color);
        }
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        for (int i = 0; i < TABS.length; i++) {
            final int t = i;
            addRenderableWidget(new Flat(left + 24 + i * 76, top + 7, 72, 20, TABS[i], 0, i,
                    () -> { tab = t; selected = 0; rebuildWidgets(); }));
        }
        for (int i = 0; i < PAGES[tab].length; i++) {
            final int n = i;
            addRenderableWidget(new Flat(left + 16, top + 52 + i * 19, 180, 17, PAGES[tab][i].name(), 1, i,
                    () -> { selected = n; rebuildWidgets(); }));
        }
        addRenderableWidget(new Flat(left + 226, top + 180, 170, 22, "PLAY", 2, 0, this::play));
    }

    private void play() {
        int choice = PAGES[tab][selected].choice();
        var server = minecraft.getSingleplayerServer();
        if (server != null) {
            // singleplayer: run it straight on the server, so no /trigger is needed
            String as = "execute as " + minecraft.player.getScoreboardName() + " at @s run ";
            server.execute(() -> {
                var source = server.createCommandSourceStack().withSuppressedOutput();
                server.getCommands().performPrefixedCommand(source, as + "scoreboard players set @s us_choice " + choice);
                server.getCommands().performPrefixedCommand(source, as + "function us:click");
            });
        } else {
            minecraft.player.connection.sendCommand("trigger us_choice set " + choice);
        }
        onClose();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        int accent = COLORS[tab];
        // gold frame with corner diamonds
        g.fill(left, top, left + W, top + H, 0xFF8A6D32);
        g.fill(left + 2, top + 2, left + W - 2, top + H - 2, 0xFF211D2B);
        for (int cx : new int[] {left, left + W - 1})
            for (int cy : new int[] {top, top + H - 1}) diamond(g, cx, cy, 5, 0xFFF0C65A);
        g.fill(left + 8, top + 29, left + W - 8, top + 30, 0xFF8A6D32);
        // two book pages and the spine
        g.fill(left + 8, top + 34, left + 207, top + H - 20, 0xFF18151F);
        g.fill(left + 213, top + 34, left + W - 8, top + H - 20, 0xFF18151F);
        g.fill(left + 209, top + 34, left + 211, top + H - 20, accent);
        g.drawString(font, TABS[tab], left + 16, top + 40, 0xFFA89F8C);
        if (PAGES[tab].length > 1)
            g.fill(left + 20, top + 60, left + 21, top + 60 + (PAGES[tab].length - 1) * 19, 0xFF45405A);

        Entry e = PAGES[tab][selected];
        g.drawString(font, TABS[tab] + "  -  " + (selected + 1) + " / " + PAGES[tab].length, left + 226, top + 44, 0xFFA89F8C);
        g.drawString(font, e.name(), left + 226, top + 60, 0xFFFFFFFF);
        g.fill(left + 226, top + 73, left + 396, top + 74, accent);
        g.drawWordWrap(font, Component.literal(e.text()), left + 226, top + 84, 170, 0xFFD8D0C0);
        g.drawCenteredString(font, "Pick on the left, then press PLAY", left + W / 2, top + H - 14, 0xFFD8B45A);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
