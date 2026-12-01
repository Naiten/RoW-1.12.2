package net.railsofwar.row.stock.core.plugin;

public interface IWhistle{
	float getWhistlePercentilePrev(); // 0-1
	void setWhistlePercentilePrev(float f);
	float getWhistlePercentile(); // 0-1
	void setWhistlePercentile(float f);
	boolean getIsWhistlePressed();
	void setIsWhistlePressed(boolean b);
	boolean getIsWhistleDoublePressed();
	void setIsWhistleDoublePressed(boolean b);
	float getLoudnessWhistle();
	void setLoudnessWhistle(float f);
	float getPitchWhistle();
	void setPitchWhistle(float f);
	float getIncrement();
	float getDecrement();
	float getLoudnessBase();
	float getLoudnessSpan();
	float getMaxPitch();

	default float getPitchSpan(){
		return getMaxPitch()-1f;
	}

	default void onRecalculateWhistle(){
		setLoudnessWhistle(getWhistlePercentile() == 0f ? 0.001f : getLoudnessBase()+(getWhistlePercentile()-.5f)*getLoudnessSpan());
		setPitchWhistle(1f+(getWhistlePercentile()-.8f)*getPitchSpan());
	}

	default void onUpdateWhistle(){
		float f = getWhistlePercentile();
		setWhistlePercentilePrev(f);
		if(getIsWhistlePressed()){
			if(f < 1f) setWhistlePercentile(Math.min(f+getIncrement(), 1f));
//			setIsWhistlePressed(false);
		}else{
			if(f > 0f) setWhistlePercentile(Math.max(f-getDecrement(), 0f));
		}
		if(getWhistlePercentilePrev() != getWhistlePercentile()){
			onRecalculateWhistle();
		}
	}
}
