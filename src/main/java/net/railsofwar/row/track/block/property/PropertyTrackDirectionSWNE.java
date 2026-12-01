package net.railsofwar.row.track.block.property;

import net.minecraftforge.common.property.IUnlistedProperty;
import net.railsofwar.row.common.enumerate.EnumDirectionSWNE;

public class PropertyTrackDirectionSWNE implements IUnlistedProperty<EnumDirectionSWNE>{
	@Override
	public String getName(){
		return "propertyTrackDirectionSWNE";
	}

	@Override
	public boolean isValid(EnumDirectionSWNE value){
		return value != null;
	}

	@Override
	public Class<EnumDirectionSWNE> getType(){
		return EnumDirectionSWNE.class;
	}

	@Override
	public String valueToString(EnumDirectionSWNE value){
		return value.toString();
	}
}