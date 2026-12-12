package com.elthisboy.nightlights.compat.ponder;

import com.elthisboy.nightlights.items.ModItem;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * Las escenas. El texto en ingles aca es solo la clave: Ponder lee el de
 * lang (nightlights.ponder.&lt;escena&gt;.text_N), en ingles y español.
 */
final class NightLightsScenes {
    private NightLightsScenes() {}

    static void wallSwitch(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("wall_switch", "Turning many lights on at once");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);

        BlockPos sw = util.grid().at(2, 1, 2);
        Selection lights = util.select().position(0, 1, 0)
                .add(util.select().position(4, 1, 0))
                .add(util.select().position(0, 1, 4))
                .add(util.select().position(4, 1, 4));

        scene.world().showSection(lights, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().position(sw), Direction.DOWN);
        scene.idle(15);

        scene.overlay().showText(70)
                .text("Right-click a Wall Switch to turn every light around it on or off")
                .pointAt(util.vector().topOf(sw))
                .placeNearTarget()
                .attachKeyFrame();
        scene.idle(30);
        scene.overlay().showControls(util.vector().topOf(sw), Pointing.DOWN, 30).rightClick();
        scene.idle(10);
        scene.world().modifyBlock(sw, s -> set(s, "activated", true), false);
        scene.world().modifyBlocks(lights, s -> set(s, "activated", true), false);
        scene.idle(50);

        scene.overlay().showText(80)
                .text("Sneak-click it to set its range, channel and redstone mode")
                .pointAt(util.vector().topOf(sw))
                .placeNearTarget()
                .attachKeyFrame();
        scene.overlay().showControls(util.vector().topOf(sw), Pointing.DOWN, 40).rightClick().whileSneaking();
        scene.idle(90);

        scene.overlay().showText(80)
                .text("To pick exactly which lights it controls, right-click it with a Wiring Cable, then click each light")
                .pointAt(util.vector().topOf(util.grid().at(0, 1, 0)))
                .placeNearTarget()
                .attachKeyFrame();
        scene.overlay().showControls(util.vector().topOf(sw), Pointing.DOWN, 40)
                .withItem(new ItemStack(ModItem.CABLE.get()));
        scene.idle(90);
        scene.markAsFinished();
    }

    static void dyeing(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("dyeing", "Colouring lights");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 3, 1, 2), Direction.DOWN);
        scene.idle(15);

        DyeColor[] colors = {DyeColor.RED, DyeColor.LIME, DyeColor.LIGHT_BLUE};
        ItemStack[] dyes = {new ItemStack(Items.RED_DYE), new ItemStack(Items.LIME_DYE), new ItemStack(Items.LIGHT_BLUE_DYE)};

        scene.overlay().showText(70)
                .text("Click a modern light with any dye to colour it")
                .pointAt(util.vector().topOf(util.grid().at(1, 1, 2)))
                .placeNearTarget()
                .attachKeyFrame();
        for (int i = 0; i < 3; i++) {
            BlockPos pos = util.grid().at(1 + i, 1, 2);
            scene.overlay().showControls(util.vector().topOf(pos), Pointing.DOWN, 20).rightClick().withItem(dyes[i]);
            scene.idle(10);
            DyeColor c = colors[i];
            scene.world().modifyBlock(pos, s -> setColor(s, c), false);
            scene.idle(20);
        }
        scene.idle(20);

        scene.overlay().showText(80)
                .text("Dyes from other mods work too, and you can also dye the light on a crafting table")
                .pointAt(util.vector().topOf(util.grid().at(2, 1, 2)))
                .placeNearTarget()
                .attachKeyFrame();
        scene.idle(90);

        scene.overlay().showText(90)
                .text("With a shader pack that supports coloured light, the glow takes the colour too")
                .pointAt(util.vector().topOf(util.grid().at(3, 1, 2)))
                .placeNearTarget()
                .attachKeyFrame();
        scene.idle(100);
        scene.markAsFinished();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState set(BlockState state, String name, boolean value) {
        for (Property p : state.getProperties()) {
            if (p.getName().equals(name) && p.getPossibleValues().contains(value)) {
                return state.setValue(p, value);
            }
        }
        return state;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState setColor(BlockState state, DyeColor color) {
        for (Property p : state.getProperties()) {
            if (p.getName().equals("color") && p.getPossibleValues().contains(color)) {
                return state.setValue(p, color);
            }
        }
        return state;
    }
}
