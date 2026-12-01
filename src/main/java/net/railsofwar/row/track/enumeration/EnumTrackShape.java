package net.railsofwar.row.track.enumeration;

import com.google.common.collect.Maps;

import javax.annotation.Nullable;
import java.util.Map;

public enum EnumTrackShape{
	STRAIGHT("straight"),
	DIAGONAL("diagonal"),
	CIRCULAR("circular"),
	PARALLEL("parallel"),
	DIAMOND_STRAIGHT("diamondStraight"),
	DIAMOND_DIAGONAL("diamondDiagonal"),
	DIAMOND_SHARP("diamondSharp"),
	SLOPE_STRAIGHT("slopeStraight"),
	SLOPE_DIAGONAL("slopeDiagonal"),
	SWITCH_CIRCULAR("switchCircular"),
	SWITCH_WYE("switchWye"),
	TURNTABLE("turntable");

	private static final EnumTrackShape[] VALUES = new EnumTrackShape[EnumTrackShape.values().length];
	private static final Map<String, EnumTrackShape> NAME_LOOKUP = Maps.newHashMap();

	private final String name;

	EnumTrackShape(String name){
		this.name = name;
	}

	public String getName(){
		return name;
	}

	public static EnumTrackShape byName(@Nullable String name){
		return name == null || NAME_LOOKUP.get(name.toLowerCase()) == null ? STRAIGHT : NAME_LOOKUP.get(name.toLowerCase());
	}

	public static EnumTrackShape byIndex(int index){
		return VALUES[index%values().length];
	}

	static{
		for(EnumTrackShape trackShape : values()){
			VALUES[trackShape.ordinal()] = trackShape;
			NAME_LOOKUP.put(trackShape.getName().toLowerCase(), trackShape);
		}
	}
}
