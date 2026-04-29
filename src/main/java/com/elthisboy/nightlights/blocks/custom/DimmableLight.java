package com.elthisboy.nightlights.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.Waterloggable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.jetbrains.annotations.Nullable;

/**
 * Luz con 4 niveles de intensidad: 0 (apagado), 5, 10, 15.
 * Click: sube un nivel. Shift+Click: apaga directamente.
 */
public class DimmableLight extends Block implements Waterloggable, ToggleableBlock {
    public static final MapCodec<DimmableLight> CODEC = createCodec(DimmableLight::new);

    public static final DirectionProperty FACING    = Properties.FACING;
    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;
    // 0 = apagado, 1 = tenue (5), 2 = medio (10), 3 = máximo (15)
    public static final IntProperty LIGHT_LEVEL = IntProperty.of("light_level", 0, 3);

    private static final VoxelShape SHAPE_UP    = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0,  3.0, 15.0);
    private static final VoxelShape SHAPE_DOWN  = Block.createCuboidShape(1.0,13.0, 1.0, 15.0, 16.0, 15.0);
    private static final VoxelShape SHAPE_NORTH = Block.createCuboidShape(1.0, 1.0,13.0, 15.0, 15.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.createCuboidShape(1.0, 1.0, 0.0, 15.0, 15.0,  3.0);
    private static final VoxelShape SHAPE_WEST  = Block.createCuboidShape(13.0,1.0, 1.0, 16.0, 15.0, 15.0);
    private static final VoxelShape SHAPE_EAST  = Block.createCuboidShape(0.0, 1.0, 1.0,  3.0, 15.0, 15.0);

    public DimmableLight(Settings settings) {
        super(settings.luminance(state -> switch (state.get(LIGHT_LEVEL)) {
            case 1 -> 5; case 2 -> 10; case 3 -> 15; default -> 0;
        }));
        setDefaultState(getStateManager().getDefaultState()
                .with(FACING, Direction.UP)
                .with(LIGHT_LEVEL, 0)
                .with(WATERLOGGED, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIGHT_LEVEL, WATERLOGGED);
    }

    @Nullable @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return getDefaultState()
                .with(FACING, ctx.getSide())
                .with(WATERLOGGED, ctx.getWorld().getFluidState(ctx.getBlockPos()).isOf(Fluids.WATER));
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return switch (state.get(FACING)) {
            case DOWN  -> SHAPE_DOWN;  case NORTH -> SHAPE_NORTH; case SOUTH -> SHAPE_SOUTH;
            case WEST  -> SHAPE_WEST;  case EAST  -> SHAPE_EAST;  default    -> SHAPE_UP;
        };
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient()) {
            if (player.isSneaking()) {
                // Shift+click: apagar
                world.setBlockState(pos, state.with(LIGHT_LEVEL, 0), 3);
                player.sendMessage(Text.translatable("block.nightlights.dimmable_light.off"), true);
            } else {
                // Click: subir nivel (cicla 0→1→2→3→0)
                int next = (state.get(LIGHT_LEVEL) + 1) % 4;
                world.setBlockState(pos, state.with(LIGHT_LEVEL, next), 3);
                String[] keys = {
                    "block.nightlights.dimmable_light.level_0",
                    "block.nightlights.dimmable_light.level_1",
                    "block.nightlights.dimmable_light.level_2",
                    "block.nightlights.dimmable_light.level_3"
                };
                player.sendMessage(Text.translatable(keys[next]), true);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void toggleState(World world, BlockPos pos, BlockState state, boolean activate) {
        int newLevel = activate ? 3 : 0;
        if (state.get(LIGHT_LEVEL) == 0 != !activate) {
            world.setBlockState(pos, state.with(LIGHT_LEVEL, newLevel), 3);
        }
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
                                                WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (state.get(WATERLOGGED)) {
            world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }
        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override public MapCodec<? extends Block> getCodec() { return CODEC; }
}
