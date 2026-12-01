package net.railsofwar.row.common.client.gui;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.industry.RoWIndustry;
import net.railsofwar.row.stock.RoWStock;
import net.railsofwar.row.track.RoWTracks;

public class TabRoWGeneral extends CreativeTabs{
	public TabRoWGeneral(){
		super("ROW_GENERAL");
	}

	@Override
	public ItemStack getTabIconItem(){
		return new ItemStack(RoWTracks.itemPointer);
	}

	@SideOnly(Side.CLIENT)
	public void displayAllRelevantItems(NonNullList<ItemStack> list){
		RoWTracks.toolTrack.getSubItems(this, list);
		RoWTracks.toolTrackSwitchCircular.getSubItems(this, list);
		RoWTracks.toolTrackSwitchWye.getSubItems(this, list);
		RoWTracks.toolTrackDiamond.getSubItems(this, list);
		RoWTracks.itemTurntable.getSubItems(this, list);
		RoWTracks.itemG1000S16.getSubItems(this, list);
		RoWTracks.itemG1000C16.getSubItems(this, list);
		RoWTracks.itemG1500S16.getSubItems(this, list);
		RoWTracks.itemG1500C64.getSubItems(this, list);
		RoWTracks.itemG500S16.getSubItems(this, list);
		RoWTracks.itemG500C8.getSubItems(this, list);
		RoWTracks.itemG2000C67.getSubItems(this, list);
		RoWTracks.itemG3000C70.getSubItems(this, list);
		RoWTracks.itemPointer.getSubItems(this, list);
		RoWStock.prybar.getSubItems(this, list);
		RoWStock.buttonSyncStock.getSubItems(this, list);
		RoWTracks.buttonKillTrack.getSubItems(this, list);
		for(Item item : RoWStock.itemsStock) item.getSubItems(this, list);
		RoWIndustry.itemCanister.getSubItems(this, list);
		/*
		for(Item item : Item.REGISTRY){
			if(item == null) continue;
			for(CreativeTabs tab : item.getCreativeTabs())
				if(tab == this) item.getSubItems(this, list);
		}
		*/
	}
}
