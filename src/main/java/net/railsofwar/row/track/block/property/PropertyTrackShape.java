package net.railsofwar.row.track.block.property;

import net.minecraftforge.common.property.IUnlistedProperty;
import net.railsofwar.row.track.enumeration.EnumTrackShape;

public class PropertyTrackShape implements IUnlistedProperty<EnumTrackShape>{
	@Override
	public String getName(){
		return "propertyTrackShape";
	}

	@Override
	public boolean isValid(EnumTrackShape value){
		return value != null;
	}

	@Override
	public Class<EnumTrackShape> getType(){
		return EnumTrackShape.class;
	}

	@Override
	public String valueToString(EnumTrackShape value){
		return value.getName();
	}
}