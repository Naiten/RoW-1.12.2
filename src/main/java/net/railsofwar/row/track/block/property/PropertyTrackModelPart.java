package net.railsofwar.row.track.block.property;

import net.minecraftforge.common.property.IUnlistedProperty;
import net.railsofwar.row.track.util.TrackModelPart;

public class PropertyTrackModelPart implements IUnlistedProperty<TrackModelPart> {
    @Override
    public String getName() {
        return "propertyTrackGeometry";
    }

    @Override
    public boolean isValid(TrackModelPart value) {
        return value != null;
    }

    @Override
    public Class<TrackModelPart> getType() {
        return TrackModelPart.class;
    }

    @Override
    public String valueToString(TrackModelPart value) {
        return value.toString();
    }
}
