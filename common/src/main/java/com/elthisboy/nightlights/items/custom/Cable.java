package com.elthisboy.nightlights.items.custom;

import com.elthisboy.nightlights.blocks.custom.AbstractCandleLight;
import com.elthisboy.nightlights.blocks.custom.ToggleableBlock;
import com.elthisboy.nightlights.blocks.custom.WallSwitch;
import com.elthisboy.nightlights.blocks.entity.WallSwitchBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * El cable: la herramienta para conectar luces a un Wall Switch.
 *
 * Con el cable en la mano alcanza con hacer click normal: click en un switch
 * entra en modo vinculacion y ahi se queda, y despues cada click en una luz la
 * conecta o la desconecta, mientras este dentro del alcance que el switch tiene
 * configurado en su menu.
 *
 * Shift+click sale del modo, apuntando a donde sea.
 *
 * Mientras el cable esta en la mano principal, las luces y los switches no
 * responden al click normal: se entiende que estas cableando, no encendiendo.
 *
 * Una vez conectada, la distancia deja de importar: el alcance solo limita
 * hasta donde llega el cable al momento de conectar.
 */
public class Cable extends Item {

    private static final String KEY_SWITCH = "LinkingSwitch";

    public Cable(Properties settings) {
        super(settings);
    }

    /**
     * Si el jugador esta cableando ahora mismo.
     *
     * Lo miran las luces y los switches para dejar pasar el click en vez de
     * encenderse. Solo cuenta la mano principal: con el cable guardado en la
     * secundaria todo se sigue usando normal.
     */
    public static boolean isHolding(Player player) {
        return player.getMainHandItem().getItem() instanceof Cable;
    }

    // ── Entrar y salir del modo ───────────────────────────────────────────────

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Shift+click al aire: salir del modo
        if (player.isShiftKeyDown() && getLinkingSwitch(stack) != null) {
            if (!level.isClientSide()) {
                clearLinkingSwitch(stack);
                com.elthisboy.nightlights.compat.Mc.overlay(player, 
                        Component.translatable("item.nightlights.cable.mode_off"));
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;

        ItemStack stack = ctx.getItemInHand();
        BlockState state = serverLevel.getBlockState(pos);

        // Shift+click apuntando a lo que sea: salir del modo
        if (player.isShiftKeyDown()) {
            if (getLinkingSwitch(stack) == null) return InteractionResult.PASS;
            clearLinkingSwitch(stack);
            com.elthisboy.nightlights.compat.Mc.overlay(player, 
                    Component.translatable("item.nightlights.cable.mode_off"));
            return InteractionResult.SUCCESS;
        }

        // Click en un switch: entrar en modo vinculacion con ese switch
        if (state.getBlock() instanceof WallSwitch) {
            if (!(serverLevel.getBlockEntity(pos) instanceof WallSwitchBlockEntity be)) {
                return InteractionResult.PASS;
            }
            setLinkingSwitch(stack, pos);
            com.elthisboy.nightlights.compat.Mc.overlay(player, Component.translatable(
                    "item.nightlights.cable.mode_on", be.linkedLights().size(), be.radius()));
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.5F, 1.2F);
            // Marca de una lo que ya esta cableado, para no adivinar
            showLinked(serverLevel, be);
            return InteractionResult.SUCCESS;
        }

        // Click en una luz: conectar o desconectar
        if (isLinkable(state)) {
            BlockPos switchPos = getLinkingSwitch(stack);
            if (switchPos == null) {
                com.elthisboy.nightlights.compat.Mc.overlay(player, Component.translatable("item.nightlights.cable.no_switch")
                        .withStyle(ChatFormatting.RED));
                return InteractionResult.SUCCESS;
            }
            if (!(serverLevel.getBlockEntity(switchPos) instanceof WallSwitchBlockEntity be)) {
                clearLinkingSwitch(stack);
                com.elthisboy.nightlights.compat.Mc.overlay(player, Component.translatable("item.nightlights.cable.switch_gone")
                        .withStyle(ChatFormatting.RED));
                return InteractionResult.SUCCESS;
            }

            // El alcance del switch limita hasta donde llega el cable
            int reach = be.radius();
            if (!withinReach(switchPos, pos, reach)) {
                com.elthisboy.nightlights.compat.Mc.overlay(player, Component.translatable(
                        "item.nightlights.cable.too_far", reach).withStyle(ChatFormatting.RED));
                serverLevel.playSound(null, pos, SoundEvents.NOTE_BLOCK_BASS.value(),
                        SoundSource.BLOCKS, 0.4F, 0.8F);
                return InteractionResult.SUCCESS;
            }

            boolean linked = be.toggleLink(pos);
            com.elthisboy.nightlights.compat.Mc.overlay(player, Component.translatable(linked
                    ? "item.nightlights.cable.linked"
                    : "item.nightlights.cable.unlinked", be.linkedLights().size()));
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS,
                    0.5F, linked ? 1.8F : 1.0F);
            burst(serverLevel, pos, linked ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.SMOKE, 10);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    // ── Feedback visual ───────────────────────────────────────────────────────

    /**
     * Mientras el cable esta en modo cableado y en la mano, marca cada segundo
     * las luces ya conectadas y el switch al que apunta.
     *
     * Es lo que evita tener que adivinar que quedo cableado: se ve en el mundo.
     */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity,
                              net.minecraft.world.entity.EquipmentSlot slot) {
        boolean selected = slot == net.minecraft.world.entity.EquipmentSlot.MAINHAND;
        if (!(level instanceof ServerLevel serverLevel)) return;

        BlockPos switchPos = getLinkingSwitch(stack);
        if (switchPos == null) return;

        // Guardar el cable corta el modo: si dejo de tenerlo en la mano, se
        // sale solo en vez de quedar armado para la proxima vez.
        if (!isHeld(stack, entity, selected)) {
            clearLinkingSwitch(stack);
            if (entity instanceof Player player) {
                com.elthisboy.nightlights.compat.Mc.overlay(player, 
                        Component.translatable("item.nightlights.cable.mode_off"));
            }
            return;
        }

        if (serverLevel.getGameTime() % 20 != 0) return;
        if (!serverLevel.isLoaded(switchPos)) return;
        if (!(serverLevel.getBlockEntity(switchPos) instanceof WallSwitchBlockEntity be)) return;

        showLinked(serverLevel, be);
        burst(serverLevel, switchPos, ParticleTypes.ELECTRIC_SPARK, 3);
    }

