package com.elthisboy.nightlights.blocks;

import com.elthisboy.nightlights.blocks.custom.CandleLightBlock;
import com.elthisboy.nightlights.blocks.custom.DyeableNightLightBlock;
import com.elthisboy.nightlights.blocks.custom.NightLightBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;


/**
 * Todas las luces del mod en un solo lugar.
 *
 * Agregar una luz nueva es agregar una linea aca: de esta tabla salen el
 * registro en los dos loaders, el orden de la pestana del creativo y, mas
 * adelante, los blockstates, modelos, recetas y loot tables por datagen.
 *
 * El orden de las constantes es el orden en que aparecen en el creativo.
 *
 * Los bloques con logica propia (WallSwitch, DimmableLight, EmergencyLight,
 * LightSensor, LightSource, WoodenLamp, ModernLight10) no estan aca: tienen su
 * propia clase porque hacen algo mas que iluminar.
 */
public enum LightCatalog {

    // ── Modern: variante clara ────────────────────────────────────────────────
    MODERN_LIGHT_0     ("modern_light_0",      Family.MODERN,      14, LightShapes.SMALL_DOME),
    MODERN_LIGHT_1     ("modern_light_1",      Family.MODERN,      14, LightShapes.FLAT_PANEL),
    MODERN_LIGHT_2     ("modern_light_2",      Family.MODERN,      15, LightShapes.WIDE_BAR),
    MODERN_LIGHT_3     ("modern_light_3",      Family.MODERN,      15, LightShapes.LONG_BAR),
    MODERN_LIGHT_4     ("modern_light_4",      Family.MODERN,      15, LightShapes.BIG_PANEL),
    MODERN_LIGHT_5     ("modern_light_5",      Family.MODERN,      15, LightShapes.FULL_BAR),
    MODERN_LIGHT_6     ("modern_light_6",      Family.MODERN,      14, LightShapes.SMALL_DOME),
    MODERN_LIGHT_7     ("modern_light_7",      Family.MODERN,      14, LightShapes.PILLAR),
    MODERN_LIGHT_8     ("modern_light_8",      Family.MODERN,      14, LightShapes.SMALL_DOME),
    MODERN_LIGHT_9     ("modern_light_9",      Family.MODERN,      15, LightShapes.BIG_PANEL),
    MODERN_LIGHT_11    ("modern_light_11",     Family.MODERN,      14, LightShapes.LED_STRIP),
    MODERN_LIGHT_12    ("modern_light_12",     Family.MODERN,      15, LightShapes.SPOTLIGHT),
    MODERN_LIGHT_13    ("modern_light_13",     Family.MODERN,      15, LightShapes.RING),

    // ── Modern: variante oscura ───────────────────────────────────────────────
    MODERN_LIGHT_0_DARK("modern_light_0_dark", Family.MODERN_DARK, 14, LightShapes.SMALL_DOME),
    MODERN_LIGHT_1_DARK("modern_light_1_dark", Family.MODERN_DARK, 14, LightShapes.FLAT_PANEL),
    MODERN_LIGHT_2_DARK("modern_light_2_dark", Family.MODERN_DARK, 15, LightShapes.WIDE_BAR),
    MODERN_LIGHT_3_DARK("modern_light_3_dark", Family.MODERN_DARK, 15, LightShapes.LONG_BAR),
    MODERN_LIGHT_4_DARK("modern_light_4_dark", Family.MODERN_DARK, 15, LightShapes.BIG_PANEL),
    MODERN_LIGHT_5_DARK("modern_light_5_dark", Family.MODERN_DARK, 15, LightShapes.FULL_BAR),
    MODERN_LIGHT_6_DARK("modern_light_6_dark", Family.MODERN_DARK, 14, LightShapes.SMALL_DOME),
    MODERN_LIGHT_8_DARK("modern_light_8_dark", Family.MODERN_DARK, 14, LightShapes.SMALL_DOME),
    MODERN_LIGHT_9_DARK("modern_light_9_dark", Family.MODERN_DARK, 15, LightShapes.BIG_PANEL),
    MODERN_LIGHT_11_DARK("modern_light_11_dark", Family.MODERN_DARK, 14, LightShapes.LED_STRIP),
    MODERN_LIGHT_12_DARK("modern_light_12_dark", Family.MODERN_DARK, 15, LightShapes.SPOTLIGHT),
    MODERN_LIGHT_13_DARK("modern_light_13_dark", Family.MODERN_DARK, 15, LightShapes.RING),

