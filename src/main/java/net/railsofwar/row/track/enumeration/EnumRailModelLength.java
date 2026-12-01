package net.railsofwar.row.track.enumeration;

public enum EnumRailModelLength{
	RML1(1f/16),
	RML2(2f/16),
	RML3(3f/16),
	RML4(4f/16),
	RML5(5f/16),
	RML6(6f/16),
	RML7(7f/16),
	RML8(8f/16),
	RML9(9f/16),
	RML10(10f/16),
	RML11(11f/16),
	RML12(12f/16),
	RML13(13f/16),
	RML14(14f/16),
	RML15(15f/16),
	RML16(16f/16),
	RML128(128f/16),
	RML256(256f/16);

	private final float length;

	EnumRailModelLength(float length){
		this.length = length;
	}

	public float getLength(){
		return length;
	}
}
