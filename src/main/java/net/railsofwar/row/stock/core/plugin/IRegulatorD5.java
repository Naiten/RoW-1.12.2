package net.railsofwar.row.stock.core.plugin;

public interface IRegulatorD5{
	EnumRegulatorP5 getRegulator();

	void setRegulator(EnumRegulatorP5 state);

	enum EnumRegulatorP5{
		STOP(),
		GO_I(),
		GO_II(),
		GO_III(),
		GO_IV(),
		GO_V();

		public boolean canGoUp(){
			return this != GO_V;
		}

		public boolean canGoDown(){
			return this != STOP;
		}

		public EnumRegulatorP5 goUp(){
			if(this.ordinal() == EnumRegulatorP5.values().length-1) return this;
			else return EnumRegulatorP5.values()[this.ordinal()+1];
		}

		public EnumRegulatorP5 goDown(){
			if(this.ordinal() == 0) return this;
			else return EnumRegulatorP5.values()[this.ordinal()-1];
		}
	}

	default boolean doSound(){
		return false;
	}

	default float getRegulatorMult(){
		return this.getRegulator().ordinal()*1f/(EnumRegulatorP5.values().length-1);
	}
}
