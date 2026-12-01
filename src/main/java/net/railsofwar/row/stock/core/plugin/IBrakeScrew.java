package net.railsofwar.row.stock.core.plugin;

public interface IBrakeScrew{
	float getBrakeScrewPercentile();

	void setBrakeScrewPercentile(float f);

	float getBrakeScrewPercentilePrev();

	void setBrakeScrewPercentilePrev(float f);

	float getBrakeScrewIncrement();

	float getBrakeScrewFreeStroke();

	float getBrakeScrewRevolutions();

	float getBrakeScrewStroke();

	default float getBrakeScrewPercentilePartial(float partial){
		return getBrakeScrewPercentilePrev()+(getBrakeScrewPercentile()-getBrakeScrewPercentilePrev())*partial;
	}

	default float getBrakeDelta(){
		return 0.55f;
	}

	default float getBrakeK(){
		return 2f; // tonnes per axle
 	}

	default void onBrakeScrewInput(boolean apply, boolean release){
		float f = getBrakeScrewPercentile();
		setBrakeScrewPercentilePrev(f);
		if(apply && !release){
			if(f < 1f) setBrakeScrewPercentile(Math.min(f+getBrakeScrewIncrement(), 1f));
		}else if(!apply && release){
			if(f > 0f) setBrakeScrewPercentile(Math.max(f-getBrakeScrewIncrement(), 0f));
		}
	}
}
