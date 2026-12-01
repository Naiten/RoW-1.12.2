package net.railsofwar.row.stock.item;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.stock.core.RollingStock;

import javax.annotation.Nullable;
import java.util.List;

public class ItemPrybar extends Item{
	public ItemPrybar(){
		super();
		maxStackSize = 1;
		setRegistryName("prybar");
		setUnlocalizedName(RoW.modID+"."+"prybar");
		setCreativeTab(RoW.TAB_ROW);
	}

	@Override
	public float getDestroySpeed(ItemStack stack, IBlockState state){
		Block block = state.getBlock();
		if(block == Blocks.WEB){
			return 15.0F;
		}else{
			Material material = state.getMaterial();
			return material != Material.PLANTS && material != Material.VINE && material != Material.CORAL && material != Material.LEAVES && material != Material.GOURD ? 1.0F : 1.5F;
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack itemStack, @Nullable World world, List<String> list, ITooltipFlag flag){
		list.add(TextFormatting.GRAY+"Left-click to activate coupling for stock");
		list.add(TextFormatting.GRAY+"Click twice to release stock");
	}

	@Override
	public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity entity){
		player.world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.BLOCK_ANVIL_BREAK, SoundCategory.NEUTRAL, 1.0F, 1.0F/(itemRand.nextFloat()*0.4F+1.2F)+0.5F);
		if(!player.world.isRemote && entity instanceof RollingStock){
			RollingStock stock = (RollingStock) entity;
			if(!stock.couplingModeOn){
				stock.couplingModeOn = true;
				player.sendStatusMessage(new TextComponentString("Coupling mode activated!"), false);
			}else{
				stock.couplingModeOn = false;
				stock.release();
				stock.sendUpdateToClient();
				player.sendStatusMessage(new TextComponentString("Released car!"), false);
			}
		}
		return false;
	}

	@Override
	public boolean canDestroyBlockInCreative(World world, BlockPos pos, ItemStack stack, EntityPlayer player){
		return false;
	}
}