package net.railsofwar.row.track.block.property;

import net.minecraftforge.common.property.IUnlistedProperty;
import net.railsofwar.row.track.enumeration.EnumTrackState;

public class PropertyTrackState implements IUnlistedProperty<EnumTrackState>{
	@Override
	public String getName(){
		return "propertyTrackRailway";
	}

	@Override
	public boolean isValid(EnumTrackState value){
		return value != null;
	}

	@Override
	public Class<EnumTrackState> getType(){
		return EnumTrackState.class;
	}

	@Override
	public String valueToString(EnumTrackState value){
		return value.getName();
	}
}