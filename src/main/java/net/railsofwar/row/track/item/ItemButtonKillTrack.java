package net.railsofwar.row.track.item;

import net.minecraft.block.Block;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.common.Config;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.block.BlockTrackBase;
import net.railsofwar.row.track.block.BlockTrackGag;

import javax.annotation.Nullable;
import java.util.List;

public class ItemButtonKillTrack extends Item{
	public ItemButtonKillTrack(){
		super();
		maxStackSize = 1;
		setRegistryName("buttonKillTrack");
		setCreativeTab(RoW.TAB_ROW);
		setUnlocalizedName(RoW.modID+"."+"buttonKillTrack");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack itemStack, @Nullable World world, List<String> list, ITooltipFlag flag){
		list.add(TextFormatting.GRAY+"Removes nearby tracks and leftovers");
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand){
		if(!player.capabilities.isCreativeMode)
			return new ActionResult<>(EnumActionResult.PASS, player.getHeldItem(hand));
		int count = 0;
		int i = (int) player.posX;
		int j = (int) player.posY;
		int k = (int) player.posZ;
		for(int x = i-Config.getTrackRemovalRange(); x < i+Config.getTrackRemovalRange(); x++){
			for(int y = j-Config.getTrackRemovalRange(); y < j+Config.getTrackRemovalRange(); y++){
				for(int z = k-Config.getTrackRemovalRange(); z < k+Config.getTrackRemovalRange(); z++){
					BlockPos pos = new BlockPos(x, y, z);
					Block block = world.getBlockState(pos).getBlock();
					if(block instanceof BlockTrackBase || block instanceof BlockTrackGag){
						if(RoWTracks.getTrackManager(world).getPieceID(pos) != -1){
							RoWTracks.getTrackManager(world).removePiece(world, pos);
						}else{
							world.setBlockToAir(pos);
						}
						player.sendStatusMessage(new TextComponentString("Trying to remove track at "+x+", "+y+", "+z), false);
						count++;
					}
				}
			}
		}
		if(count > 0)
			player.sendStatusMessage(new TextComponentString("----------"), false);
		return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
	}
}
