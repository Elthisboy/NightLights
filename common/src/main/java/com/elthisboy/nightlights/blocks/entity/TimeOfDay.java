package com.elthisboy.nightlights.blocks.entity;

/**
 * Los momentos del dia a los que el Smart Switch puede accionarse solo.
 *
 * Son los mismos que entiende {@code /time set}, con los mismos numeros, para
 * que lo que uno lee en el comando coincida con lo que ve en la pantalla.
 */
public enum TimeOfDay {

    NEVER   ("never",    -1),
    SUNRISE ("sunrise",  23000),
    NOON    ("noon",      6000),
    SUNSET  ("sunset",   12000),
    NIGHT   ("night",    13000),
    MIDNIGHT("midnight", 18000);

    private final String id;
    private final int ticks;

    TimeOfDay(String id, int ticks) {
        this.id = id;
        this.ticks = ticks;
    }

    public String id() { return id; }

    /** Momento dentro del dia, de 0 a 23999. Solo vale si no es NEVER. */
    public int ticks() { return ticks; }

    public boolean isSet() { return this != NEVER; }

    public String translationKey() {
        return "gui.nightlights.time." + id;
    }

    public TimeOfDay next() {
        TimeOfDay[] all = values();
        return all[(ordinal() + 1) % all.length];
    }

    public static TimeOfDay byId(String id) {
        for (TimeOfDay value : values()) {
            if (value.id.equals(id)) return value;
        }
        return NEVER;
    }

    public static TimeOfDay byOrdinal(int index) {
        TimeOfDay[] all = values();
        return all[Math.clamp(index, 0, all.length - 1)];
    }
}