    // ── Medieval electricas ───────────────────────────────────────────────────
    MEDIEVAL_LIGHT_1   ("medieval_light_1",    Family.MEDIEVAL,    14, LightShapes.LANTERN),
    MEDIEVAL_LIGHT_2   ("medieval_light_2",    Family.MEDIEVAL,    14, LightShapes.LANTERN),
    MEDIEVAL_LIGHT_3   ("medieval_light_3",    Family.MEDIEVAL,    14, LightShapes.BOX_LANTERN),
    MEDIEVAL_LIGHT_4   ("medieval_light_4",    Family.MEDIEVAL,    14, LightShapes.TALL_LANTERN),

    // ── Medieval de fuego ─────────────────────────────────────────────────────
    // Los pares 5/6, 7/8, 9/10 y 11/12 comparten forma y llamas: cambia solo la
    // textura, que viene del blockstate JSON.
    MEDIEVAL_LIGHT_5   ("medieval_light_5",  14, LightShapes.FULL_BLOCK, Placement.HORIZONTAL,   FlamePattern.CANDELABRA_3),
    MEDIEVAL_LIGHT_6   ("medieval_light_6",  14, LightShapes.FULL_BLOCK, Placement.HORIZONTAL,   FlamePattern.CANDELABRA_3),
    MEDIEVAL_LIGHT_7   ("medieval_light_7",  14, LightShapes.LOW_TABLE,  Placement.HORIZONTAL,   FlamePattern.SINGLE_CANDLE),
    MEDIEVAL_LIGHT_8   ("medieval_light_8",  14, LightShapes.LOW_TABLE,  Placement.HORIZONTAL,   FlamePattern.SINGLE_CANDLE),
    MEDIEVAL_LIGHT_9   ("medieval_light_9",  14, LightShapes.LANTERN,    Placement.CLICKED_FACE, FlamePattern.CHANDELIER),
    MEDIEVAL_LIGHT_10  ("medieval_light_10", 14, LightShapes.LANTERN,    Placement.CLICKED_FACE, FlamePattern.CHANDELIER),
    MEDIEVAL_LIGHT_11  ("medieval_light_11", 14, LightShapes.FULL_BLOCK, Placement.HORIZONTAL,   FlamePattern.TALL_QUAD),
    MEDIEVAL_LIGHT_12  ("medieval_light_12", 14, LightShapes.FULL_BLOCK, Placement.HORIZONTAL,   FlamePattern.TALL_QUAD);

    /** Para tags y para ordenar la pestana del creativo. */
    public enum Family { MODERN, MODERN_DARK, MEDIEVAL, MEDIEVAL_FIRE }

    /**
     * Si el blockstate de la luz se puede generar o hay que escribirlo a mano.
     *
     * Las 22 luces FACE_MOUNTED comparten exactamente la misma tabla de
     * rotaciones (UP sin rotar, DOWN x180, NORTH x90, SOUTH x270, WEST x90+y270,
     * EAST x90+y90) y el mismo par de modelos off/on, asi que salen por datagen.
     *
     * Las HANDWRITTEN no siguen esa regla: unas usan modelos distintos por cara
     * (floor/roof/wall), otras solo tienen modelo encendido y otras solo cubren
     * las cuatro caras horizontales. Mientras el arte sea asi, el JSON a mano es
     * mas claro que codificar la excepcion en Java.
     */
    public enum ModelStyle { FACE_MOUNTED, FACE_MOUNTED_DARK, HORIZONTAL, HANDWRITTEN }

    private final String id;
    private final Family family;
    private final int lightLevel;
    private final Map<Direction, VoxelShape> shapes;
    private final Placement placement;
    private final FlamePattern flames; // null = luz electrica

    private Supplier<Block> binding;

    /** Luz electrica: se pega a la cara donde hiciste click. */
    LightCatalog(String id, Family family, int lightLevel, Map<Direction, VoxelShape> shapes) {
        this(id, family, lightLevel, shapes, Placement.CLICKED_FACE, null);
    }

    /** Luz de fuego. */
    LightCatalog(String id, int lightLevel, Map<Direction, VoxelShape> shapes,
                 Placement placement, FlamePattern flames) {
        this(id, Family.MEDIEVAL_FIRE, lightLevel, shapes, placement, flames);
    }

    LightCatalog(String id, Family family, int lightLevel, Map<Direction, VoxelShape> shapes,
                 Placement placement, FlamePattern flames) {
        this.id = id;
        this.family = family;
        this.lightLevel = lightLevel;
        this.shapes = shapes;
        this.placement = placement;
        this.flames = flames;
    }

    public String id()        { return id; }
    public Family family()    { return family; }
    public int lightLevel()   { return lightLevel; }
    public boolean isCandle() { return flames != null; }

