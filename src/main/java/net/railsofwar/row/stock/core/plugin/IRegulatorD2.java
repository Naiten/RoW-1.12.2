package net.railsofwar.row.stock.core.plugin;

public interface IRegulatorD2{
	EnumRegulatorP2 getRegulator();

	void setRegulator(EnumRegulatorP2 state);

	enum EnumRegulatorP2{
		STOP(),
		GO_I(),
		GO_II();

		public boolean canGoUp(){
			return this != GO_II;
		}

		public boolean canGoDown(){
			return this != STOP;
		}

		public EnumRegulatorP2 goUp(){
			if(this.ordinal() == EnumRegulatorP2.values().length-1) return this;
			else return EnumRegulatorP2.values()[this.ordinal()+1];
		}

		public EnumRegulatorP2 goDown(){
			if(this.ordinal() == 0) return this;
			else return EnumRegulatorP2.values()[this.ordinal()-1];
		}
	}

	default boolean doSound(){
		return false;
	}

	default float getRegulatorMult(){
		return this.getRegulator().ordinal()*1f/(EnumRegulatorP2.values().length-1);
	}
}
