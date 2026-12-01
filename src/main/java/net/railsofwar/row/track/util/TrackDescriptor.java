package net.railsofwar.row.track.util;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;
import net.railsofwar.row.common.math.RotationHelper;
import net.railsofwar.row.track.RoWTracks;
import net.railsofwar.row.track.enumeration.EnumRailway;
import net.railsofwar.row.track.enumeration.EnumTrackShape;
import net.railsofwar.row.track.enumeration.EnumTrackState;
import net.railsofwar.row.track.tileentity.TileTrackSWNE;
import org.apache.commons.lang3.tuple.Triple;

import java.util.ArrayList;

public class TrackDescriptor{
	private final BlockPos position;
	private final EnumRailway railway;
	private final EnumTrackShape shape;
	private final int scalarA;
	private final int scalarB;
	private final boolean mirrored;
	private final EnumTrackState trackState;
	private final EnumDirectionSWNE direction;

	public TrackDescriptor(BlockPos position, EnumRailway railway, EnumTrackShape shape, int scalarA, int scalarB, boolean mirrored, EnumTrackState trackState, EnumDirectionSWNE direction){
		this.position = position;
		this.railway = railway;
		this.shape = shape;
		this.scalarA = scalarA;
		this.scalarB = scalarB;
		this.mirrored = mirrored;
		this.trackState = trackState;
		this.direction = direction;
	}

	public void place(World world){
		ArrayList<Triple<BlockPos, Block, Boolean>> structure = UtilTrackStructure.getStructure(shape, railway, scalarA, scalarB, mirrored);
		if(world.isRemote){
			UtilTrackStructure.checkStructureAndMark(structure, world, position, direction);
			return;
		}
		if(!UtilTrackStructure.checkStructure(structure, world, position, direction)) return;
		for(Triple<BlockPos, Block, Boolean> triple : structure){
			BlockPos pos = RotationHelper.rotateByDir(triple.getLeft(), position, direction);
			IBlockState state = triple.getMiddle().getDefaultState();
			world.setBlockState(pos, state, 11);
			triple.getMiddle().onBlockPlacedBy(world, pos, state, null, null);
			RoWTracks.getTrackManager(world).addPart(world, position, pos);
		}
		TileTrackSWNE tile = (TileTrackSWNE) world.getTileEntity(position);
		if(tile != null){
			tile.direction = direction;
			tile.mirrored = mirrored;
			tile.shape = shape;
			tile.scalarA = scalarA;
			tile.scalarB = scalarB;
			tile.railway = railway;
			tile.trackState = trackState;
			world.notifyBlockUpdate(position, world.getBlockState(position), world.getBlockState(position), 11);
			RoWTracks.getTrackManager(world).markDirty();
		}
	}
}
