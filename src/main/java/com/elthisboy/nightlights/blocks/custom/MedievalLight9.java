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
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.jetbrains.annotations.Nullable;

public class MedievalLight9 extends Block implements Waterloggable, ToggleableBlock {
    public static final DirectionProperty FACING = Properties.FACING;
    public static final BooleanProperty ACTIVATED = BooleanProperty.of("activated");
    public static final MapCodec<ModernLight0> CODEC = createCodec(ModernLight0::new);
    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;


    private static final VoxelShape SHAPE_UP = Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);
    private static final VoxelShape SHAPE_DOWN = Block.createCuboidShape(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);

    private static final VoxelShape SHAPE_NORTH = Block.createCuboidShape(3.0, 3.0, 0.0, 13.0, 13.0, 16.0);
    private static final VoxelShape SHAPE_SOUTH = Block.createCuboidShape(3.0, 3.0, 0.0, 13.0, 13.0, 16.0);


    private static final VoxelShape SHAPE_WEST = Block.createCuboidShape(3.0, 3.0, 0.0, 13.0, 13.0, 16.0);
    private static final VoxelShape SHAPE_EAST = Block.createCuboidShape(3.0, 3.0, 0.0, 13.0, 13.0, 16.0);


    public MedievalLight9(Settings settings) {
        super(settings.luminance(state -> state.get(ACTIVATED) ? 14 : 0)); // Cambia la luz según el estado
        setDefaultState(getStateManager().getDefaultState()
                .with(FACING, Direction.UP)
                .with(ACTIVATED, false)); // Estado inicial apagado
    }


    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVATED, WATERLOGGED);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        Direction side = ctx.getSide();
        return this.getDefaultState()
                .with(FACING, side) // Mantiene la dirección según la cara donde se coloca
                .with(WATERLOGGED, ctx.getWorld().getFluidState(ctx.getBlockPos()).isOf(Fluids.WATER)); // Maneja el agua
    }


    @Override
    public FluidState getFluidState(BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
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
            // Verifica si el jugador tiene un Flint and Steel en la mano
            if (player.getMainHandStack().isOf(Items.FLINT_AND_STEEL)) {
                BlockState newState = state.cycle(ACTIVATED);  // Cambia el estado de "ACTIVATED"
                world.setBlockState(pos, newState, 3);  // Actualiza el bloque en el mundo

                // Si se activa, se reproduce un sonido de fuego
                if (newState.get(ACTIVATED)) {
                    world.playSound(null, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE,
                            SoundCategory.BLOCKS, 1.0F, 1.0F);
                }

                return ActionResult.SUCCESS;
            }
        } else {
            // Si está activado, genera partículas
            if (state.get(ACTIVATED)) {
                spawnFlameParticles(world, pos, state);
            }
        }
        return ActionResult.PASS; // No hace nada si el jugador no tiene Flint and Steel
    }
    private void spawnFlameParticles(World world, BlockPos pos, BlockState state) {
        Direction facing = state.get(FACING);

        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.75;
        double z = pos.getZ() + 0.5;

        switch (facing) {
            case NORTH:
                world.addParticle(ParticleTypes.FLAME, x , y + 0.2, z - 0.115 , 0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.4, y + 0.2, z + 0.2, 0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x - 0.4, y + 0.2, z + 0.2, 0, 0.005, 0);
                break;
            case SOUTH:
                world.addParticle(ParticleTypes.FLAME, x , y + 0.2, z + 0.115 , 0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.4, y + 0.2, z - 0.2, 0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x - 0.4, y + 0.2, z - 0.2, 0, 0.005, 0);
                break;

            case EAST:
                world.addParticle(ParticleTypes.FLAME, x + 0.115 , y + 0.2, z, 0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x - 0.2, y + 0.2, z + 0.4, 0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x - 0.2, y + 0.2, z - 0.4, 0, 0.005, 0);
                break;

            case WEST: //falta este no más! DEBO COPIAR EL DE ARRIBA!!!!!!!!!!
                world.addParticle(ParticleTypes.FLAME, x - 0.115 , y + 0.2, z, 0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.2, y + 0.2, z + 0.4, 0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x + 0.2, y + 0.2, z - 0.4, 0, 0.005, 0);
                break;

            case UP:
                world.addParticle(ParticleTypes.FLAME, x + 0.4, y + 0.5 , z, 0, 0.006, 0);
                world.addParticle(ParticleTypes.FLAME, x - 0.4, y + 0.5, z, 0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x, y + 0.5 , z + 0.4, 0, 0.002, 0);
                world.addParticle(ParticleTypes.FLAME, x, y + 0.5 , z - 0.4, 0, 0.003, 0);

                break;
            case DOWN:
                world.addParticle(ParticleTypes.FLAME, x + 0.4, y + 0.1 , z, 0, 0.004, 0);
                world.addParticle(ParticleTypes.FLAME, x - 0.4, y + 0.1, z, 0, 0.002, 0);
                world.addParticle(ParticleTypes.FLAME, x, y + 0.1 , z + 0.4, 0, 0.006, 0);
                world.addParticle(ParticleTypes.FLAME, x, y + 0.1 , z - 0.4, 0, 0.003, 0);

                break;
        }
    }
    // Para hacer que las partículas aparezcan constantemente si está activado:
    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (state.get(ACTIVATED)) {
            spawnFlameParticles(world, pos, state);
        }
    }

    @Override
    public void toggleState(World world, BlockPos pos, BlockState state, boolean activate) {
        if (state.get(ACTIVATED) != activate) { // Solo cambia si el estado es diferente
            world.setBlockState(pos, state.with(ACTIVATED, activate), 3);
        }
    }
    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        if (state.get(WATERLOGGED)) {
            // For 1.17 and below:
            // world.getFluidTickScheduler().schedule(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
            // For versions since 1.18 below 1.21.2:
            world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }

        return super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public MapCodec<? extends Block> getCodec() {
        return CODEC;
    }


}
