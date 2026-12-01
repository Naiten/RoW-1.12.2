package net.railsofwar.row.industry.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;

public class BlockCanisterPallet extends Block{
	private String name;

	public BlockCanisterPallet(String name){
		super(Material.WOOD);
		this.name = name;
		setRegistryName("block"+name);
		setUnlocalizedName(RoW.modID+".block"+this.name);
		setCreativeTab(RoW.TAB_ROW);
	}

/*	@Override
	protected BlockStateContainer createBlockState(){
		IProperty[] listedProperties = new IProperty[0];
		IUnlistedProperty[] unlistedProperties =
				new IUnlistedProperty[]{
						OBJModel.OBJProperty.INSTANCE,
						shape,
						scalarA,
						mirrored,
						railway,
						trackState,
						seed};
		return new ExtendedBlockState(this, listedProperties, unlistedProperties);
	}*/

	/*@Override
	public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos){
		IExtendedBlockState extendedState = (IExtendedBlockState) state;
		EnumTrackShape shape = EnumTrackShape.STRAIGHT;
		int scalarA = 8;
		boolean mirrored = false;
		EnumRailway railway = EnumRailway.RW750REGULAR;
		EnumTrackState trackState = EnumTrackState.MARKUP;
		int seed = pos.getX() % 16 * 10000 + pos.getY() % 16 * 100 + pos.getZ() % 16;
		TileTrackBase track = (TileTrackBase) world.getTileEntity(pos);
		if(track != null){
			if(track.shape != null) shape = track.shape;
			scalarA = track.scalarA;
			mirrored = track.mirrored;
			if(track.railway != null) railway = track.railway;
			if(track.trackState != null) trackState = track.trackState;
		}
		return extendedState
				.withProperty(BlockCanisterTray.shape, shape)
				.withProperty(BlockCanisterTray.scalarA, scalarA)
				.withProperty(BlockCanisterTray.mirrored, mirrored)
				.withProperty(BlockCanisterTray.railway, railway)
				.withProperty(BlockCanisterTray.trackState, trackState)
				.withProperty(BlockCanisterTray.seed, seed);
	}*/

	public String getName(){
		return name;
	}

	@Override
	public boolean hasTileEntity(IBlockState state){
		return false;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state){
		return null;
	}

/*	@Override
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, World worldIn, BlockPos pos){
		return hitBox;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World worldIn, BlockPos pos){
		return selBox.offset(pos);
	}*/

	/*----- RENDERING STUFF -----*/

	@Override
	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getBlockLayer(){
		return BlockRenderLayer.CUTOUT; // Исправляет белые пиксели при отрисовке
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

	@Override
	public EnumBlockRenderType getRenderType(IBlockState state){
		return EnumBlockRenderType.MODEL;
	}
}
