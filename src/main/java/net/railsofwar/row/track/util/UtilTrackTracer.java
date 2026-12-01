package net.railsofwar.row.track.util;

import net.minecraft.util.math.BlockPos;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;
import net.railsofwar.row.track.enumeration.EnumGauge;
import net.railsofwar.row.track.enumeration.EnumTrackShape;

import java.util.ArrayList;
import java.util.List;

public class UtilTrackTracer{

	public static List<BlockPos> traceTrack(EnumTrackShape shape, int length, EnumGauge gauge, EnumDirectionSWNE direction){
		ArrayList<BlockPos> result = new ArrayList<>();
		if(length <= 1) return result;
		for(int i = 1; i <= length; i++){
			result.add(rotXZByY(0, i, direction));
		}
		return result;
	}

	public static BlockPos rotXZByY(int x, int z, EnumDirectionSWNE direction){
		switch(direction){
			case WEST:
				return new BlockPos(-z, 0, x);
			case NORTH:
				return new BlockPos(-x, 0, -z);
			case EAST:
				return new BlockPos(z, 0, -x);
			default:
				return new BlockPos(x, 0, z);
		}
	}
}
