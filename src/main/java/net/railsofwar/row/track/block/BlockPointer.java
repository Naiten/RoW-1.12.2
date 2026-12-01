package net.railsofwar.row.track.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;
import net.railsofwar.row.common.math.RotationHelper;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import net.railsofwar.row.track.tileentity.TilePointer;
import net.railsofwar.row.track.tileentity.TileTrackSWNE;
import net.railsofwar.row.track.util.UtilTrackGeometry;

import static net.railsofwar.row.track.util.UtilTrackGeometry.ANGLE45;

public class BlockPointer extends Block{

	public BlockPointer(){
		super(Material.IRON);
		setRegistryName("blockPointer");
		setUnlocalizedName(RoW.modID+"."+"blockPointer");
		setCreativeTab(RoW.TAB_ROW);
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ){
		if(!world.isRemote){
			TilePointer tile = (TilePointer) world.getTileEntity(pos);
			if(tile != null && tile.attached){
				int[] d = RotationHelper.rotateByDir((int) tile.offset, 2, tile.direction);
				BlockPos p = pos.add(d[0], 0, d[1]);
				if(world.getBlockState(p).getBlock() instanceof BlockTrackSWNE){
					TileTrackSWNE track = (TileTrackSWNE) world.getTileEntity(p);
					if(track != null){
						if(track.progress != 0 && track.progress != 20) return true;
						track.activated = !track.activated;
						world.notifyBlockUpdate(p, state, world.getBlockState(p), 3);
						return true;
					}
				}
			}
		}
		return true;
	}

	@Override
	public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack){
		if(world.isRemote) return;
		TilePointer tile = (TilePointer) world.getTileEntity(pos);
		if(tile != null){
			tile.direction = EnumDirectionSWNE.fromAngle(placer.rotationYaw);
			if(tile.direction == null) tile.direction = EnumDirectionSWNE.SOUTH;
			int[] d = RotationHelper.rotateByDir(0, 2, tile.direction);
			BlockPos p = new BlockPos(pos.getX()+d[0], pos.getY(), pos.getZ()+d[1]);
			if(world.getBlockState(p).getBlock() instanceof BlockTrackGag
					|| world.getBlockState(p).getBlock() instanceof BlockTrackBase){
				BlockPos master = RoWTracks.getTrackManager(world).getPieceOrigin(p);
				IBlockState blockState = world.getBlockState(master);
				IBlockState tryState = RoWTracks.blockTrackSWNE.getExtendedState(blockState, world, master);
				if(!(tryState instanceof IExtendedBlockState)) return;
				IExtendedBlockState exState = (IExtendedBlockState) tryState;
				EnumRailway railway = exState.getValue(BlockTrackBase.railway);
				EnumTrackShape shape = exState.getValue(BlockTrackBase.shape);
				if(shape != EnumTrackShape.SWITCH_CIRCULAR && shape != EnumTrackShape.SWITCH_WYE) return;
				int scalar = exState.getValue(BlockTrackBase.scalarA);
				int height1 = UtilTrackGeometry.getSwitchPointerBlock(railway, scalar+0.5f, ANGLE45);
				boolean flag1 = false, flag2 = false;
				float height2 = UtilTrackGeometry.getSwitchPointerHeight(railway, scalar+0.5f, ANGLE45);
				float offset = height2-(height1+0.5f);
				if(height1 > 0){
					int[] d2 = RotationHelper.rotateByDir(+height1, 2, tile.direction);
					int[] d3 = RotationHelper.rotateByDir(-height1, 2, tile.direction);
					BlockPos p2 = new BlockPos(pos.getX()+d2[0], pos.getY(), pos.getZ()+d2[1]);
					BlockPos p3 = new BlockPos(pos.getX()+d3[0], pos.getY(), pos.getZ()+d3[1]);
					flag1 = master.equals(p2) || master.equals(p3);
					flag2 = master.equals(p2);
				}else if(world.getBlockState(p).getBlock() instanceof BlockTrackSWNE){
					TileTrackSWNE track = (TileTrackSWNE) world.getTileEntity(p);
					if(track != null){
						int i = (tile.direction.getIndex()-track.direction.getIndex())%4;
						i += i < 0 ? 4 : 0;
						flag1 = true;
						flag2 = i == 3;
					}
				}
				if(flag1){
					if(flag2){
						tile.attached = true;
						tile.mirrored = offset < 0;
						tile.offset = height2;
					}else{
						tile.right = true;
						tile.attached = true;
						tile.mirrored = offset > 0;
						tile.offset = -height2;
					}
				}
			}
			world.notifyBlockUpdate(pos, state, state, 3);
		}
	}

	@Override
	public boolean hasTileEntity(IBlockState state){
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state){
		return new TilePointer();
	}

	/*----- RENDERING STUFF -----*/

	@Override
	public BlockFaceShape getBlockFaceShape(IBlockAccess worldIn, IBlockState state, BlockPos pos, EnumFacing face){
		return BlockFaceShape.UNDEFINED;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getBlockLayer(){
		return BlockRenderLayer.CUTOUT;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean shouldSideBeRendered(IBlockState blockState, IBlockAccess worldIn, BlockPos pos, EnumFacing side){
		return true;
	}

	@Override
	public boolean isBlockNormalCube(IBlockState blockState){
		return false;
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
		return false;
	}

	@Override
	public EnumBlockRenderType getRenderType(IBlockState state){
		return EnumBlockRenderType.ENTITYBLOCK_ANIMATED;
	}
}
