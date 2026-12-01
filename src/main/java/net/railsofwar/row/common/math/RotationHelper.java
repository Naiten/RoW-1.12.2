package net.railsofwar.row.common.math;

import net.minecraft.util.math.BlockPos;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;

import javax.vecmath.Vector3f;

public class RotationHelper{

	public static int[] rotateByDir(int x, int z, EnumDirectionSWNE dir){
		switch(dir){
			case SOUTH: return new int[]{x, z};
			case WEST: return new int[]{-z, x};
			case NORTH: return new int[]{-x, -z};
			default: return new int[]{z, -x};
		}
	}

	public static float[] rotateByDir(float x, float z, EnumDirectionSWNE dir){
		switch(dir){
			case SOUTH: return new float[]{x, z};
			case WEST: return new float[]{-z, x};
			case NORTH: return new float[]{-x, -z};
			default: return new float[]{z, -x};
		}
	}

	public static Vector3f rotateByDir(Vector3f vec, EnumDirectionSWNE dir){
		switch(dir){
			case SOUTH: return vec;
			case WEST: return new Vector3f(-vec.z, vec.y, vec.x);
			case NORTH: return new Vector3f(-vec.x, vec.y, -vec.z);
			default: return new Vector3f(vec.z, vec.y, -vec.x);
		}
	}

	public static BlockPos rotateByDir(BlockPos pos, BlockPos anchor, EnumDirectionSWNE dir){
		return rotateByDir(pos, dir).add(anchor.getX(), anchor.getY(), anchor.getZ());
	}

	public static BlockPos rotateByDir(BlockPos pos, EnumDirectionSWNE dir){
		switch(dir){
			case SOUTH: return pos;
			case WEST: return new BlockPos(-pos.getZ(), pos.getY(), pos.getX());
			case NORTH: return new BlockPos(-pos.getX(), pos.getY(), -pos.getZ());
			default: return new BlockPos(pos.getZ(), pos.getY(), -pos.getX());
		}
	}
}
