package com.elementaltomes;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ElementalTomes implements ModInitializer {
    public static final String MOD_ID = "elemental_tomes";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModParticles.register();
        ModItems.register();
        ModBlocks.register();

        // Drives the delayed parts of spells (eruptions, waves, falling rocks...).
        ServerTickEvents.END_SERVER_TICK.register(Scheduler::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> Scheduler.clear());

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(output -> ModItems.TOMES.values().forEach(output::accept));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(output -> output.accept(ModBlocks.SPELL_ALTAR_ITEM));

        LOGGER.info("Elemental Tomes loaded: {} elements, {} moves.",
                Element.values().length,
                java.util.Arrays.stream(Element.values()).mapToInt(e -> e.spells().size()).sum());
    }
}
