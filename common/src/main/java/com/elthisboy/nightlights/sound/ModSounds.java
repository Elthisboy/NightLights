package com.elthisboy.nightlights.sound;

import net.minecraft.sounds.SoundEvent;

/**
 * Los sonidos propios del mod.
 *
 * Los campos los completa cada loader al registrar, igual que los serializers
 * de receta: common no conoce ni Registry de Fabric ni DeferredRegister de
 * NeoForge, pero si necesita el SoundEvent para reproducirlo.
 *
 * Apagar una luz usa el mismo sonido que encenderla, con el tono mas alto: es
 * un solo archivo y suena como el mismo aparato haciendo el gesto contrario.
 */
public final class ModSounds {

    private ModSounds() {}

    /** Ids tal como aparecen en sounds.json. */
    public static final String LIGHT_ON  = "light_on";
    public static final String SWITCH_ON = "switch_on";
    public static final String SWITCH_OFF = "switch_off";

    public static SoundEvent lightOn;
    public static SoundEvent switchOn;
    public static SoundEvent switchOff;

    /** Tono del click de una luz: mas agudo al apagar. */
    public static float lightPitch(boolean on) {
        return on ? 1.0F : 1.35F;
    }
}
