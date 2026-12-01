package net.railsofwar.row.industry;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.registries.IForgeRegistry;
import net.railsofwar.row.industry.block.BlockCanisterPallet;

public class RoWIndustry{
	public static final BlockCanisterPallet blockCanister = new BlockCanisterPallet("Canister");
	public static final ItemBlock itemCanister = new ItemBlock(blockCanister);

	// todo add synthetic diesel fuel factory

	public static void registerBlocks(IForgeRegistry<Block> registry){
		registry.register(blockCanister);
	}

	public static void registerItems(IForgeRegistry<Item> registry){
		registry.register(itemCanister.setRegistryName("item"+blockCanister.getName()));
	}
}