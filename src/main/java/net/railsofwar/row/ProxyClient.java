package net.railsofwar.row;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.industry.client.ModelsIndustry;
import net.railsofwar.row.stock.HandlerKeys;
import net.railsofwar.row.stock.RoWStock;
import net.railsofwar.row.stock.client.gui.GuiWarning;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.client.ModelsTrack;

import static net.railsofwar.row.common.Config.skipWarningScreen;

public class ProxyClient extends ProxyServer{
	@Override
	public void preInit(FMLPreInitializationEvent e){
		super.preInit(e);
		RoWStock.preInitClient();

	}

	@Override
	public void init(FMLInitializationEvent e){
		ModelsTrack.init();
		ModelsIndustry.init();
		HandlerKeys.init();
		register(RoWStock.prybar, 0);
//		register(RoWStock.buttonKillStock, 0);
		register(RoWStock.buttonSyncStock, 0);
		for(Item itemStock : RoWStock.itemsStock) register(itemStock, 0);
		register(RoWTracks.itemPointer, 0);
		register(RoWTracks.itemTurntable, 0);
		register(RoWTracks.itemG1000S16, 0);
		register(RoWTracks.itemG1000C16, 0);
		register(RoWTracks.itemG1500S16, 0);
		register(RoWTracks.itemG1500C64, 0);
		register(RoWTracks.itemG500S16, 0);
		register(RoWTracks.itemG500C8, 0);
		register(RoWTracks.itemG2000C67, 0);
		register(RoWTracks.itemG3000C70, 0);
		register(RoWTracks.buttonKillTrack, 0);
//		register(RoWTracks.toolTrackStraight, 0);
		register(RoWTracks.toolTrack, 0);
		register(RoWTracks.toolTrackSwitchCircular, 0);
		register(RoWTracks.toolTrackSwitchWye, 0);
		register(RoWTracks.toolTrackDiamond, 0);
	}

	@SideOnly(Side.CLIENT)
	private void register(Item item, int meta){
		Minecraft.getMinecraft().getRenderItem().getItemModelMesher().register(item, meta, new ModelResourceLocation(item.getRegistryName(), "inventory"));
	}

	@Override
	public void postInit(FMLPostInitializationEvent event){
	}

	@Override
	public World getWorldFromPacketCtx(MessageContext ctx){
		return Minecraft.getMinecraft().world;
	}

	@Override
	public void playSound(MovingSound sound){
		FMLClientHandler.instance().getClient().getSoundHandler().playSound(sound);
	}

	@Override
	public void stopSound(MovingSound sound){
		FMLClientHandler.instance().getClient().getSoundHandler().stopSound(sound);
	}

	@Override
	public void doWarn(){
		if(!skipWarningScreen)
			FMLClientHandler.instance().getClient().displayGuiScreen(new GuiWarning(FMLClientHandler.instance().getClient()));
	}

//	@Override
//	Map<Integer, Map<Integer, RollingStock>> getStockDimensionalMap(){
//		return stockDimensionalMapClient;
//	}
}