package net.railsofwar.row.stock.core.valvegear;

public abstract class Valvegear{
	public final float rCrank, lConrod, iCylinder, iCylinderRad;

	Valvegear(float rCrank, float lConrod, float iCylinder){
		this.rCrank = rCrank;
		this.lConrod = lConrod;
		this.iCylinder = iCylinder;
		this.iCylinderRad = (float) Math.toRadians(iCylinder);
	}
}
