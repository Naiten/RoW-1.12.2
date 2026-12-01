package net.railsofwar.row.track.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;

public class BlockTheodoliteTop extends Block{
	private String name;

	public BlockTheodoliteTop(String name){
		super(Material.WOOD);
		this.name = name;
		setRegistryName(name);
		setUnlocalizedName(RoW.modID+"."+this.name);
		setCreativeTab(CreativeTabs.TRANSPORTATION);
	}

	public String getName(){
		return name;
	}

	@Override
	public boolean hasTileEntity(IBlockState state){
		return false;
	}

	/*----- RENDERING STUFF -----*/

	@Override
	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getBlockLayer(){
		return BlockRenderLayer.CUTOUT;
	}

	@Override
	public EnumBlockRenderType getRenderType(IBlockState state){
		return EnumBlockRenderType.MODEL;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean shouldSideBeRendered(IBlockState blockState, IBlockAccess worldIn, BlockPos pos, EnumFacing side){
		return true;
	}

	@Override
	public boolean isCollidable(){
		return true; // Used by camera and click tracer, idk how to separate uses
	}

	@Override
	public boolean isBlockNormalCube(IBlockState blockState){
		return false; // С истиной будут ошибки гладкого освещения
	}

	@Override
	public boolean isFullBlock(IBlockState state){
		return false;
	}

	@Override
	public boolean isFullCube(IBlockState state){
		return false;
	}

	@Override
	public boolean isOpaqueCube(IBlockState blockState){
		return false; // С истиной соседние блоки будут иметь прозрачные стенки
	}
}
