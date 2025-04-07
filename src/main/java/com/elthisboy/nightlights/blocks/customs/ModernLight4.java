package com.elthisboy.nightlights.blocks.customs;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ModernLight4 extends Block implements SimpleWaterloggedBlock, ToggleableBlock{
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING = BlockStateProperties.FACING;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty ACTIVATED = net.minecraft.world.level.block.state.properties.BooleanProperty.create("activated");
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final MapCodec<ModernLight3> CODEC = simpleCodec(ModernLight3::new);


    private static final VoxelShape SHAPE_UP =   Block.box(1.0, 0.0, 1.0, 15.0, 3.0, 15.0); //el suelo
    private static final VoxelShape SHAPE_DOWN = Block.box(1.0, 13.0, 1.0, 15.0, 16.0, 15.0); //el techo
    private static final VoxelShape SHAPE_SOUTH = Block.box(1.0, 1.0, 0.0, 15.0, 15.0, 3.0);//pared mirando al norte
    private static final VoxelShape SHAPE_WEST =Block.box(13.0, 1.0, 1.0, 16.0, 15.0, 15.0); //pared mirando al este
    private static final VoxelShape SHAPE_EAST =Block.box(0.0, 1.0, 1.0, 3.0, 15.0, 15.0); //pared mirando al oeste
    private static final VoxelShape SHAPE_NORTH = Block.box(1.0, 1.0, 13.0, 15.0, 15.0, 16.0); //pared mirando al sur


    public ModernLight4(Properties properties) {
        super(properties
                .lightLevel(state -> state.getValue(ACTIVATED) ? 15 : 0) // Ajusta la luz según el estado
        );
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.UP)
                .setValue(ACTIVATED, false)
                .setValue(WATERLOGGED, false)); // Asegura el estado inicial
    }
        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, ACTIVATED, WATERLOGGED);
        }

        @Nullable
        @Override
        public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            return this.defaultBlockState()
                    .setValue(FACING, ctx.getClickedFace())
                    .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).isSourceOfType(Fluids.WATER));
        }

        @Override
        public FluidState getFluidState(BlockState state) {
            return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
        }

        @Override
        public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
            return switch (state.getValue(FACING)) {
                case DOWN -> SHAPE_DOWN;
                case NORTH -> SHAPE_NORTH;
                case SOUTH -> SHAPE_SOUTH;
                case WEST -> SHAPE_WEST;
                case EAST -> SHAPE_EAST;
                default -> SHAPE_UP;
            };
        }

        @Override
        public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
            if (!level.isClientSide) { // Solo ejecuta en el servidor
                BlockState newState = state.cycle(ACTIVATED);
                level.setBlock(pos, newState, 3);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        public void toggleState(ServerLevel level, BlockPos pos, BlockState state, boolean activate) {
            if (state.getValue(ACTIVATED) != activate) { // Solo cambia si el estado es diferente
                level.setBlock(pos, state.setValue(ACTIVATED, activate), 3);
            }
        }

        @Override
        public MapCodec<? extends Block> codec() {
            return CODEC;
        }
    }