package com.elthisboy.nightlights.compat;

import com.elthisboy.nightlights.NightLights;
import com.elthisboy.nightlights.blocks.BlockInfo;
import com.elthisboy.nightlights.blocks.custom.ToggleableBlock;
import com.elthisboy.nightlights.blocks.custom.WallSwitch;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * Le pasa a Jade las mismas lineas que muestra el recuadro propio del mod.
 *
 * En Fabric, Jade encuentra esta clase por el entrypoint "jade" del
 * fabric.mod.json; la anotacion es la que usa el lado de NeoForge. Sin el
 * entrypoint la clase queda escrita y nadie la llama, que es justo lo que
 * pasaba antes.
 *
 * Solo se carga si Jade esta instalado: si no esta, nadie pide ese entrypoint
 * y estas clases nunca se tocan.
 */
@WailaPlugin
public class JadePlugin implements IWailaPlugin {

    private static final ResourceLocation UID = NightLights.id("block_info");

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        // Una sola vez, sobre Block: registrarlo ademas para WallSwitch hacia que
        // un switch entrara por las dos y Jade mostrara todo duplicado.
        // Que bloques responden lo decide el propio provider.
        registration.registerBlockComponent(Provider.INSTANCE, net.minecraft.world.level.block.Block.class);
    }

    private enum Provider implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(snownee.jade.api.ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            if (!(accessor.getBlock() instanceof ToggleableBlock)
                    && !(accessor.getBlock() instanceof WallSwitch)) {
                return;
            }
            for (Component line : BlockInfo.lines(accessor.getLevel(), accessor.getPosition(), accessor.getBlockState())) {
                tooltip.add(line);
            }
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }
}
