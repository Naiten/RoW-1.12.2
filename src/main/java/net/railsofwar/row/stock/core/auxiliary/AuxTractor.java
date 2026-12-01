package net.railsofwar.row.stock.core.auxiliary;

import net.railsofwar.row.stock.core.RollingStock;

public class AuxTractor<T extends RollingStock>{
	private T carrier;
	private float speedRelease; // m / ti
	private float effortMax; // metric tonne-force
	private float effortFactor; // dimensionless
	private TractorForward<T> forward;
	private TractorCombinedEffort<T> combinedEffort;

	public AuxTractor(T carrier, float effortMax, float speedRelease, float effortFactor,
					  TractorForward<T> forward, TractorCombinedEffort<T> combinedEffort){
		this.carrier = carrier;
		this.speedRelease = speedRelease;
		this.effortMax = effortMax;
		this.effortFactor = effortFactor;
		this.forward = forward;
		this.combinedEffort = combinedEffort;
	}

	public float getEffortBySpeed(){
		if(Math.abs(carrier.speed) < speedRelease) return effortMax;
		return Math.max(0f, effortMax-effortFactor*(float)(Math.abs(carrier.speed)-Math.sqrt(speedRelease)));
	}

	public boolean getTractorForward(){
		return this.forward.get(carrier);
	}

	public float getEffortCombined(){
		return this.combinedEffort.get(carrier, getEffortBySpeed());
	}

	public interface TractorForward<T extends RollingStock>{
		boolean get(T stock);
	}

	public interface TractorCombinedEffort<T extends RollingStock>{
		float get(T stock, float e);
	}

	public interface I{
		AuxTractor get();
	}
}
