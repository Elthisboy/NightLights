package com.elthisboy.nightlights.compat;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.BlockInfo;
import com.elthisboy.nightlights.blocks.custom.ToggleableBlock;
import com.elthisboy.nightlights.blocks.custom.WallSwitch;
import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.api.IProbeInfoProvider;
import mcjty.theoneprobe.api.ITheOneProbe;
import mcjty.theoneprobe.api.ProbeMode;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;

import java.util.function.Function;

/**
 * Le pasa a The One Probe las mismas lineas que muestra el recuadro propio.
 *
 * TOP solo existe para NeoForge, asi que este plugin no tiene equivalente del
 * lado de Fabric. Ahi el recuadro propio y Jade cubren lo mismo.
 *
 * Todo el contacto con la API de TOP esta dentro de clases anidadas que solo se
 * cargan si el mod esta presente, y el envio se hace detras de un isLoaded.
 */
@EventBusSubscriber(modid = NightLights.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class TopPlugin {

    private TopPlugin() {}

    @SubscribeEvent
    public static void onInterMod(InterModEnqueueEvent event) {
        if (!ModList.get().isLoaded("theoneprobe")) return;
        InterModComms.sendTo("theoneprobe", "getTheOneProbe", Register::new);
    }

    /** TOP llama a esto pasandole su API para que registremos el proveedor. */
    public static class Register implements Function<ITheOneProbe, Void> {
        @Override
        public Void apply(ITheOneProbe probe) {
            probe.registerProvider(new InfoProvider());
            return null;
        }
    }

    private static class InfoProvider implements IProbeInfoProvider {

        @Override
        public ResourceLocation getID() {
            return NightLights.id("block_info");
        }

        @Override
        public void addProbeInfo(ProbeMode mode, IProbeInfo info, Player player,
                                 Level level, BlockState state, IProbeHitData data) {
            if (!(state.getBlock() instanceof ToggleableBlock)
                    && !(state.getBlock() instanceof WallSwitch)) {
                return;
            }
            for (Component line : BlockInfo.lines(level, data.getPos(), state)) {
                info.text(line);
            }
        }
    }
}
