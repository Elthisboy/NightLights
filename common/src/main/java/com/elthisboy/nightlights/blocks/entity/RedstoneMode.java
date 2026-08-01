package com.elthisboy.nightlights.blocks.entity;

/** Como reacciona un Wall Switch a una senal de redstone. */
public enum RedstoneMode {

    /** Con senal enciende, sin senal apaga. Es el comportamiento de siempre. */
    FOLLOW("follow"),

    /** Al reves: con senal apaga. Util para luces que se apagan al abrir una puerta. */
    INVERT("invert"),

    /** No hace caso al redstone; solo responde al click. */
    IGNORE("ignore");

    private final String id;

    RedstoneMode(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    /** Clave de traduccion del nombre visible. */
    public String translationKey() {
        return "gui.nightlights.wall_switch.redstone." + id;
    }

    public RedstoneMode next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public static RedstoneMode byId(String id) {
        for (RedstoneMode mode : values()) {
            if (mode.id.equals(id)) return mode;
        }
        return FOLLOW;
    }

    /** Traduce la senal cruda al estado que deberian tomar las luces. */
    public boolean apply(boolean powered, boolean current) {
        return switch (this) {
            case FOLLOW -> powered;
            case INVERT -> !powered;
            case IGNORE -> current;
        };
    }
}
