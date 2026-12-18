package pl.bclient.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Pomocnicze rysowanie GUI w "przestrzeni projektu" 1344x756 (rozmiar screena referencyjnego). */
public final class Gfx {
    private Gfx() {}

    public static final Identifier FONT_REG  = Identifier.of("bclient", "ui_regular");
    public static final Identifier FONT_SEMI = Identifier.of("bclient", "ui_semibold");

    /** Rozmiar fontu zdefiniowany w ui_*.json (px). Reszta rozmiarow = skalowanie macierza. */
    public static final float FONT_PX = 16f;
    /** Minecraft rysuje linie bazowa tekstu 7 jednostek pod gorna krawedzia. Jesli tekst jest
     *  przesuniety w pionie o ulamek piksela - zmien tylko te jedna stala. */
    public static final float BASELINE = 7f;

    public static int rgb(int r, int g, int b) { return 0xFF000000 | (r << 16) | (g << 8) | b; }

    public static Identifier tex(String name) {
        return Identifier.of("bclient", "textures/gui/" + name + ".png");
    }

    /** Rysuje sprite o rozmiarze projektowym w x h; k = ile pikseli tekstury przypada na 1 jednostke projektu. */
    public static void sprite(DrawContext c, String name, float x, float y, float w, float h, float k, int color) {
        int tw = Math.round(w * k), th = Math.round(h * k);
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(1f / k, 1f / k, 1f);
        c.drawTexture(RenderLayer::getGuiTextured, tex(name), 0, 0, 0f, 0f, tw, th, tw, th, color);
        m.pop();
        c.draw();
    }

    /** Ikona (biala maska z alfa) wysrodkowana w (cx, cy), kwadrat o boku size, barwiona kolorem. */
    public static void icon(DrawContext c, String name, float cx, float cy, float size, int texPx, int color) {
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(cx - size / 2f, cy - size / 2f, 0);
        m.scale(size / texPx, size / texPx, 1f);
        c.drawTexture(RenderLayer::getGuiTextured, tex(name), 0, 0, 0f, 0f, texPx, texPx, texPx, texPx, color);
        m.pop();
        c.draw();
    }

    public static void rect(DrawContext c, float x, float y, float w, float h, int argb) {
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(w, h, 1f);
        c.fill(0, 0, 1, 1, argb);
        m.pop();
        c.draw();
    }

    private static Text styled(String s, boolean semi) {
        return Text.literal(s).setStyle(Style.EMPTY.withFont(semi ? FONT_SEMI : FONT_REG));
    }

    /** Tekst: x = lewa krawedz, baseline = pozycja linii bazowej (jak na screenie), px = rozmiar fontu. */
    public static void text(DrawContext c, String s, float x, float baseline, float px, boolean semi, int color) {
        float k = px / FONT_PX;
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(x, baseline - BASELINE * k, 0);
        m.scale(k, k, 1f);
        c.drawText(MinecraftClient.getInstance().textRenderer, styled(s, semi), 0, 0, color, false);
        m.pop();
        c.draw();
    }

    public static float width(String s, float px, boolean semi) {
        return MinecraftClient.getInstance().textRenderer.getWidth(styled(s, semi)) * px / FONT_PX;
    }

    public static void textCentered(DrawContext c, String s, float cx, float baseline, float px, boolean semi, int color) {
        text(c, s, cx - width(s, px, semi) / 2f, baseline, px, semi, color);
    }
}
