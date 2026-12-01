package net.railsofwar.row.track.block.property;

import net.minecraftforge.common.property.IUnlistedProperty;
import net.railsofwar.row.track.enumeration.EnumRailway;

public class PropertyTrackRailway implements IUnlistedProperty<EnumRailway>{
	@Override
	public String getName(){
		return "propertyTrackRailway";
	}

	@Override
	public boolean isValid(EnumRailway value){
		return value != null;
	}

	@Override
	public Class<EnumRailway> getType(){
		return EnumRailway.class;
	}

	@Override
	public String valueToString(EnumRailway value){
		return value.getName();
	}
}