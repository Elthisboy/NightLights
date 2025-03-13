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

public class MedievalLight11 extends Block implements Waterloggable {
    public static final DirectionProperty FACING = Properties.FACING;
    public static final BooleanProperty ACTIVATED = BooleanProperty.of("activated");
    public static final MapCodec<ModernLight0> CODEC = createCodec(ModernLight0::new);
    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;

    private static final VoxelShape SHAPE_UP = Block.createCuboidShape(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

    public MedievalLight11(Settings settings) {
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
        return this.getDefaultState()
                .with(FACING, ctx.getHorizontalPlayerFacing().getOpposite()) // Mantiene la dirección según la cara donde se coloca
                .with(WATERLOGGED, ctx.getWorld().getFluidState(ctx.getBlockPos()).isOf(Fluids.WATER)); // Maneja el agua
    }


    @Override
    public FluidState getFluidState(BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE_UP;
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

    // Método para generar partículas de llama según la orientación del bloque
    private void spawnFlameParticles(World world, BlockPos pos, BlockState state) {
        Direction facing = state.get(FACING);

        double x = pos.getX() + 0.88;
        double y = pos.getY() + 0.95;
        double z = pos.getZ() + 0.5;

        double x2 = pos.getX() + 0.13;
        double y2 = pos.getY() + 0.95;
        double z2 = pos.getZ() + 0.5;



        double x3 = pos.getX() + 0.5;
        double y3 = pos.getY() + 0.95;
        double z3 = pos.getZ() + 0.88;

        double x4 = pos.getX() + 0.5;
        double y4 = pos.getY() + 0.95;
        double z4 = pos.getZ() + 0.13;

        double offsetPrimary = 0.3; // Desplazamiento en una dirección
        double offsetSecondary = 0.15; // Segundo desplazamiento para efecto más realista

        switch (facing) {
            case NORTH:
            case SOUTH:
                // Partículas alineadas en dirección X (para NORTE y SUR)
                world.addParticle(ParticleTypes.FLAME, x , y, z, 0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x2 , y2, z2, 0, 0.005, 0);
                break;
            case EAST:
            case WEST:
                // Partículas alineadas en dirección Z (para ESTE y OESTE)
                world.addParticle(ParticleTypes.FLAME, x3, y3, z3, 0, 0.005, 0);
                world.addParticle(ParticleTypes.FLAME, x4, y4, z4 , 0, 0.005, 0);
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
