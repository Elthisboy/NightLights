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
 * Solo se carga si Jade esta instalado: Jade busca esta anotacion, y si no
 * esta el mod nadie mira esta clase.
 */
@WailaPlugin
public class JadePlugin implements IWailaPlugin {

    private static final ResourceLocation UID = NightLights.id("block_info");

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(Provider.INSTANCE, WallSwitch.class);
        // Todas las luces del mod pasan por esta interfaz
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
