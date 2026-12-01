package net.railsofwar.row.stock.core.valvegear;

public class Walschaert extends Valvegear{
	public final float rEccentric, lEccentric, rExpansion, lExpansion, lLift, lRadius, sLift,
			lCombo, sValve, lUnion, lSqSum1, lConrodSq, rUnion, rRev, lSqSum2, lSqSum3, hValve;
	public final double k1, k2, r1, r2, sumT1, sumT1Sq, sLiftInv, C1, C2, C3, C4;

	public Walschaert(float rCrank, float lConrod, float iCylinder, float rEccentric, float lEccentric, float rExpansion, float lExpansion,
					  float lLift, float lRadius, float sLift, float lCombo, float sValve, float lUnion, float rUnion, float rRev, float hValve){
		super(rCrank, lConrod, iCylinder);
		this.rEccentric = rEccentric;
		this.lEccentric = lEccentric;
		this.rExpansion = rExpansion;
		this.lExpansion = lExpansion;
		this.lLift = lLift;
		this.lRadius = lRadius;
		this.sLift = sLift;
		this.lCombo = lCombo;
		this.sValve = sValve;
		this.lUnion = lUnion;
		this.rUnion = rUnion;
		this.rRev = rRev;
		this.hValve = hValve;
		this.lConrodSq = lConrod*lConrod;
		this.lSqSum1 = lEccentric*lEccentric-rExpansion*rExpansion;
		this.lSqSum2 = sLift*sLift-lExpansion*lExpansion;
		this.lSqSum3 = lCombo*lCombo-lUnion*lUnion;

		this.k1 = 4*lExpansion*lExpansion;
		this.k2 = lExpansion*lExpansion-sLift*sLift;
		this.r1 = lRadius/sLift;
		this.r2 = sValve/lCombo;

		this.sumT1 = sLift+lExpansion;
		this.sumT1Sq = sumT1*sumT1;
		this.sLiftInv = lRadius-sLift;
		this.C1 = sLift*sLift - lExpansion*lExpansion;
		this.C2 = 4*sLift*sLift;
		this.C3 = lCombo*lCombo-lUnion*lUnion;
		this.C4 = 4*lCombo;
	}
}
