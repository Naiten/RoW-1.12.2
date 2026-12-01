package net.railsofwar.row.track.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.model.obj.OBJModel;
import net.minecraftforge.common.property.ExtendedBlockState;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.block.property.PropertyTrackModelPart;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import net.railsofwar.row.track.enumeration.EnumTrackState;
import net.railsofwar.row.track.tileentity.TileTrackGag;
import net.railsofwar.row.track.tileentity.TileTrackSWNE;
import net.railsofwar.row.track.util.TrackModelPart;

import static net.railsofwar.row.common.math.RotationHelper.rotateByDir;

public class BlockTrackGag extends Block{

	public static final PropertyTrackModelPart part = new PropertyTrackModelPart();

	public BlockTrackGag(String name){
		super(Material.IRON);
		setRegistryName(name);
		setUnlocalizedName(RoW.modID+"."+name);
		setHardness(2.5F);
		setResistance(5F);
	}

	@Override
	protected BlockStateContainer createBlockState(){
		IProperty[] listedProperties = new IProperty[0];
		IUnlistedProperty[] unlistedProperties =
				new IUnlistedProperty[]{OBJModel.OBJProperty.INSTANCE, part};
		return new ExtendedBlockState(this, listedProperties, unlistedProperties);
	}

	@Override
	public IBlockState getExtendedState(IBlockState state, IBlockAccess w, BlockPos pos){
//		if(!(state instanceof IExtendedBlockState) || world == null || pos == null) return state;
		WorldClient world = Minecraft.getMinecraft().world;
		if(world == null || pos == null) return state;
		IExtendedBlockState extendedState = (IExtendedBlockState) state;
		Minecraft mc = Minecraft.getMinecraft();
		BlockPos masterPos = RoWTracks.getTrackManager(mc.world).getPieceOrigin(pos);

		if(masterPos != null && !world.isAirBlock(masterPos)) {
			TileTrackSWNE track = (TileTrackSWNE) world.getTileEntity(masterPos);
			if(track != null){
				TrackModelPart modelPart = new TrackModelPart(track, pos);
				float offsetX = pos.getX() - masterPos.getX();
				float offsetZ = pos.getZ() - masterPos.getZ();
				float[] rotatedOffset = rotateByDir(offsetX, offsetZ, track.direction);
				//System.out.println("" + offsetX + " " + offsetZ);
				return extendedState.withProperty(BlockTrackGag.part, modelPart);
			}
		}
		return state;
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		world.notifyBlockUpdate(pos, state, world.getBlockState(pos), 8);
		player.sendStatusMessage(new TextComponentString("updating 8"), false);
		return super.onBlockActivated(world, pos, state, player, hand, facing, hitX, hitY, hitZ);
	}

	@Override
	public void onBlockClicked(World worldIn, BlockPos pos, EntityPlayer playerIn) {
		super.onBlockClicked(worldIn, pos, playerIn);
	}

	@Override
	public void onBlockAdded(World worldIn, BlockPos pos, IBlockState state) {
		super.onBlockAdded(worldIn, pos, state);
	}

	@Override
	public void onBlockPlacedBy(World worldIn, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
		super.onBlockPlacedBy(worldIn, pos, state, placer, stack);
		worldIn.notifyBlockUpdate(pos, state, state, 3);
	}

	/***** Interactions *****/



	@Override
	public void breakBlock(World world, BlockPos pos, IBlockState state){
		super.breakBlock(world, pos, state);
		if(!world.isRemote){
			BlockPos masterPos = RoWTracks.getTrackManager(world).getPieceOrigin(pos);
			if(masterPos != null && !world.isAirBlock(masterPos)) {
				world.setBlockToAir(masterPos);
				world.notifyBlockUpdate(masterPos, world.getBlockState(masterPos), world.getBlockState(masterPos), 3);
			}
		}
	}

	@Override
	public boolean removedByPlayer(IBlockState state, World world, BlockPos pos, EntityPlayer player, boolean willHarvest){
		// vanilla code
		this.onBlockHarvested(world, pos, state, player);
		return world.setBlockState(pos, net.minecraft.init.Blocks.AIR.getDefaultState(), world.isRemote ? 11 : 3);
	}

	@Override
	public boolean isSideSolid(IBlockState base_state, IBlockAccess world, BlockPos pos, EnumFacing side){
		return false;
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos){
		return BlockTrackBase.hitBox;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World worldIn, BlockPos pos){
		return BlockTrackBase.selBox.offset(pos);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return BlockTrackBase.hitBox;
	}

	@Override
	public boolean hasTileEntity(IBlockState state){
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state){
		return new TileTrackGag();
	}

	@Override
	public BlockFaceShape getBlockFaceShape(IBlockAccess worldIn, IBlockState state, BlockPos pos, EnumFacing face){
		return BlockFaceShape.UNDEFINED;
	}

	/*----- RENDERING STUFF -----*/

	@Override
	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getBlockLayer(){
		return BlockRenderLayer.CUTOUT; // ?????????? ????? ??????? ??? ?????????
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean shouldSideBeRendered(IBlockState blockState, IBlockAccess worldIn, BlockPos pos, EnumFacing side){
		return true;
	}

	@Override
	public boolean isBlockNormalCube(IBlockState blockState){
		return false; // ? ??????? ????? ?????? ???????? ?????????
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
		return false; // ? ??????? ???????? ????? ????? ????? ?????????? ??????
	}

	@Override
	public EnumBlockRenderType getRenderType(IBlockState state){
		return EnumBlockRenderType.MODEL;
	}
}
