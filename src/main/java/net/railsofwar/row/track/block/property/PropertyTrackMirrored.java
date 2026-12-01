package net.railsofwar.row.track.block.property;

import net.minecraftforge.common.property.IUnlistedProperty;

public class PropertyTrackMirrored implements IUnlistedProperty<Boolean>{
	@Override
	public String getName(){
		return "propertyTrackMirrored";
	}

	@Override
	public boolean isValid(Boolean value){
		return value != null;
	}

	@Override
	public Class<Boolean> getType(){
		return Boolean.class;
	}

	@Override
	public String valueToString(Boolean value){
		return value.toString();
	}
}
