package net.railsofwar.row.stock.core.plugin;

import net.railsofwar.row.common.math.rota.IRotaAngles;

public interface IReverseA extends IRotaAngles{
	int getReverseMax();

	int getReverse();

	void setReverse(int r);

	boolean getIsReverseZeroed();

	void setIsReverseZeroed(boolean b);

	default boolean canReverseGoUp(){
		return getReverse() < getReverseMax();
	}

	default boolean canReverseGoDown(){
		return getReverse() > -getReverseMax();
	}

	default void reverseGoUp(int dr){
		if(getReverse()+dr < getReverseMax()) setReverse(getReverse()+dr);
		else setReverse(getReverseMax());
	}

	default void reverseGoDown(int dr){
		if(getReverse()-dr > -getReverseMax()) setReverse(getReverse()-dr);
		else setReverse(-getReverseMax());
	}

	default float getReverseMult(){
		return getReverse()*1f/getReverseMax();
	}

	default float getReverseMultAbs(){
		return Math.abs(getReverseMult());
	}

	@Override
	default float getRotaAzimuth(){
		return 0;
	}

	@Override
	default float getRotaZenith(){
		return getReverseMult();
	}
}
