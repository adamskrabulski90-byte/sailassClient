package pl.bclient.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;


/**
 * B Client 2.0 - ekran Visuals. Wszystkie wspolrzedne sa wymierzone ze screena referencyjnego
 * (1344x756) i skalowane do okna (zachowane proporcje, wysrodkowane).
 */
public final class BClientScreen extends Screen {
    // ---- przestrzen projektu ----
    private static final int DW = 1344, DH = 756;

    // ---- wymiary zmierzone ze screena ----
    private static final float PANEL_X = 226, PANEL_Y = 63, PANEL_W = 892, PANEL_H = 630;
    private static final float SIDE_X = 227, SIDE_Y = 64, SIDE_W = 180, SIDE_H = 628;
    private static final float SEARCH_X = 425, SEARCH_Y = 81, SEARCH_W = 676, SEARCH_H = 40;
    private static final float CARD_W = 332, CARD_H = 50, GLOW_M = 14;
    private static final float[] COL_X = {425, 769};
    private static final float[] ROW_Y = {132, 194, 255, 317, 379, 440, 502, 563, 624};
    private static final float ROW_PITCH = 61.5f;
    private static final float CLIP_TOP = 124, CLIP_BOTTOM = 688;

    // ---- kolory ----
    private static final int WHITE = Gfx.rgb(255, 255, 255);
    private static final int NAV_TEXT = Gfx.rgb(180, 177, 196);
    private static final int NAV_ICON = Gfx.rgb(150, 147, 168);
    private static final int SUB_TEXT = Gfx.rgb(176, 168, 206);
    private static final int SUB_ICON = Gfx.rgb(160, 150, 210);
    private static final int ACTIVE_ICON = Gfx.rgb(171, 136, 236);
    private static final int SECTION = Gfx.rgb(150, 146, 170);
    private static final int GRAY_SMALL = Gfx.rgb(159, 156, 175);
    private static final int CARD_DESC = Gfx.rgb(185, 182, 204);
    private static final int CARD_ON_TITLE = Gfx.rgb(180, 150, 235);
    private static final int CARD_ON_DESC = Gfx.rgb(200, 190, 225);
    private static final int PLACEHOLDER = Gfx.rgb(150, 147, 168);
    private static final int SEARCH_ICON = Gfx.rgb(133, 128, 158);
    private static final int UID = Gfx.rgb(153, 152, 168);
    private static final int CHEVRON = Gfx.rgb(191, 191, 203);
    private static final int LINE_V = Gfx.rgb(48, 45, 62);
    private static final int LINE_H = Gfx.rgb(45, 42, 62);

    private enum Nav {
        VISUALS("Visuals", "visuals", false);
        final String label, icon; final boolean sub;
        Nav(String l, String i, boolean s) { label = l; icon = i; sub = s; }
    }

    private final List<GuiModule> visuals;
    private Nav selected = Nav.VISUALS;
    private final StringBuilder query = new StringBuilder();
    private boolean searchFocused;
    private float scroll, scrollTarget;

    // transformacja okno <-> przestrzen projektu
    private float s = 1, ox, oy;

    public BClientScreen() { this(VisualsModules.defaults()); }

    public BClientScreen(List<GuiModule> visualModules) {
        super(Text.literal("B Client"));
        this.visuals = visualModules;
    }

    @Override public boolean shouldPause() { return false; }

    // ------------------------------------------------------------------ layout helpers

    private boolean expanded() {
        return true;
    }

    private float navCy(Nav n) {
        return 189;
    }

    private boolean navVisible(Nav n) { return !n.sub || expanded(); }

    private List<GuiModule> pageModules() {
        List<GuiModule> out = new ArrayList<>();
        String q = query.toString().toLowerCase(Locale.ROOT).trim();
        for (GuiModule m : visuals) {
            if (!q.isEmpty() && !m.name().toLowerCase(Locale.ROOT).contains(q)
                    && !m.description().toLowerCase(Locale.ROOT).contains(q)) continue;
            out.add(m);
        }
        return out;
    }

    private static float cardX(int i) { return COL_X[i % 2]; }

    private static float cardY(int i) {
        int row = i / 2;
        return row < ROW_Y.length ? ROW_Y[row] : ROW_Y[ROW_Y.length - 1] + (row - ROW_Y.length + 1) * ROW_PITCH;
    }

