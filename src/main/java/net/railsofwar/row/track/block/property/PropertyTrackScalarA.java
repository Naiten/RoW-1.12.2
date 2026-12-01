package net.railsofwar.row.track.block.property;

import net.minecraftforge.common.property.IUnlistedProperty;

public class PropertyTrackScalarA implements IUnlistedProperty<Integer>{
	@Override
	public String getName(){
		return "propertyTrackScalarA";
	}

	@Override
	public boolean isValid(Integer value){
		return value != null;
	}

	@Override
	public Class<Integer> getType(){
		return Integer.class;
	}

	@Override
	public String valueToString(Integer value){
		return value.toString();
	}
}