    /** Vale tanto el slot seleccionado de la barra como la mano secundaria. */
    private static boolean isHeld(ItemStack stack, Entity entity, boolean selected) {
        if (selected) return true;
        return entity instanceof Player player && player.getOffhandItem() == stack;
    }

    /** Una marca sobre cada luz conectada al switch. */
    private static void showLinked(ServerLevel level, WallSwitchBlockEntity be) {
        for (BlockPos light : be.linkedLights()) {
            if (!level.isLoaded(light)) continue;
            burst(level, light, ParticleTypes.END_ROD, 4);
        }
    }

    private static void burst(ServerLevel level, BlockPos pos, net.minecraft.core.particles.SimpleParticleType type, int count) {
        level.sendParticles(type,
                pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5,
                count, 0.25, 0.25, 0.25, 0.0);
    }

    /** Las velas se prenden a mano, no tiene sentido cablearlas. */
    private static boolean isLinkable(BlockState state) {
        return state.getBlock() instanceof ToggleableBlock
                && !(state.getBlock() instanceof AbstractCandleLight);
    }

    /** Distancia en forma de cubo, igual que el alcance del switch. */
    private static boolean withinReach(BlockPos from, BlockPos to, int reach) {
        return Math.abs(from.getX() - to.getX()) <= reach
                && Math.abs(from.getY() - to.getY()) <= reach
                && Math.abs(from.getZ() - to.getZ()) <= reach;
    }

    // ── Tooltip ───────────────────────────────────────────────────────────────

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
            net.minecraft.world.item.component.TooltipDisplay display,
            java.util.function.Consumer<Component> lines, TooltipFlag flag) {
        BlockPos linking = getLinkingSwitch(stack);
        if (linking != null) {
            lines.accept(Component.translatable("item.nightlights.cable.tip.active",
                    linking.getX(), linking.getY(), linking.getZ()).withStyle(ChatFormatting.AQUA));
            lines.accept(Component.translatable("item.nightlights.cable.tip.exit").withStyle(ChatFormatting.GRAY));
        } else {
            lines.accept(Component.translatable("item.nightlights.cable.tip.start").withStyle(ChatFormatting.GRAY));
        }
        lines.accept(Component.translatable("item.nightlights.cable.tip.reach").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        // Brilla mientras esta en modo vinculacion, para que se note de un vistazo
        return getLinkingSwitch(stack) != null;
    }

    // ── Estado guardado en el item ────────────────────────────────────────────

    public static BlockPos getLinkingSwitch(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.getLong(KEY_SWITCH).map(BlockPos::of).orElse(null);
    }

    private static void setLinkingSwitch(ItemStack stack, BlockPos pos) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putLong(KEY_SWITCH, pos.asLong()));
    }

    private static void clearLinkingSwitch(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(KEY_SWITCH));
    }
}
