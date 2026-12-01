package net.railsofwar.row.track.enumeration;

public enum EnumDiagonal{
	DIAGONAL_INF(-5),
	DIAGONAL_14(-4),
	DIAGONAL_13(-3),
	DIAGONAL_12(-2),
	DIAGONAL_1(1),
	DIAGONAL_2(2),
	DIAGONAL_3(3),
	DIAGONAL_4(4),
	DIAGONAL_ZERO(0);
	private final int base;
	private final float radian;
	private final float degree;

	EnumDiagonal(int base){
		this.base = base;
		this.radian = base < -4 ? (float) Math.PI/2f : base == 0 ? 0f : (float) Math.atan(base > 0 ? 1f/base : (1f-base));
		this.degree = (float) Math.toDegrees(radian);
	}

	public static EnumDiagonal byOrdinal(int base){
		if(base > 0 && base < 8) return values()[base];
		return DIAGONAL_1;
	}

	/*public static EnumDiagonal byBase(int base){
		if(base > 0 && base < 8) return values()[base-1];
		return DIAGONAL_1;
	}*/

	public int getBase(){
		return base;
	}

	public float getRadian(){
		return radian;
	}

	public float getDegree(){
		return degree;
	}
}