    private float maxScroll(int count) {
        if (count == 0) return 0;
        float bottom = cardY(count - 1) + CARD_H;
        return Math.max(0, bottom - 674);
    }

    private void updateTransform() {
        s = Math.min(width / (float) DW, height / (float) DH);
        ox = (width - DW * s) / 2f;
        oy = (height - DH * s) / 2f;
        Gfx.pixelScale = s * (float) MinecraftClient.getInstance().getWindow().getScaleFactor();
    }

    private void begin(DrawContext c) {
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(ox, oy, 0);
        m.scale(s, s, 1f);
    }

    private void end(DrawContext c) { c.getMatrices().pop(); }

    private float dx(double mx) { return (float) ((mx - ox) / s); }
    private float dy(double my) { return (float) ((my - oy) / s); }

    private static boolean in(float px, float py, float x, float y, float w, float h) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }

    // ------------------------------------------------------------------ rendering

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        // bez rozmycia - jak na screenie widac ostry swiat z fioletowym nocnym tintem
        c.fillGradient(0, 0, width, height, 0x42190B3F, 0x42100826);
        c.draw();
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        updateTransform();
        renderBackground(c, mouseX, mouseY, delta);

        // plynne przewijanie
        scroll += (scrollTarget - scroll) * Math.min(1f, delta * 0.5f);
        if (Math.abs(scrollTarget - scroll) < 0.05f) scroll = scrollTarget;

        float mx = dx(mouseX), my = dy(mouseY);
        List<GuiModule> mods = pageModules();

        begin(c);
        drawFrame(c);
        drawSidebar(c, mx, my);
        drawSearch(c);
        end(c);

        // karty - z obcieciem (scissor) liczonym poza macierza, zeby nie zalezec od wersji API
        int x1 = (int) Math.floor(ox + 411 * s), y1 = (int) Math.floor(oy + CLIP_TOP * s);
        int x2 = (int) Math.ceil(ox + 1115 * s), y2 = (int) Math.ceil(oy + CLIP_BOTTOM * s);
        c.enableScissor(x1, y1, x2, y2);
        begin(c);
        drawCards(c, mods, mx, my);
        end(c);
        c.disableScissor();
    }

    private void drawFrame(DrawContext c) {
        Gfx.sprite(c, "panel", PANEL_X, PANEL_Y, PANEL_W, PANEL_H, 2, 0xFFFFFFFF);
        Gfx.sprite(c, "sidebar", SIDE_X, SIDE_Y, SIDE_W, SIDE_H, 2, 0xFFFFFFFF);
        Gfx.rect(c, 407, 64, 1, 628, LINE_V);          // pion sidebar / content
        Gfx.rect(c, 227, 135, 180, 1, LINE_H);         // pod logo
        Gfx.rect(c, 227, 629, 180, 1, Gfx.rgb(47, 46, 60)); // nad profilem
    }

    private void drawSidebar(DrawContext c, float mx, float my) {
        // logo + naglowek
        Gfx.icon(c, "logo", 268, 100, 48, 128, WHITE);
        Gfx.text(c, "B Client", 298, 99, 17f, true, WHITE);
        Gfx.text(c, "Version 2.0", 297, 115, 11.25f, false, GRAY_SMALL);

        // sekcje
        Gfx.text(c, "FEATURES", 250, 167, 9.5f, true, SECTION);

        // pigulka zaznaczenia
        float pcy = navCy(selected);
        Gfx.sprite(c, "pill", 239, pcy - 16, 156, 33, 3, 0xFFFFFFFF);

        for (Nav n : Nav.values()) {
            if (!navVisible(n)) continue;
            float cy = navCy(n);
            boolean active = n == selected;
            boolean visualsParent = n == Nav.VISUALS && expanded();
            float iconCx = n.sub ? 273 : 258;
            float iconSize = n.sub ? 22 : 24;
            int iconColor = active || visualsParent ? ACTIVE_ICON : (n.sub ? SUB_ICON : NAV_ICON);
            Gfx.icon(c, n.icon, iconCx, cy, iconSize, 64, iconColor);
            int textColor = active || visualsParent ? WHITE : (n.sub ? SUB_TEXT : NAV_TEXT);
            float tx = n.sub ? 289 : 274;
            float base = cy + 6;
            Gfx.text(c, n.label, tx, base, active || visualsParent ? 13.25f : 13.5f, active || visualsParent, textColor);
        }

        // profil
        Gfx.sprite(c, "avatar", 245, 642, 38, 38, 3, 0xFFFFFFFF);
        Gfx.textCentered(c, "B", 264, 667.5f, 18f, true, WHITE);
        Gfx.text(c, "Boyka", 294, 659, 13.25f, true, WHITE);
        Gfx.text(c, "UID: 00001", 294, 674, 11.25f, false, UID);
        Gfx.icon(c, "chevron", 380, 661, 24, 64, CHEVRON);
    }

    private void drawSearch(DrawContext c) {
        Gfx.sprite(c, "searchbar", SEARCH_X, SEARCH_Y, SEARCH_W, SEARCH_H, 3, 0xFFFFFFFF);
        if (query.length() == 0) {
            Gfx.text(c, "Search modules...", 441, 106, 13.25f, false, PLACEHOLDER);
        } else {
            Gfx.text(c, query.toString(), 441, 106, 13.25f, false, WHITE);
        }
        if (searchFocused && (System.currentTimeMillis() / 500) % 2 == 0) {
            float cx = 441 + (query.length() == 0 ? 0 : Gfx.width(query.toString(), 13.25f, false)) + 1;
            Gfx.rect(c, cx, 92, 1, 17, WHITE);
        }
        Gfx.icon(c, "search_icon", 1075, 101, 26, 64, SEARCH_ICON);
    }

    private void drawCards(DrawContext c, List<GuiModule> mods, float mx, float my) {
        for (int i = 0; i < mods.size(); i++) {
            GuiModule m = mods.get(i);
            float x = cardX(i), y = cardY(i) - scroll;
            if (y + CARD_H < CLIP_TOP - GLOW_M || y > CLIP_BOTTOM + GLOW_M) continue;
            boolean on = m.isEnabled();
            boolean hover = in(mx, my, x, y, CARD_W, CARD_H) && my > CLIP_TOP && my < CLIP_BOTTOM;
            if (on) Gfx.sprite(c, "card_on", x - GLOW_M, y - GLOW_M, CARD_W + 2 * GLOW_M, CARD_H + 2 * GLOW_M, 3, 0xFFFFFFFF);
            else Gfx.sprite(c, hover ? "card_hover" : "card", x, y, CARD_W, CARD_H, 3, 0xFFFFFFFF);
            Gfx.text(c, m.name(), x + 12.5f, y + 22, 13.25f, true, on ? CARD_ON_TITLE : WHITE);
            Gfx.text(c, m.description(), x + 12.5f, y + 38, 11.25f, false, on ? CARD_ON_DESC : CARD_DESC);
        }
    }

    // ------------------------------------------------------------------ input

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        updateTransform();
        float mx = dx(mouseX), my = dy(mouseY);

        // nawigacja
        for (Nav n : Nav.values()) {
            if (!navVisible(n)) continue;
            if (in(mx, my, 239, navCy(n) - 16, 156, 33)) { selected = n; scrollTarget = scroll = 0; return true; }
        }
        // wyszukiwarka
        if (in(mx, my, SEARCH_X, SEARCH_Y, SEARCH_W, SEARCH_H)) { searchFocused = true; return true; }
        searchFocused = false;

        // karty
        if (my > CLIP_TOP && my < CLIP_BOTTOM) {
            List<GuiModule> mods = pageModules();
            for (int i = 0; i < mods.size(); i++) {
                if (in(mx, my, cardX(i), cardY(i) - scroll, CARD_W, CARD_H)) {
                    GuiModule m = mods.get(i);
                    if (button == 0) m.setEnabled(!m.isEnabled());
                    else if (button == 1) m.openSettings();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollTarget = Math.max(0, Math.min(maxScroll(pageModules().size()), scrollTarget - (float) verticalAmount * 40f));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) { searchFocused = false; return true; }
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                if (query.length() > 0) query.deleteCharAt(query.length() - 1);
                scrollTarget = scroll = 0;
                return true;
            }
            return true; // nie zamykaj ekranu innymi klawiszami podczas pisania
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocused && chr >= 32 && chr != 127 && query.length() < 32) {
            query.append(chr);
            scrollTarget = scroll = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }
}
