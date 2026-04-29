package com.elthisboy.nightlights.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.Waterloggable;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.server.world.ServerWorld;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Luz de emergencia que se activa automáticamente cuando hay mobs hostiles
 * dentro de un radio de 16 bloques. Se puede desactivar el modo automático
 * con shift+click para usarla como luz normal.
 */
public class EmergencyLight extends Block implements Waterloggable, ToggleableBlock {
    public static final MapCodec<EmergencyLight> CODEC = createCodec(EmergencyLight::new);

    public static final DirectionProperty FACING    = Properties.FACING;
    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;
    public static final BooleanProperty ACTIVATED   = BooleanProperty.of("activated");
    // Si AUTO=true, detecta mobs automáticamente. Si AUTO=false, funciona como luz normal.
    public static final BooleanProperty AUTO        = BooleanProperty.of("auto");

    private static final int DETECTION_RADIUS = 16;

    private static final VoxelShape SHAPE_UP    = Block.createCuboidShape(3.0, 0.0, 3.0, 13.0,  4.0, 13.0);
    private static final VoxelShape SHAPE_DOWN  = Block.createCuboidShape(3.0,12.0, 3.0, 13.0, 16.0, 13.0);
    private static final VoxelShape SHAPE_NORTH = Block.createCuboidShape(3.0, 3.0,12.0, 13.0, 13.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.createCuboidShape(3.0, 3.0, 0.0, 13.0, 13.0,  4.0);
    private static final VoxelShape SHAPE_WEST  = Block.createCuboidShape(12.0,3.0, 3.0, 16.0, 13.0, 13.0);
    private static final VoxelShape SHAPE_EAST  = Block.createCuboidShape(0.0, 3.0, 3.0,  4.0, 13.0, 13.0);

    public EmergencyLight(Settings settings) {
        super(settings.luminance(state -> state.get(ACTIVATED) ? 15 : 0));
        setDefaultState(getStateManager().getDefaultState()
                .with(FACING, Direction.UP)
                .with(ACTIVATED, false)
                .with(AUTO, true)
                .with(WATERLOGGED, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, AUTO, WATERLOGGED);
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
                // Shift+click: alternar modo automático / manual
                boolean newAuto = !state.get(AUTO);
                world.setBlockState(pos, state.with(AUTO, newAuto), 3);
                player.sendMessage(
                    Text.translatable(newAuto ? "block.nightlights.emergency_light.mode_auto" : "block.nightlights.emergency_light.mode_manual"), true
                );
            } else if (!state.get(AUTO)) {
                // Click en modo manual: toggle normal
                world.setBlockState(pos, state.cycle(ACTIVATED), 3);
            }
        }
        return ActionResult.SUCCESS;
    }

    // Deteccion de mobs — usa randomTick (servidor, requiere hasRandomTicks=true)
    @Override
    protected void randomTick(BlockState state, ServerWorld world, BlockPos pos, net.minecraft.util.math.random.Random random) {
        if (state.get(AUTO)) {
            Box box = new Box(pos).expand(DETECTION_RADIUS);
            List<HostileEntity> hostiles = world.getEntitiesByClass(HostileEntity.class, box, e -> true);
            boolean shouldBeActive = !hostiles.isEmpty();
            if (shouldBeActive != state.get(ACTIVATED)) {
                world.setBlockState(pos, state.with(ACTIVATED, shouldBeActive), 3);
            }
        }
    }

    @Override
    public boolean hasRandomTicks(BlockState state) {
        return state.get(AUTO);
    }

    @Override
    public void toggleState(World world, BlockPos pos, BlockState state, boolean activate) {
        if (state.get(ACTIVATED) != activate) {
            world.setBlockState(pos, state.with(ACTIVATED, activate), 3);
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
