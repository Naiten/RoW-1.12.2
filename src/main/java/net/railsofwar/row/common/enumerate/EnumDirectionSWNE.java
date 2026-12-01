package net.railsofwar.row.common.enumerate;

import com.google.common.collect.Maps;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;

import javax.annotation.Nullable;
import javax.vecmath.Vector3f;
import java.util.Map;

public enum EnumDirectionSWNE{
	SOUTH(0, 2, "south"),
	WEST(1, 3, "west"),
	NORTH(2, 0, "north"),
	EAST(3, 1, "east");

	/**
	 * Ordering index for S-W-N-E
	 */
	private final int index;
	/**
	 * Index of the opposite outlet in the VALUES array
	 */
	private final int opposite;
	private final String name;
	/**
	 * All facings in S-W-N-E order
	 */
	private static final EnumDirectionSWNE[] VALUES = new EnumDirectionSWNE[4];
	/**
	 * Map containing names and outlets in N-S-W-E order
	 */
	private static final Map<String, EnumDirectionSWNE> NAME_LOOKUP = Maps.<String, EnumDirectionSWNE>newHashMap();

	private EnumDirectionSWNE(int indexIn, int oppositeIn, String nameIn){
		this.index = indexIn;
		this.opposite = oppositeIn;
		this.name = nameIn;
	}

	public String toString(){
		return this.name;
	}

	public String getName(){
		return this.name;
	}

	public int getIndex(){
		return this.index;
	}

	public float getAzimuth(){
		return this.index*90F;
	}

	public Vec3i ort(int l){
		switch(this){
			case WEST: return new BlockPos(-l, 0, 0);
			case NORTH: return new BlockPos(0, 0, -l);
			case EAST: return new BlockPos(l, 0, 0);
			default: return new BlockPos(0, 0, l);
		}
	}

	public Vector3f ort(float l){
		switch(this){
			case WEST: return new Vector3f(-l, 0, 0);
			case NORTH: return new Vector3f(0, 0, -l);
			case EAST: return new Vector3f(l, 0, 0);
			default: return new Vector3f(0, 0, l);
		}
	}

	public static EnumDirectionSWNE getFront(int index){
		int i = index%values().length;
		return VALUES[i<0?i+values().length:i];
	}

	public EnumDirectionSWNE getCCW(){
		return getFront(this.index-1);
	}

	public EnumDirectionSWNE getCW(){
		return getFront(this.index+1);
	}

	public EnumDirectionSWNE getOpposite(){
		return getFront(this.opposite);
	}

	public static EnumDirectionSWNE fromAngle(double angle){
		angle = angle%360;
		if(angle < 0) angle += 360;
		return getFront(MathHelper.floor((angle*4/360.0D)+0.5D)&3);
	}

	@Nullable
	public static EnumDirectionSWNE byName(@Nullable String name){
		return name == null ? null : NAME_LOOKUP.get(name.toLowerCase());
	}

	public static EnumDirectionSWNE byNameSafely(@Nullable String name){
		return name == null ? SOUTH : NAME_LOOKUP.get(name.toLowerCase());
	}

	static{
		for(EnumDirectionSWNE outlet : values()){
			VALUES[outlet.index] = outlet;
			NAME_LOOKUP.put(outlet.getName().toLowerCase(), outlet);
		}
	}
}