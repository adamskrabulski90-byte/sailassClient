package pl.bclient.gui;

/** Kontrakt miedzy GUI a prawdziwymi modulami klienta. Podepnij swoje klasy modulow pod ten interfejs. */
public interface GuiModule {
    enum Group { PLAYERS, WORLD, COMBAT_VISUAL }

    String name();
    String description();
    Group group();
    boolean isEnabled();
    void setEnabled(boolean enabled);

    /** Prawy przycisk myszy na karcie - otworz panel ustawien modulu. */
    default void openSettings() {}

    /** Prosta implementacja pamietajaca stan w polu - do czasu podpiecia prawdziwych modulow. */
    final class Simple implements GuiModule {
        private final String name, desc; private final Group group; private boolean on;
        public Simple(String name, String desc, Group group, boolean on) {
            this.name = name; this.desc = desc; this.group = group; this.on = on;
        }
        public String name() { return name; }
        public String description() { return desc; }
        public Group group() { return group; }
        public boolean isEnabled() { return on; }
        public void setEnabled(boolean e) { on = e; }
    }
}
