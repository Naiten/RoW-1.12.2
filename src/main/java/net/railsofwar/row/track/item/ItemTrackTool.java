package net.railsofwar.row.track.item;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.track.RoWTracks;

import javax.annotation.Nullable;
import java.util.List;

public class ItemTrackTool extends Item{
	public ItemTrackTool(String name){
		setCreativeTab(RoW.TAB_ROW);
		setMaxStackSize(1);
		setMaxDamage(0);
		if(name.length() > 0){
			setRegistryName("itemTrackTool"+name.substring(0, 1).toUpperCase()+name.substring(1));
			setUnlocalizedName(RoW.modID+"."+"itemTrackTool"+name.substring(0, 1).toUpperCase()+name.substring(1));
		}else{
			setRegistryName("itemTrackTool");
			setUnlocalizedName(RoW.modID+"."+"itemTrackTool");
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> list, ITooltipFlag flagIn){
		list.add(TextFormatting.GRAY.toString()+"Right-click block to set inlet location");
		list.add(TextFormatting.GRAY.toString()+"Point at outlet location to preview the track");
		list.add(TextFormatting.GRAY.toString()+"Right-click again to place the track");
		if(this == RoWTracks.toolTrack){
			list.add(TextFormatting.GRAY.toString()+"Scroll mouse wheel to switch between modes");
			list.add(TextFormatting.GRAY.toString()+"Hold Ctrl to invert the curve");
		}
		if(this == RoWTracks.toolTrackSwitchCircular || this == RoWTracks.toolTrackSwitchWye)
			list.add(TextFormatting.GRAY.toString()+"Hold Ctrl to invert the switch");
	}
}
