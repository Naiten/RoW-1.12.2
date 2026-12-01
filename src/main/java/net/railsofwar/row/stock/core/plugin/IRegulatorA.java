package net.railsofwar.row.stock.core.plugin;

public interface IRegulatorA{
	int getRegulatorMax();

	int getRegulator();

	void setRegulator(int r);

	boolean getIsRegulatorZeroed();

	void setIsRegulatorZeroed(boolean b);

	default boolean canRegulatorGoUp(){
		return getRegulator() < getRegulatorMax();
	}

	default boolean canRegulatorGoDown(){
		return getRegulator() > 0;
	}

	default void regulatorGoUp(int dr){
		if(getRegulator()+dr < getRegulatorMax()) setRegulator(getRegulator()+dr);
		else setRegulator(getRegulatorMax());
	}

	default void regulatorGoDown(int dr){
		if(getRegulator()-dr > 0) setRegulator(getRegulator()-dr);
		else setRegulator(0);
	}

	default float getRegulatorMult(){
		return getRegulator()*1f/getRegulatorMax();
	}
}
