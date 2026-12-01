package net.railsofwar.row.track.item;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.common.Structure;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;
import net.railsofwar.row.common.math.RotationHelper;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.block.BlockTrackBase;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import net.railsofwar.row.track.enumeration.EnumTrackState;
import net.railsofwar.row.track.tileentity.TileTrackBase;
import net.railsofwar.row.track.tileentity.TileTrackSWNE;
import net.railsofwar.row.track.util.UtilTrackStructure;
import org.apache.commons.lang3.tuple.Triple;
import scala.collection.parallel.ParIterableLike;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ItemTrack extends Item implements Structure{
	private final EnumTrackShape shape;
	private final int scalarA;
	private final int scalarB;
	private final boolean canBeMirrored;
	private final BlockTrackBase track;
	private final EnumRailway railway;

	// todo add array of blockPos for the structure compatibility || implement structure interface?

	public ItemTrack(BlockTrackBase block, EnumTrackShape shape, int scalarA, int scalarB, boolean canBeMirrored, EnumRailway railway){
		super();
		this.track = block;
		this.shape = shape;
		this.scalarA = scalarA;
		this.scalarB = scalarB;
		this.canBeMirrored = canBeMirrored;
		this.railway = railway;
		setCreativeTab(RoW.TAB_ROW);
		setMaxStackSize(1);
		setMaxDamage(0);
        setRegistryName("itemTrack" + railway.getName() + shape.getName().substring(0, 1).toUpperCase() + shape.getName().substring(1) + scalarA);
        setUnlocalizedName(RoW.modID + "." + "itemTrack" + railway.getName() + shape.getName().substring(0, 1).toUpperCase() + shape.getName().substring(1));
	}

	public ItemTrack(BlockTrackBase block, EnumTrackShape shape, int scalarA, int scalarB, EnumRailway railway){
		this(block, shape, scalarA, scalarB, false, railway);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> list, ITooltipFlag flagIn){
		if(shape == EnumTrackShape.TURNTABLE){
			list.add(TextFormatting.GRAY.toString()+"Right-click to rotate the turntable once placed");
			list.add(TextFormatting.GRAY.toString()+"Shift + right-click to rotate in opposite direction");
		}
	}

	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ){
		if(!world.isRemote && side == EnumFacing.UP){
			BlockPos trackPos = pos.up();
			EnumDirectionSWNE dir = EnumDirectionSWNE.fromAngle(player.rotationYaw-45f*(shape == EnumTrackShape.DIAGONAL ? 1f : 0f));
			boolean mirrored = false;
			if(canBeMirrored){
				float azimuth = EnumDirectionSWNE.fromAngle(player.rotationYaw).getAzimuth();
				mirrored = (MathHelper.wrapDegrees(player.rotationYaw-azimuth) < 0);
			}
			if(!checkStructure(world, trackPos, dir, mirrored)){
				player.sendStatusMessage(new TextComponentString("Can't place this track here"), false);
				return EnumActionResult.FAIL;
			}
			placeStructure(world, trackPos, dir, mirrored);
			TileTrackBase tile = (TileTrackBase) world.getTileEntity(trackPos);
			if(tile != null){
				if(tile instanceof TileTrackSWNE)
					((TileTrackSWNE)tile).direction = dir;
				tile.mirrored = mirrored;
				tile.shape = shape;
				tile.scalarA = scalarA;
				tile.scalarB = scalarB;
				tile.railway = railway;
				tile.trackState = EnumTrackState.WORKING;
				world.notifyBlockUpdate(pos, world.getBlockState(trackPos), world.getBlockState(trackPos), 11);
				RoWTracks.getTrackManager(world).markDirty();
				return EnumActionResult.SUCCESS;
			}

			/* theodolite code
			if(false && baseMat.isSolid() && (bottomMat.isReplaceable() || world.isAirBlock(pos))
					&& (topMat.isReplaceable() || world.isAirBlock(pos.up()))){
				IBlockState stateBottom = RoWTracks.blockTheodoliteBase.getStateForPlacement(world, pos, facing, hitX, hitY, hitZ, 0, player);
				world.setBlockState(pos, stateBottom, 3);
				RoWTracks.blockTheodoliteBase.onBlockPlacedBy(world, pos, stateBottom, player, stack);
				IBlockState stateTop = RoWTracks.blockTheodoliteTop.getStateForPlacement(world, pos.up(), facing, hitX, hitY, hitZ, 0, player);
				world.setBlockState(pos.up(), stateTop, 3);
				RoWTracks.blockTheodoliteTop.onBlockPlacedBy(world, pos.up(), stateTop, player, stack);
				TileTheodolite tile = (TileTheodolite) world.getTileEntity(pos);
				if(tile != null){
					if(canBeMirrored){
						float azimuth = EnumDirectionSWNE.fromAngle(player.rotationYaw).getAzimuth();
						tile.mirrored = (MathHelper.wrapDegrees(player.rotationYaw - azimuth) < 0);
					}
					tile.shape = shape;
					tile.scalarA = scalarA;
					world.notifyBlockUpdate(pos, stateBottom, stateBottom, 3);
					return EnumActionResult.SUCCESS;
				}
			}
			*/
		}
		return EnumActionResult.PASS;
	}

	@Override
	public void placeStructure(World world, BlockPos anchor, EnumDirectionSWNE dir, boolean mirrored){
		ArrayList<Triple<BlockPos, Block, Boolean>> structure = getStructure(mirrored);
//		for(Triple<BlockPos, Block, Boolean> triple : structure)
		for(int i = 0; i <= structure.size()-1; i++)
		{
			Triple<BlockPos, Block, Boolean> triple = structure.get(i);
			BlockPos pos = RotationHelper.rotateByDir(triple.getLeft(), anchor, dir);
			IBlockState state = triple.getMiddle().getDefaultState();
			world.setBlockState(pos, state, 11);
			triple.getMiddle().onBlockPlacedBy(world, pos, state, null, null);
			RoWTracks.getTrackManager(world).addPart(world, anchor, pos);
			Minecraft.getMinecraft().renderGlobal.notifyBlockUpdate(
					world, pos, state, state, 11);
		}
//		BlockPos min = structure.get(0).getLeft();
//		BlockPos max = structure.get(structure.size()-1).getLeft();
//		//world.markBlockRangeForRenderUpdate(min, max);
//		if(world.isRemote){
//			Minecraft.getMinecraft().renderGlobal.notifyBlockUpdate(
//				min.getX(), min.getY(), min.getZ(), max.getX(), max.getY(), max.getZ(), true);
//		}
	}

	@Override
	public ArrayList<Triple<BlockPos, Block, Boolean>> getStructure(boolean mirrored){
        return UtilTrackStructure.getStructure(this.shape, this.railway, this.scalarA, this.scalarB, mirrored);
	}

	public String getName(){
		return "itemTrack"+shape.getName().substring(0, 1).toUpperCase()+shape.getName().substring(1)+scalarA;
	}

	public EnumTrackShape getShape(){
		return shape;
	}

	public BlockTrackBase getTrack(){
		return track;
	}

	public EnumRailway getRailway(){
		return railway;
	}
}