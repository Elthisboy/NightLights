package com.elthisboy.nightlights.client;

/**
 * Que significa el tintindex de cada cara en los modelos del mod.
 *
 * El tintindex es de vanilla y sobrevive al horneado del modelo, asi que es el
 * unico canal por cara que sigue existiendo cuando llega el momento de dibujar.
 * Por eso se lo usa para dos cosas a la vez: decir que se tiñe y decir que
 * brilla.
 *
 * NeoForge no necesita esto para el brillo, porque lee neoforge_data del propio
 * JSON. Fabric no tiene equivalente, y de aca saca la informacion.
 */
public final class TintIndex {

    private TintIndex() {}

    /** La carcasa: toma el color del tinte. */
    public static final int DYED = 0;

    /** El panel encendido: se dibuja a brillo pleno y sin teñir. */
    public static final int EMISSIVE = 1;

    /** Un tubo de neon: es la luz entera, asi que se tiñe y brilla. */
    public static final int DYED_EMISSIVE = 2;

    public static boolean isEmissive(int tintIndex) {
        return tintIndex == EMISSIVE || tintIndex == DYED_EMISSIVE;
    }

    public static boolean isDyed(int tintIndex) {
        return tintIndex == DYED || tintIndex == DYED_EMISSIVE;
    }
}
