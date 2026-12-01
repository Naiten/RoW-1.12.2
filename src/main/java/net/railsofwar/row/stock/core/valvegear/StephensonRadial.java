package net.railsofwar.row.stock.core.valvegear;

import javax.vecmath.Vector2f;

public class StephensonRadial extends Valvegear{
	// iValve - when iCylinder is zero
	public final float iValve, iValveRad, rEccentric, lEccentric, rExpansion, lExpansion, aExpansion, lLift, rRev;
	public final Vector2f pReverse;

	public StephensonRadial(float rCrank, float lConrod, float iCylinder, float iValve, float rEccentric, float lEccentric, float rExpansion,
							float lExpansion, float aExpansion, float lLift, float rRev, Vector2f pReverse){
		super(rCrank, lConrod, iCylinder);
		this.iValve = iValve;
		this.iValveRad = (float) Math.toRadians(iValve);
		this.rEccentric = rEccentric;
		this.lEccentric = lEccentric;
		this.rExpansion = rExpansion;
		this.lExpansion = lExpansion;
		this.aExpansion = aExpansion;
		this.lLift = lLift;
		this.rRev = rRev;
		this.pReverse = pReverse;
	}
}
