package pl.bclient.gui;

import java.util.ArrayList;
import java.util.List;

import pl.bclient.gui.GuiModule.Group;

/** Lista modulow Visuals w DOKLADNEJ kolejnosci ze screena (wierszami: lewa, prawa kolumna). */
public final class VisualsModules {
    private VisualsModules() {}

    public static List<GuiModule> defaults() {
        List<GuiModule> l = new ArrayList<>();
        l.add(new GuiModule.Simple("Skeleton ESP",   "Renders skeleton overlays on player models",   Group.PLAYERS, false));
        l.add(new GuiModule.Simple("Trap ESP",       "Highlights potential player trap locations",   Group.WORLD, false));
        l.add(new GuiModule.Simple("2D ESP",         "Displays 2D player boxes through walls",       Group.PLAYERS, false));
        l.add(new GuiModule.Simple("Shield Status",  "Displays shield durability and status",        Group.PLAYERS, false));
        l.add(new GuiModule.Simple("Soul Effects",   "Spawns soul effects after killing entities",   Group.COMBAT_VISUAL, false));
        l.add(new GuiModule.Simple("Outlines",       "Renders outlines around selected entities",    Group.COMBAT_VISUAL, false));
        l.add(new GuiModule.Simple("Chams",          "Renders selected entities through walls",      Group.PLAYERS, false));
        l.add(new GuiModule.Simple("Glow",           "Adds a glowing effect to entities",            Group.COMBAT_VISUAL, false));
        l.add(new GuiModule.Simple("Friend Indicator","Visually highlights players marked as friends", Group.PLAYERS, false));
        l.add(new GuiModule.Simple("Trajectories",   "Displays projected item trajectories",         Group.COMBAT_VISUAL, true));
        l.add(new GuiModule.Simple("Hole ESP",       "Highlights nearby safe hole locations",        Group.WORLD, false));
        l.add(new GuiModule.Simple("Jump Circle",    "Draws a circle whenever you jump",             Group.COMBAT_VISUAL, false));
        l.add(new GuiModule.Simple("Arrows",         "Draws directional arrows toward entities",     Group.COMBAT_VISUAL, false));
        l.add(new GuiModule.Simple("China Hat",      "Renders a cosmetic hat above your player",     Group.COMBAT_VISUAL, false));
        l.add(new GuiModule.Simple("Pop Chams",      "Highlights players after totem pops",          Group.COMBAT_VISUAL, false));
        l.add(new GuiModule.Simple("Trails",         "Renders decorative trail behind movement",     Group.COMBAT_VISUAL, false));
        l.add(new GuiModule.Simple("Ambience",       "Customizes world time, colors, and sky",       Group.WORLD, true));
        return l;
    }
}
