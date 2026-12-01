package net.railsofwar.row.track;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.registries.IForgeRegistry;
import net.railsofwar.row.track.block.BlockPointer;
import net.railsofwar.row.track.block.BlockTrackGag;
import net.railsofwar.row.track.block.BlockTrackSWNE;
import net.railsofwar.row.track.block.BlockTurntable;
import net.railsofwar.row.track.core.TrackManager;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import net.railsofwar.row.track.item.ItemButtonKillTrack;
import net.railsofwar.row.track.item.ItemTrack;
import net.railsofwar.row.track.item.ItemTrackTool;
import net.railsofwar.row.track.tileentity.*;

public class RoWTracks{
	public static SimpleNetworkWrapper network;

	// Blocks & items
	public static final BlockTrackSWNE blockTrackSWNE = new BlockTrackSWNE("blockTrackSWNE");
	public static final BlockTurntable blockTurntable = new BlockTurntable("blockTurntable");
	public static final BlockTrackGag blockTrackGag = new BlockTrackGag("blockTrackGag");

	public static final BlockPointer blockPointer = new BlockPointer();
	public static final Item itemPointer = new ItemBlock(blockPointer).setRegistryName("blockPointer");
	public static final Item buttonKillTrack = new ItemButtonKillTrack();

	public static final Item toolTrack = new ItemTrackTool("");
	public static final Item toolTrackSwitchCircular = new ItemTrackTool("switchCircular");
	public static final Item toolTrackSwitchWye = new ItemTrackTool("switchWye");
	public static final Item toolTrackDiamond = new ItemTrackTool("diamond");
	public static final Item itemTurntable = new ItemTrack(blockTurntable, EnumTrackShape.TURNTABLE,
			3, 0, false, EnumRailway.RW750REGULAR);

	public static final Item itemG1000S16 = new ItemTrack(blockTrackSWNE, EnumTrackShape.STRAIGHT,
			16, 0, false, EnumRailway.RW1000REGULAR);
	public static final Item itemG1000C16 = new ItemTrack(blockTrackSWNE, EnumTrackShape.CIRCULAR,
			16, 4, true, EnumRailway.RW1000REGULAR);

	public static final Item itemG1500S16 = new ItemTrack(blockTrackSWNE, EnumTrackShape.STRAIGHT,
			16, 0, false, EnumRailway.RW1500REGULAR);
	public static final Item itemG1500C64 = new ItemTrack(blockTrackSWNE, EnumTrackShape.CIRCULAR,
			64, 4, true,EnumRailway.RW1500REGULAR);


	public static final Item itemG500S16 = new ItemTrack(blockTrackSWNE, EnumTrackShape.STRAIGHT,
			16, 0, false, EnumRailway.RW500REGULAR);
	public static final Item itemG500C8 = new ItemTrack(blockTrackSWNE, EnumTrackShape.CIRCULAR,
			8, 4, true,EnumRailway.RW500REGULAR);

	public static final Item itemG2000C67 = new ItemTrack(blockTrackSWNE, EnumTrackShape.CIRCULAR,
			67, 4, true,EnumRailway.RW2000REGULAR);

	public static final Item itemG3000C70 = new ItemTrack(blockTrackSWNE, EnumTrackShape.CIRCULAR,
			70, 4, true,EnumRailway.RW3000REGULAR);


	public static void init(){
		network = NetworkRegistry.INSTANCE.newSimpleChannel("rowTrack");
	}

	public static void registerBlocks(IForgeRegistry<Block> registry){
		registry.register(blockTrackSWNE);
		registry.register(blockTrackGag);
		registry.register(blockPointer);
		registry.register(blockTurntable);
		GameRegistry.registerTileEntity(TileTrackSWNE.class, new ResourceLocation("row:tileTrackSWNE"));
		GameRegistry.registerTileEntity(TileTrackGag.class, new ResourceLocation("row:tileTrackGag"));
		GameRegistry.registerTileEntity(TileTheodolite.class, new ResourceLocation("row:tileTheodolite"));
		GameRegistry.registerTileEntity(TilePointer.class, new ResourceLocation("row:tilePointer"));
		GameRegistry.registerTileEntity(TileTurntable.class, new ResourceLocation("row:tileTurntableMini"));
	}

	public static void registerItems(IForgeRegistry<Item> registry){
		registry.register(itemPointer);
		registry.register(itemTurntable);
		registry.register(itemG1000S16);
		registry.register(itemG1000C16);
		registry.register(itemG1500S16);
		registry.register(itemG1500C64);
		registry.register(itemG500S16);
		registry.register(itemG500C8);
		registry.register(itemG2000C67);
		registry.register(itemG3000C70);
		registry.register(toolTrack);
		registry.register(toolTrackSwitchCircular);
		registry.register(toolTrackSwitchWye);
		registry.register(toolTrackDiamond);
		registry.register(buttonKillTrack);
	}

	public static TrackManager getTrackManager(World world){
		if(world == null) return new TrackManager();
		MapStorage storage = world.getPerWorldStorage();
		TrackManager mgr = (TrackManager) storage.getOrLoadData(TrackManager.class, TrackManager.nameBase);
		if(mgr == null){
			mgr = new TrackManager();
			storage.setData(TrackManager.nameBase, mgr);
		}
		return mgr;
	}
}