package com.elthisboy.nightlights.blocks.custom;

import com.elthisboy.nightlights.compat.Mc;
import net.minecraft.world.InteractionResult;
import com.elthisboy.nightlights.blocks.Placement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Luz que se puede teñir con cualquiera de los 16 tintes de vanilla.
 *
 * El color vive en el blockstate y se aplica al dibujar multiplicando la
 * textura, que es blanca, por el color elegido. Por eso solo las luces claras
 * son teñibles: multiplicar una textura dorada daria un color sucio.
 *
 * Es una clase aparte y no un flag en NightLightBlock porque
 * createBlockStateDefinition corre desde el constructor de Block, antes de que
 * los campos de la subclase existan; no se puede decidir ahi si agregar la
 * property o no.
 */
public class DyeableNightLightBlock extends NightLightBlock {

    public static final EnumProperty<DyeColor> COLOR = EnumProperty.create("color", DyeColor.class);

    /** Sin teñir. Su textura es blanca, asi que el tinte la deja tal cual. */
    public static final DyeColor DEFAULT = DyeColor.WHITE;

    public DyeableNightLightBlock(Properties settings, int lightLevel,
                                  Map<Direction, VoxelShape> shapes, Placement placement) {
        super(settings, lightLevel, shapes, placement);
        registerDefaultState(defaultBlockState().setValue(COLOR, DEFAULT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(COLOR);
    }

    @Nullable @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState placed = super.getStateForPlacement(ctx);
        return placed == null ? null : placed.setValue(COLOR, DEFAULT);
    }

    /**
     * Click con un tinte en la mano lo aplica en vez de encender la luz.
     *
     * Va en useItemOn, que corre antes que useWithoutItem, asi que el click sin
     * item sigue prendiendo y apagando como siempre.
     */
    @Override
    public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hit) {
        return tryDye(stack, state, level, pos, player);
    }

    /**
     * Aplica el tinte que el jugador tiene en la mano, si es que trae uno.
     *
     * Esta suelto para que lo puedan usar bloques que no heredan de aca, como
     * el tubo de neon, que tiene su propia clase por las tiras del borde.
     */
    public static InteractionResult tryDye(ItemStack stack, BlockState state, Level level,
                                               BlockPos pos, Player player) {
        net.minecraft.world.item.DyeColor dyeColor = stack.get(net.minecraft.core.component.DataComponents.DYE);
        if (!(stack.getItem() instanceof DyeItem) || dyeColor == null) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (state.getValue(COLOR) == dyeColor) {
            return InteractionResult.CONSUME; // ya es de ese color
        }

        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(COLOR, dyeColor), 3);
            level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Si un bloque se puede teñir.
     *
     * Se pregunta por la property y no por la clase: asi cualquier bloque que
     * la lleve entra solo en el registro de colores, en las loot tables y en la
     * receta de teñido, sin tener que anotarlo en tres listas.
     */
    public static boolean isDyeable(Block block) {
        return block.defaultBlockState().hasProperty(COLOR);
    }

    /**
     * Todos los bloques teñibles que hay registrados.
     *
     * Recorre el registro entero, pero la comparacion es por identidad del
     * objeto Property, asi que un "color" de otro mod no entra por accidente.
     * Se llama una vez al arrancar.
     */
    public static java.util.List<Block> allDyeable() {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.stream()
                .filter(DyeableNightLightBlock::isDyeable)
                .toList();
    }

    /** El color que hay que multiplicar por la textura al dibujar el bloque. */
    public static int tintOf(BlockState state) {
        DyeColor color = state.hasProperty(COLOR) ? state.getValue(COLOR) : DEFAULT;
        return Mc.dyeColor(color);
    }

    /**
     * Igual, pero respetando que la cara pida no ser teñida.
     *
     * Las caras del panel encendido llevan tintindex propio para marcarse como
     * emissive; ahi hay que devolver blanco, o el tinte de la carcasa se les
     * subiria encima y el panel dejaria de verse limpio.
     */
    public static int tintOf(BlockState state, int tintIndex) {
        return com.elthisboy.nightlights.client.TintIndex.isDyed(tintIndex) ? tintOf(state) : -1;
    }

    /** Lo mismo para el item. */
    public static int tintOfStack(ItemStack stack, DyeColor fallback, int tintIndex) {
        return com.elthisboy.nightlights.client.TintIndex.isDyed(tintIndex)
                ? tintOfStack(stack, fallback) : -1;
    }

    /**
     * Lo mismo para el item en el inventario.
     *
     * El color viaja en el componente BLOCK_STATE, que es de vanilla: la loot
     * table lo copia al romper el bloque y BlockItem lo vuelve a aplicar al
     * colocarlo, asi que romper y poner conserva el color sin codigo extra.
     */
    public static int tintOfStack(ItemStack stack) {
        return tintOfStack(stack, DEFAULT);
    }

    /**
     * Igual, pero con el color que corresponde cuando el item todavia no fue
     * teñido.
     *
     * No todos los bloques teñibles arrancan en blanco: el Smart Switch nace
     * celeste para distinguirse del comun, y su item tiene que verse igual que
     * el bloque recien colocado.
     */
    public static int tintOfStack(ItemStack stack, DyeColor fallback) {
        var props = stack.get(net.minecraft.core.component.DataComponents.BLOCK_STATE);
        if (props != null) {
            DyeColor color = props.get(COLOR);
            if (color != null) return Mc.dyeColor(color);
        }
        return Mc.dyeColor(fallback);
    }

    /** El color con el que nace un bloque teñible, si no lo pintaron. */
    public static DyeColor defaultColorOf(Block block) {
        BlockState state = block.defaultBlockState();
        return state.hasProperty(COLOR) ? state.getValue(COLOR) : DEFAULT;
    }
}
