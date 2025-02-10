package com.elthisboy.nightlights.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class ModernLight1 extends Block {
    public static final DirectionProperty FACING = net.minecraft.state.property.Properties.FACING;
    public static final BooleanProperty ACTIVATED = BooleanProperty.of("activated");
    public static final MapCodec<ModernLight1> CODEC = createCodec(ModernLight1::new);

    private static final VoxelShape SHAPE_UP = Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 5.0, 13.0);
    private static final VoxelShape SHAPE_DOWN = Block.createCuboidShape(3.0, 11.0, 3.0, 13.0, 16.0, 13.0);
    private static final VoxelShape SHAPE_NORTH = Block.createCuboidShape(3.0, 5.0, 13.0, 13.0, 11.0, 18.0);
    private static final VoxelShape SHAPE_SOUTH = Block.createCuboidShape(3.0, 5.0, -2.0, 13.0, 11.0, 3.0);
    private static final VoxelShape SHAPE_WEST = Block.createCuboidShape(13.0, 5.0, 3.0, 18.0, 11.0, 13.0);
    private static final VoxelShape SHAPE_EAST = Block.createCuboidShape(-2.0, 5.0, 3.0, 3.0, 11.0, 13.0);



    public ModernLight1(Settings settings) {
        super(settings.luminance(state -> state.get(ACTIVATED) ? 15 : 0)); // Cambia la luz según el estado
        setDefaultState(getStateManager().getDefaultState()
                .with(FACING, Direction.UP)
                .with(ACTIVATED, false)); // Estado inicial apagado
    }


    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        Direction side = ctx.getSide();
        return this.getDefaultState().with(FACING, side);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return switch (state.get(FACING)) {
            case DOWN -> SHAPE_DOWN;
            case NORTH -> SHAPE_NORTH;
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            case EAST -> SHAPE_EAST;
            default -> SHAPE_UP;
        };
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient()) {
            BlockState newState = state.cycle(ACTIVATED);  // Cambia el estado de "ACTIVATED"
            world.setBlockState(pos, newState, 3);  // Actualiza el bloque en el mundo
        }
        return ActionResult.SUCCESS;
    }



    @Override
    public MapCodec<? extends Block> getCodec() {
        return CODEC;
    }


}
