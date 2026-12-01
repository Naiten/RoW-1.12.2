package net.railsofwar.row.track.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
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
import net.railsofwar.row.track.block.property.*;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import net.railsofwar.row.track.enumeration.EnumTrackState;
import net.railsofwar.row.track.tileentity.TileTrackSWNE;
import net.railsofwar.row.track.util.TrackModelPart;
import net.railsofwar.row.track.util.UtilTrackGeometry;

public abstract class BlockTrackBase extends Block{
	private String name;
	public static final AxisAlignedBB selBox = new AxisAlignedBB(0/16D, 0/16D, 0/16D, 16/16D, 5/16D, 16/16D);
	public static final AxisAlignedBB hitBox = new AxisAlignedBB(0/16D, 0/16D, 0/16D, 16/16D, 5/16D, 16/16D);

	public static final PropertyTrackShape shape = new PropertyTrackShape();
	public static final PropertyTrackScalarA scalarA = new PropertyTrackScalarA();
	public static final PropertyTrackScalarB scalarB = new PropertyTrackScalarB();
	public static final PropertyTrackMirrored mirrored = new PropertyTrackMirrored();
	public static final PropertyTrackRailway railway = new PropertyTrackRailway();
	public static final PropertyTrackState trackState = new PropertyTrackState();
	public static final PropertyTrackSeed seed = new PropertyTrackSeed();
	public static final PropertyTrackModelPart part = new PropertyTrackModelPart();

	public BlockTrackBase(String name){
		super(Material.IRON);
		this.name = name;
		setRegistryName(name);
		setUnlocalizedName(RoW.modID+"."+this.name);
		setHardness(2.5F);
		setResistance(5F);
	}

	@Override
	protected BlockStateContainer createBlockState(){
		IProperty[] listedProperties = new IProperty[0];
		IUnlistedProperty[] unlistedProperties =
				new IUnlistedProperty[]{
						OBJModel.OBJProperty.INSTANCE,
						shape,
						scalarA,
						scalarB,
						mirrored,
						railway,
						trackState,
						seed,
						part};
		return new ExtendedBlockState(this, listedProperties, unlistedProperties);
	}

	@Override
	public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos){
		if(!(state instanceof IExtendedBlockState) || world == null || pos == null) return state;
		IExtendedBlockState extendedState = (IExtendedBlockState) state;
		EnumTrackShape shape = EnumTrackShape.STRAIGHT;
		int scalarA = 8, scalarB = 0;
		boolean mirrored = false;
		EnumRailway railway = EnumRailway.RW750REGULAR;
		EnumTrackState trackState = EnumTrackState.MARKUP;
		int seed = UtilTrackGeometry.getSeed(pos);
		TileTrackSWNE track = (TileTrackSWNE) world.getTileEntity(pos);
		if(track != null){
			if(track.shape != null) shape = track.shape;
			scalarA = track.scalarA;
			scalarB = track.scalarB;
			mirrored = track.mirrored;
			if(track.railway != null) railway = track.railway;
			if(track.trackState != null) trackState = track.trackState;
			TrackModelPart modelPart = new TrackModelPart(track, pos);
			return extendedState
					.withProperty(BlockTrackBase.shape, shape)
					.withProperty(BlockTrackBase.scalarA, scalarA)
					.withProperty(BlockTrackBase.scalarB, scalarB)
					.withProperty(BlockTrackBase.mirrored, mirrored)
					.withProperty(BlockTrackBase.railway, railway)
					.withProperty(BlockTrackBase.trackState, trackState)
					.withProperty(BlockTrackBase.seed, seed)
					.withProperty(BlockTrackBase.part, modelPart);
		}
		return state;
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
		return null;
	}

	@Override
	public boolean isSideSolid(IBlockState base_state, IBlockAccess world, BlockPos pos, EnumFacing side){
		return false;
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos){
		return hitBox;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return BlockTrackBase.hitBox;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World worldIn, BlockPos pos){
		return selBox.offset(pos);
	}

	@Override
	public BlockFaceShape getBlockFaceShape(IBlockAccess worldIn, IBlockState state, BlockPos pos, EnumFacing face){
		return BlockFaceShape.UNDEFINED;
	}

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
