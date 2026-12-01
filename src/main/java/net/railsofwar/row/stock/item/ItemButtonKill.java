package net.railsofwar.row.stock.item;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.stock.core.RollingStock;

import javax.annotation.Nullable;
import java.util.List;

// TODO syncbutton
public class ItemButtonKill extends Item{
	public ItemButtonKill(){
		super();
		maxStackSize = 1;
		setRegistryName("buttonKillStock");
		setUnlocalizedName(RoW.modID+"."+"buttonKillStock");
		setCreativeTab(RoW.TAB_ROW);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack itemStack, @Nullable World world, List<String> list, ITooltipFlag flag){
		list.add(TextFormatting.GRAY+"Instakills all the loaded stock");
		list.add(TextFormatting.GRAY+"If the game is still lagging, reload the world");
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand){
		if(!player.capabilities.isCreativeMode)
			return new ActionResult<>(EnumActionResult.PASS, player.getHeldItem(hand));
		for(int i = 0; i < world.loadedEntityList.size(); ++i){
			Entity entity = world.loadedEntityList.get(i);
			if(entity instanceof RollingStock) entity.setDead();
		}
		if(world.isRemote)
			player.sendStatusMessage(new TextComponentString("Removed stock from client"), false);
		else{
			player.sendStatusMessage(new TextComponentString("Removed stock from server"), false);
		}
		return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
	}
}
