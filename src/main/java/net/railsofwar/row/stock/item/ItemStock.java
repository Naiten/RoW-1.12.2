package net.railsofwar.row.stock.item;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.stock.core.RollingStock;

import javax.annotation.Nullable;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

public class ItemStock extends Item{
	private final String name;
	private final List<String> tips;
	private final Class<? extends RollingStock> classStock;

	public ItemStock(String name, List<String> tips, Class<? extends RollingStock> classStock){
		super();
		this.name = name;
		this.tips = tips;
		this.classStock = classStock;
		setMaxStackSize(1);
		setMaxDamage(0);
		setRegistryName("itemStock"+this.name);
		setCreativeTab(RoW.TAB_ROW);
	}

	@Override
	public String getUnlocalizedName(){
		return "entity." + this.name;
	}

	@Override
	public String getUnlocalizedName(ItemStack stack)
	{
		return "entity." + this.name;
	}

	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ){
		if(!world.isRemote && facing == EnumFacing.UP){
			try{
				RollingStock stock = classStock.getConstructor(World.class).newInstance(world);
				stock.setPositionAndRotation(pos.getX()+.5f, pos.getY()+12f/16 + 8f/16, pos.getZ()+.5f, player.rotationYaw, 0f);
				stock.getFrame().forceRotations(player.rotationYaw, 0f);
				world.spawnEntity(stock);
				return EnumActionResult.SUCCESS;
			}catch(InstantiationException|IllegalAccessException|InvocationTargetException|NoSuchMethodException e){
				e.printStackTrace();
			}
		}
		return EnumActionResult.PASS;
	}


	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> list, ITooltipFlag flagIn){
		if(!this.tips.isEmpty())
			for(String string : this.tips)
				if(!string.equals(""))
					list.add(TextFormatting.GRAY.toString()+string);
	}

	public String getName(){
		return name;
	}
}