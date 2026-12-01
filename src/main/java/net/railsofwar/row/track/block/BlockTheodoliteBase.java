package net.railsofwar.row.track.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.model.obj.OBJModel;
import net.minecraftforge.common.property.ExtendedBlockState;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.track.block.property.PropertyTrackMirrored;
import net.railsofwar.row.track.block.property.PropertyTrackScalarA;
import net.railsofwar.row.track.block.property.PropertyTrackShape;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import net.railsofwar.row.track.tileentity.TileTheodolite;

public class BlockTheodoliteBase extends Block{
	private String name;

	public static final PropertyTrackShape shape = new PropertyTrackShape();
	public static final PropertyTrackScalarA scalarA = new PropertyTrackScalarA();
	public static final PropertyTrackMirrored mirrored = new PropertyTrackMirrored();

	public BlockTheodoliteBase(String name){
		super(Material.WOOD);
		this.name = name;
		setRegistryName(name);
		setUnlocalizedName(RoW.modID+"."+this.name);
		setCreativeTab(CreativeTabs.TRANSPORTATION);
	}

	@Override
	protected BlockStateContainer createBlockState(){
		IProperty[] listedProperties = new IProperty[0];
		IUnlistedProperty[] unlistedProperties =
				new IUnlistedProperty[]{
						OBJModel.OBJProperty.INSTANCE,
						shape,
						scalarA,
						mirrored};
		return new ExtendedBlockState(this, listedProperties, unlistedProperties);
	}

	@Override
	public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos){
		if(!(state instanceof IExtendedBlockState)) return state;
		IExtendedBlockState extendedState = (IExtendedBlockState) state;
		EnumTrackShape shape = EnumTrackShape.STRAIGHT;
		int scalarA = 8;
		boolean mirrored = false;
		TileTheodolite theodolite = (TileTheodolite) world.getTileEntity(pos);
		if(theodolite != null){
			if(theodolite.shape != null) shape = theodolite.shape;
			scalarA = theodolite.scalarA;
			mirrored = theodolite.mirrored;
		}
		return extendedState
				.withProperty(BlockTheodoliteBase.shape, shape)
				.withProperty(BlockTheodoliteBase.scalarA, scalarA)
				.withProperty(BlockTheodoliteBase.mirrored, mirrored);
	}

	public String getName(){
		return name;
	}

	@Override
	public boolean hasTileEntity(IBlockState state){
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state){
		return new TileTheodolite();
	}

	/*----- RENDERING STUFF -----*/

	@Override
	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getBlockLayer(){
		return BlockRenderLayer.TRANSLUCENT;
	}

	@Override
	public EnumBlockRenderType getRenderType(IBlockState state){
		return EnumBlockRenderType.ENTITYBLOCK_ANIMATED;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean shouldSideBeRendered(IBlockState blockState, IBlockAccess worldIn, BlockPos pos, EnumFacing side){
		return true;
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
