package com.elthisboy.nightlights.items.custom;

import com.elthisboy.nightlights.sound.ModSounds;
import com.elthisboy.nightlights.blocks.custom.AbstractCandleLight;
import com.elthisboy.nightlights.blocks.custom.ToggleableBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * El control remoto: prende y apaga sus propias luces a distancia.
 *
 * Cada control guarda su lista, asi que dos controles distintos manejan
 * circuitos distintos. Por eso no apila: apilarlos mezclaria las listas.
 *
 *   click derecho              prende o apaga las luces del control
 *   shift + click en una luz   la agrega o la saca de la lista
 *   shift + click al aire      vacia la lista
 *
 * El tooltip muestra cuantas tiene.
 */
public class Control extends Item {

    private static final String KEY_LIGHTS  = "ControlledLights";
    private static final String KEY_LAST_ON = "LastStateOn";

    public Control(Properties settings) {
        super(settings);
    }

    // ── Prender y apagar ──────────────────────────────────────────────────────

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        // Shift al aire: vaciar la lista
        if (player.isShiftKeyDown()) {
            if (!getLights(stack).isEmpty()) {
                setLights(stack, new LinkedHashSet<>());
                com.elthisboy.nightlights.compat.Mc.overlay(player, 
                        Component.translatable("item.nightlights.control.cleared"));
            }
            return InteractionResult.SUCCESS;
        }

        trigger(serverLevel, player, stack);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (!(ctx.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;

        ItemStack stack = ctx.getItemInHand();
        BlockPos pos = ctx.getClickedPos();
        BlockState state = level.getBlockState(pos);

        // Shift en una luz: agregarla o sacarla
        if (player.isShiftKeyDown() && isControllable(state)) {
            Set<BlockPos> lights = getLights(stack);
            boolean added = lights.add(pos.immutable());
            if (!added) lights.remove(pos.immutable());
            setLights(stack, lights);

            com.elthisboy.nightlights.compat.Mc.overlay(player, Component.translatable(added
                    ? "item.nightlights.control.linked"
                    : "item.nightlights.control.unlinked", lights.size()));
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS,
                    0.5F, added ? 1.8F : 1.0F);
            burst(level, pos, added ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.SMOKE, 10);
            return InteractionResult.SUCCESS;
        }

        // Click normal apuntando a un bloque: igual que al aire
        trigger(level, player, stack);
        return InteractionResult.SUCCESS;
    }

    private static void trigger(ServerLevel level, Player player, ItemStack stack) {
        Set<BlockPos> lights = getLights(stack);
        if (lights.isEmpty()) {
            com.elthisboy.nightlights.compat.Mc.overlay(player, Component.translatable("item.nightlights.control.nothing_linked")
                    .withStyle(ChatFormatting.RED));
            return;
        }

        boolean turnOn = !wasLastOn(stack);
        int changed = 0;
        List<BlockPos> gone = new ArrayList<>();

        for (BlockPos pos : lights) {
            if (!level.isLoaded(pos)) continue; // fuera de chunks cargados, se deja para despues
            BlockState state = level.getBlockState(pos);
            if (!isControllable(state)) {
                gone.add(pos); // ya no hay una luz ahi
                continue;
            }
            ((ToggleableBlock) state.getBlock()).toggleState(level, pos, state, turnOn);
            changed++;
        }

        // Limpia las que dejaron de existir
        if (!gone.isEmpty()) {
            lights.removeAll(gone);
            setLights(stack, lights);
        }

        if (changed == 0) {
            com.elthisboy.nightlights.compat.Mc.overlay(player, Component.translatable("item.nightlights.control.none_loaded")
                    .withStyle(ChatFormatting.RED));
            return;
        }

        setLastOn(stack, turnOn);
        com.elthisboy.nightlights.compat.Mc.overlay(player, Component.translatable(turnOn
                ? "item.nightlights.control.activated"
                : "item.nightlights.control.deactivated", changed));
        level.playSound(null, player.blockPosition(),
                turnOn ? ModSounds.switchOn : ModSounds.switchOff,
                SoundSource.PLAYERS, 0.5F, 1.0F);
    }

    /** Las velas se prenden a mano, no responden a controles. */
    private static boolean isControllable(BlockState state) {
        return state.getBlock() instanceof ToggleableBlock
                && !(state.getBlock() instanceof AbstractCandleLight);
    }

    // ── Feedback visual ───────────────────────────────────────────────────────

    /** Con el control en la mano y agachado, marca sus luces cada segundo. */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity,
                              net.minecraft.world.entity.EquipmentSlot slot) {
        boolean selected = slot == net.minecraft.world.entity.EquipmentSlot.MAINHAND;
        if (!selected || !(level instanceof ServerLevel serverLevel)) return;
        if (!(entity instanceof Player player) || !player.isShiftKeyDown()) return;
        if (serverLevel.getGameTime() % 20 != 0) return;

        for (BlockPos pos : getLights(stack)) {
            if (serverLevel.isLoaded(pos)) {
                burst(serverLevel, pos, ParticleTypes.END_ROD, 4);
            }
        }
    }

    private static void burst(ServerLevel level, BlockPos pos, SimpleParticleType type, int count) {
        level.sendParticles(type,
                pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5,
                count, 0.25, 0.25, 0.25, 0.0);
    }

    // ── Tooltip ───────────────────────────────────────────────────────────────

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
            net.minecraft.world.item.component.TooltipDisplay display,
            java.util.function.Consumer<Component> lines, TooltipFlag flag) {
        int count = getLights(stack).size();
        lines.accept(Component.translatable("item.nightlights.control.tip.count", count)
                .withStyle(count > 0 ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY));
        lines.accept(Component.translatable("item.nightlights.control.tip.use").withStyle(ChatFormatting.GRAY));
        lines.accept(Component.translatable("item.nightlights.control.tip.link").withStyle(ChatFormatting.GRAY));
        if (count > 0) {
            lines.accept(Component.translatable("item.nightlights.control.tip.clear").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    // ── Estado guardado en el item ────────────────────────────────────────────

    public static Set<BlockPos> getLights(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        Set<BlockPos> lights = new LinkedHashSet<>();
        for (long packed : tag.getLongArray(KEY_LIGHTS).orElse(new long[0])) {
            lights.add(BlockPos.of(packed));
        }
        return lights;
    }

    private static void setLights(ItemStack stack, Set<BlockPos> lights) {
        long[] packed = lights.stream().mapToLong(BlockPos::asLong).toArray();
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putLongArray(KEY_LIGHTS, packed));
    }

    private static boolean wasLastOn(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBooleanOr(KEY_LAST_ON, false);
    }

    private static void setLastOn(ItemStack stack, boolean on) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(KEY_LAST_ON, on));
    }
}
