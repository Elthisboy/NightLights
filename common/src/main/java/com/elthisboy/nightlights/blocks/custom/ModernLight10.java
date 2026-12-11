package com.elthisboy.nightlights.blocks.custom;

import com.elthisboy.nightlights.compat.Mc;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ModernLight10 extends Block implements SimpleWaterloggedBlock, ToggleableBlock {
    public static final EnumProperty<Direction> FACING      = BlockStateProperties.FACING;
    public static final BooleanProperty   ACTIVATED   = BooleanProperty.create("activated");
    public static final BooleanProperty   WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty EAST  = BooleanProperty.create("east");
    public static final BooleanProperty WEST  = BooleanProperty.create("west");

    public ModernLight10(Properties settings) {
        super(settings.lightLevel(state -> state.getValue(ACTIVATED) ? 15 : 0));
        registerDefaultState(getStateDefinition().any()
                .setValue(FACING, Direction.UP)
                .setValue(ACTIVATED, false)
                .setValue(WATERLOGGED, false)
                .setValue(NORTH, false)
                .setValue(SOUTH, false)
                .setValue(EAST, false)
                .setValue(WEST, false)
                .setValue(DyeableNightLightBlock.COLOR, DyeableNightLightBlock.DEFAULT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, WATERLOGGED, NORTH, SOUTH, EAST, WEST,
                DyeableNightLightBlock.COLOR);
    }

    /**
     * Click con un tinte en la mano lo pinta en vez de encenderlo.
     *
     * El blockstate de este bloque es multipart, asi que sumar el color no
     * obliga a escribir una variante por tinte: el modelo se sigue eligiendo
     * por los bordes y el color lo pone el tintindex al dibujar.
     */
    @Override
    public net.minecraft.world.InteractionResult useItemOn(
            net.minecraft.world.item.ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        return DyeableNightLightBlock.tryDye(stack, state, level, pos, player);
    }

    @Override
    public void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate) {
        if (state.getValue(ACTIVATED) != activate) { // Solo cambia si el estado es diferente
            level.setBlock(pos, state.setValue(ACTIVATED, activate), 3);
        }
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        boolean waterlogged = level.getFluidState(pos).isSourceOfType(Fluids.WATER);

        return defaultBlockState()
                .setValue(FACING, ctx.getClickedFace())
                .setValue(WATERLOGGED, waterlogged)
                .setValue(NORTH, hasSolidSide(level, pos.north()))
                .setValue(SOUTH, hasSolidSide(level, pos.south()))
                .setValue(EAST, hasSolidSide(level, pos.east()))
                .setValue(WEST, hasSolidSide(level, pos.west()));
    }

    private boolean hasSolidSide(Level level, BlockPos pos) {
        return level.getBlockState(pos).isSolidRender();
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Mc.waterSource() : super.getFluidState(state);
    }

    // Tiras al ras del piso pegadas a cada borde. Coinciden con el modelo, que
    // es una sola caja [0,0,0]-[16,1,1] que el blockstate rota en Y.
    private static final VoxelShape STRIP_NORTH = Block.box(0.0, 0.0,  0.0, 16.0, 1.0,  1.0);
    private static final VoxelShape STRIP_SOUTH = Block.box(0.0, 0.0, 15.0, 16.0, 1.0, 16.0);
    private static final VoxelShape STRIP_EAST  = Block.box(15.0, 0.0, 0.0, 16.0, 1.0, 16.0);
    private static final VoxelShape STRIP_WEST  = Block.box(0.0, 0.0,  0.0,  1.0, 1.0, 16.0);

    /** Sin vecinos solidos el blockstate dibuja las cuatro tiras, asi que el hitbox es el marco. */
    private static final VoxelShape STRIP_ALL =
            Shapes.or(STRIP_NORTH, STRIP_SOUTH, STRIP_EAST, STRIP_WEST);

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = Shapes.empty();

        if (state.getValue(NORTH)) shape = Shapes.or(shape, STRIP_NORTH);
        if (state.getValue(SOUTH)) shape = Shapes.or(shape, STRIP_SOUTH);
        if (state.getValue(EAST))  shape = Shapes.or(shape, STRIP_EAST);
        if (state.getValue(WEST))  shape = Shapes.or(shape, STRIP_WEST);

        return shape.isEmpty() ? STRIP_ALL : shape;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // Con el cable en la mano el click es para cablear, no para accionar:
        // dejarlo pasar hace que lo atienda el item.
        if (com.elthisboy.nightlights.items.custom.Cable.isHolding(player)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            BlockState newState = state.cycle(ACTIVATED);
            level.setBlock(pos, newState, 3);
        }
        return InteractionResult.SUCCESS;
    }
}
