package net.railsofwar.row.common;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;
import net.railsofwar.row.common.math.RotationHelper;
import org.apache.commons.lang3.tuple.Triple;

import java.util.ArrayList;

public interface Structure{
	// Block offset relative to anchor block,
	// Block to place
	// Should base be solid
	ArrayList<Triple<BlockPos, Block, Boolean>> getStructure(boolean mirrored);

	default boolean checkStructure(World world, BlockPos anchor, EnumDirectionSWNE dir, boolean mirrored){
		for(Triple<BlockPos, Block, Boolean> triple : getStructure(mirrored)){
			BlockPos pos = RotationHelper.rotateByDir(triple.getLeft(), anchor, dir);
			if(!(world.isAirBlock(pos) || world.getBlockState(pos).getBlock().isReplaceable(world, pos))
					|| (!world.getBlockState(pos.down()).getBlock().isSideSolid(world.getBlockState(pos.down()), world, pos.down(), EnumFacing.UP) && triple.getRight()))
				return false;
		}
		return true;
	}

	default void placeStructure(World world, BlockPos anchor, EnumDirectionSWNE dir, boolean mirrored){
		for(Triple<BlockPos, Block, Boolean> triple : getStructure(mirrored)){
			BlockPos pos = RotationHelper.rotateByDir(triple.getLeft(), anchor, dir);
			IBlockState state = triple.getMiddle().getDefaultState();
			world.setBlockState(pos, state, 3);
			triple.getMiddle().onBlockPlacedBy(world, pos, state, null, null);
		}
	}
}
