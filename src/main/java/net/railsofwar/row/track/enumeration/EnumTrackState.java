package net.railsofwar.row.track.enumeration;

import com.google.common.collect.Maps;

import javax.annotation.Nullable;
import java.util.Map;

public enum EnumTrackState{
	MARKUP("markup", 0),
	SLEEPERS("sleepers", 1),
	RAILS("rails", 2),
	WORKING("working", 3),
	DAMAGED("damaged", 4);

	private final String name;
	private final int index;

	private static final EnumTrackState[] VALUES = new EnumTrackState[5];
	private static final Map<String, EnumTrackState> NAME_LOOKUP = Maps.<String, EnumTrackState>newHashMap();

	EnumTrackState(String name, int index){
		this.name = name;
		this.index = index;
	}

	public String getName(){
		return name;
	}

	public int getIndex(){
		return index;
	}

	public static EnumTrackState byIndex(int index){
		return VALUES[index%values().length];
	}

	@Nullable
	public static EnumTrackState byName(@Nullable String name){
		return name == null ? null : NAME_LOOKUP.get(name.toLowerCase());
	}

	public static EnumTrackState byNameSafely(@Nullable String name){
		return name == null ? MARKUP : NAME_LOOKUP.get(name.toLowerCase());
	}

	static{
		for(EnumTrackState trackState : values()){
			VALUES[trackState.index] = trackState;
			NAME_LOOKUP.put(trackState.getName().toLowerCase(), trackState);
		}
	}
}
