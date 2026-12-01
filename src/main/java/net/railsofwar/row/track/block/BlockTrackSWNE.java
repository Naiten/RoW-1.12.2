package net.railsofwar.row.track.block;

import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.model.obj.OBJModel;
import net.minecraftforge.common.property.ExtendedBlockState;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;
import net.railsofwar.row.stock.item.ItemPrybar;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.block.property.PropertyTrackDirectionSWNE;
import net.railsofwar.row.track.enumeration.EnumDiagonal;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import net.railsofwar.row.track.tileentity.TileTrackSWNE;
import net.railsofwar.row.track.util.UtilTrackGeometry;

public class BlockTrackSWNE extends BlockTrackBase{

	public static final PropertyTrackDirectionSWNE direction = new PropertyTrackDirectionSWNE();

	public BlockTrackSWNE(String name){
		super(name);
	}

	@Override
	protected BlockStateContainer createBlockState(){
		IProperty[] listedProperties = new IProperty[0];
		IUnlistedProperty[] unlistedProperties =
				new IUnlistedProperty[]{
						OBJModel.OBJProperty.INSTANCE,
						shape,
						mirrored,
						scalarA,
						scalarB,
						railway,
						trackState,
						seed,
						part,
						direction};
		return new ExtendedBlockState(this, listedProperties, unlistedProperties);
	}

	@Override
	public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos){
		if(!(state instanceof IExtendedBlockState)) return state;
		EnumDirectionSWNE dir = EnumDirectionSWNE.SOUTH;
		TileTrackSWNE track = (TileTrackSWNE) world.getTileEntity(pos);
		if(track != null && track.direction != null) dir = track.direction;
		return ((IExtendedBlockState) super.getExtendedState(state, world, pos))
				.withProperty(BlockTrackSWNE.direction, dir);
	}

	@Override
	public void breakBlock(World world, BlockPos pos, IBlockState state){
		super.breakBlock(world, pos, state);
		if(!world.isRemote) RoWTracks.getTrackManager(world).removePiece(world, pos);
	}

	@Override
	public boolean removedByPlayer(IBlockState state, World world, BlockPos pos, EntityPlayer player, boolean willHarvest){
		this.onBlockHarvested(world, pos, state, player);
		return world.setBlockState(pos, net.minecraft.init.Blocks.AIR.getDefaultState(), world.isRemote ? 11 : 3);
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ){
		if(hand == EnumHand.OFF_HAND) return false;
		ItemStack heldItem = player.getHeldItem(hand);
		// TileEntity and directions debug
		if(!world.isRemote && heldItem.getItem() instanceof ItemPrybar){
			TileTrackSWNE tile = (TileTrackSWNE) world.getTileEntity(pos);
			if(tile != null){
				tile.railway = EnumRailway.byIndex(tile.railway.getIndex()+1);
				world.notifyBlockUpdate(pos, state, world.getBlockState(pos), 3);
				return false;
			}
		}
		if(heldItem.isEmpty()){
			player.sendStatusMessage(new TextComponentString("-----"), false);
			if(world.isRemote) player.sendStatusMessage(new TextComponentString("client"), false);
			else player.sendStatusMessage(new TextComponentString("server"), false);
			TileTrackSWNE tile = (TileTrackSWNE) world.getTileEntity(pos);
			if(tile != null){
				EnumTrackShape shape1 = ((IExtendedBlockState) getExtendedState(state, world, pos)).getValue(BlockTrackBase.shape); ;
				int scalarA = ((IExtendedBlockState) getExtendedState(state, world, pos)).getValue(BlockTrackBase.scalarA);
				int scalarB = ((IExtendedBlockState) getExtendedState(state, world, pos)).getValue(BlockTrackBase.scalarB);
				player.sendStatusMessage(new TextComponentString("good tile"), false);
				player.sendStatusMessage(new TextComponentString("index: "+tile.direction.getIndex()), false);
				player.sendStatusMessage(new TextComponentString("direction: "+tile.direction.getName()), false);
				player.sendStatusMessage(new TextComponentString("seed: "+((IExtendedBlockState) getExtendedState(state, world, pos)).getValue(BlockTrackBase.seed)), false);
				player.sendStatusMessage(new TextComponentString("shape: "+shape1), false);
				player.sendStatusMessage(new TextComponentString("state: "+((IExtendedBlockState) getExtendedState(state, world, pos)).getValue(BlockTrackBase.trackState)), false);
				player.sendStatusMessage(new TextComponentString("scalarA: "+scalarA), false);
				player.sendStatusMessage(new TextComponentString("scalarB: "+scalarB), false);
				if(shape1 == EnumTrackShape.CIRCULAR || shape1 == EnumTrackShape.SWITCH_CIRCULAR){
					player.sendStatusMessage(new TextComponentString("radius: "+UtilTrackGeometry.getCircularRadius(scalarA, EnumDiagonal.byOrdinal(scalarB).getRadian())), false);
				}
				if(shape1 == EnumTrackShape.CIRCULAR){
					player.sendStatusMessage(new TextComponentString("length: "+UtilTrackGeometry.getCircularArc(scalarA, EnumDiagonal.byOrdinal(scalarB).getRadian())), false);
				}
				if(shape1 == EnumTrackShape.CIRCULAR){
					player.sendStatusMessage(new TextComponentString("spacer: "+UtilTrackGeometry.getCircularGap(scalarA+0.5F, EnumDiagonal.byOrdinal(scalarB).getRadian())), false);
				}
				player.sendStatusMessage(new TextComponentString("mirrored: "+((IExtendedBlockState) getExtendedState(state, world, pos)).getValue(BlockTrackBase.mirrored)), false);
				player.sendStatusMessage(new TextComponentString("railway: "+((IExtendedBlockState) getExtendedState(state, world, pos)).getValue(BlockTrackBase.railway)), false);
				player.sendStatusMessage(new TextComponentString("activated: "+tile.activated), false);
				player.sendStatusMessage(new TextComponentString("flag: "+(tile.activated^tile.mirrored)), false);
			}else{
				player.sendStatusMessage(new TextComponentString("null tile"), false);
			}
		}
		return false;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state){
		return new TileTrackSWNE();
	}
}