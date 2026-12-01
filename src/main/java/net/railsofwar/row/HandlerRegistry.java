package net.railsofwar.row;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.IForgeRegistry;
import net.railsofwar.row.industry.RoWIndustry;
import net.railsofwar.row.stock.RoWStock;
import net.railsofwar.row.track.RoWTracks;

@Mod.EventBusSubscriber
public class HandlerRegistry{
	@SubscribeEvent
	public static void registerBlocks(RegistryEvent.Register<Block> event){
		IForgeRegistry<Block> registry = event.getRegistry();
		RoWIndustry.registerBlocks(registry);
		RoWTracks.registerBlocks(registry);
	}

	@SubscribeEvent
	public static void registerItems(RegistryEvent.Register<Item> event){
		IForgeRegistry<Item> registry = event.getRegistry();
		RoWIndustry.registerItems(registry);
		RoWTracks.registerItems(registry);
		RoWStock.registerItems(registry);
	}
}