    /** Lineas de descripcion del item, segun sea luz electrica o de fuego. */
    public java.util.List<net.minecraft.network.chat.Component> lore() {
        var lines = isCandle()
                ? com.elthisboy.nightlights.items.Lore.candleLight(lightLevel)
                : com.elthisboy.nightlights.items.Lore.electricLight(lightLevel);
        if (isDyeable()) {
            lines.add(com.elthisboy.nightlights.items.Lore.line("dyeable"));
            lines.add(com.elthisboy.nightlights.items.Lore.line("dyeable_craft"));
        }
        return lines;
    }

    /** Como se arma el blockstate. Ver {@link ModelStyle}. */
    public ModelStyle modelStyle() {
        return switch (this) {
            // Velas de piso: cuatro caras horizontales rotadas en Y
            case MEDIEVAL_LIGHT_5, MEDIEVAL_LIGHT_6, MEDIEVAL_LIGHT_7,
                 MEDIEVAL_LIGHT_8, MEDIEVAL_LIGHT_11, MEDIEVAL_LIGHT_12 -> ModelStyle.HORIZONTAL;
            // 1, 9 y 10 usan un modelo distinto por cara (floor/roof/wall);
            // 4 tiene blockstate escrito a mano (on/off) que cubre las seis caras
            case MEDIEVAL_LIGHT_1, MEDIEVAL_LIGHT_4,
                 MEDIEVAL_LIGHT_9, MEDIEVAL_LIGHT_10 -> ModelStyle.HANDWRITTEN;
            default -> switch (family) {
                case MODERN      -> ModelStyle.FACE_MOUNTED;
                case MODERN_DARK -> ModelStyle.FACE_MOUNTED_DARK;
                case MEDIEVAL    -> ModelStyle.FACE_MOUNTED; // 2 y 3
                default          -> ModelStyle.HANDWRITTEN;
            };
        };
    }

    /**
     * Nombre del modelo apagado / encendido.
     *
     * Dos excepciones a la convencion {@code <id>_off} / {@code <id>_on}:
     *
     * - Las variantes oscuras se registran como {@code modern_light_0_dark}
     *   pero sus modelos son {@code modern_light_0_off_dark}, con el sufijo
     *   al final.
     * - Las velas 5 a 8 usan el mismo modelo en los dos estados: la llama es
     *   una particula que solo sale encendida. 11 y 12 tienen {@code <id>_off}
     *   (mismo modelo sin brillo) y su modelo encendido se llama {@code <id>}.
     */
    public String model(boolean lit) {
        return switch (this) {
            case MEDIEVAL_LIGHT_5, MEDIEVAL_LIGHT_6,
                 MEDIEVAL_LIGHT_7, MEDIEVAL_LIGHT_8   -> id + "_on";
            case MEDIEVAL_LIGHT_11, MEDIEVAL_LIGHT_12 -> lit ? id : id + "_off";
            default -> modelStyle() == ModelStyle.FACE_MOUNTED_DARK
                    ? id.replace("_dark", "") + (lit ? "_on" : "_off") + "_dark"
                    : id + (lit ? "_on" : "_off");
        };
    }

    /**
     * Nombre en ingles, para el datagen del lang.
     *
     * Se deriva de la familia y del numero, no del id: la variante oscura se
     * registra como {@code modern_light_0_dark} pero se muestra como
     * "Modern Light Dark 0".
     */
    public String displayName() {
        String number = id.replaceAll("^(modern|medieval)_light_", "").replace("_dark", "");
        return switch (family) {
            case MODERN                 -> "Modern Light " + number;
            case MODERN_DARK            -> "Modern Light Dark " + number;
            case MEDIEVAL, MEDIEVAL_FIRE -> "Medieval Light " + number;
        };
    }

    /**
     * Se puede teñir con los 16 tintes de vanilla.
     *
     * Solo la familia Modern: su textura es blanca, asi que multiplicarla por
     * el tinte da un color limpio. Las medievales son doradas o de hierro y el
     * resultado seria un color sucio.
     */
    public boolean isDyeable() {
        return family == Family.MODERN;
    }

    /** Crea la instancia del bloque. Cada loader la registra a su manera. */
    public Block create() {
        BlockBehaviour.Properties props = com.elthisboy.nightlights.registry.Keys.block(id)
                .strength(0.75F, 0.75F)
                .noOcclusion();
        if (flames != null) {
            return new CandleLightBlock(props, lightLevel, shapes, placement, flames);
        }
        return isDyeable()
                ? new DyeableNightLightBlock(props, lightLevel, shapes, placement)
                : new NightLightBlock(props, lightLevel, shapes, placement);
    }

    /**
     * El loader deja aca como llegar al bloque ya registrado. En Fabric es el
     * bloque directo; en NeoForge el DeferredBlock, que recien resuelve despues
     * del registro.
     */
    public void bind(Supplier<Block> supplier) {
        this.binding = supplier;
    }

    public Block block() {
        return Objects.requireNonNull(binding, () -> "Luz sin registrar: " + id).get();
    }
}
