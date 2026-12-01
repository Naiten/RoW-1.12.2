package net.railsofwar.row.common.math.rota;

import net.minecraft.entity.Entity;

import javax.vecmath.Vector3f;

import static net.railsofwar.row.common.math.UtilMath.*;

public class RotaVec extends RotaBase{
	private float relXIn;
	private float relYIn;
	private float relZIn;
	private float relXOut;
	private float relYOut;
	private float relZOut;
	private float absX;
	private float absY;
	private float absZ;

	private float relXInPrev;
	private float relYInPrev;
	private float relZInPrev;
	private float relXOutPrev;
	private float relYOutPrev;
	private float relZOutPrev;
	private float absXPrev;
	private float absYPrev;
	private float absZPrev;

	public RotaVec(float relX, float relY, float relZ){
		this.relXIn = relX;
		this.relYIn = relY;
		this.relZIn = relZ;
	}

	public <T extends IRotaOrigin & IRotaAngles> RotaVec(T org, float relX, float relY, float relZ){
		this(relX, relY, relZ);
		if(org != null){
			this.origin = org;
			this.angles = org;
		}
	}

	public <T1 extends IRotaOrigin, T2 extends IRotaAngles> RotaVec(T1 org, T2 ang, float relX, float relY, float relZ){
		this(relX, relY, relZ);
		if(org != null){
			this.origin = org;
			this.angles = ang;
		}
	}

	public RotaVec(Entity ent, float relX, float relY, float relZ){
		this(relX, relY, relZ);
		if(ent != null) this.entity = ent;
	}

	public RotaVec(RotaVec v, float relX, float relY, float relZ) {
		this(relX, relY, relZ);
		if (v != null) this.vec = v;
	}

	public RotaVec disableOrigin(){
		ignoreOrigin = true;
		return this;
	}

	@Override
	public void onUpdate(){
		bufferValues();
		float cosPhi = cos(toRadians(getOrgAzimuth())), sinPhi = sin(toRadians(getOrgAzimuth()));
		float cosTheta = cos(toRadians(getOrgZenith())), sinTheta = sin(toRadians(getOrgZenith()));
		if(true){
			// Ry(azimuth)Rx(zenith)
			relXOut = +relXIn*cosPhi-relYIn*sinPhi*sinTheta-relZIn*sinPhi*cosTheta;
			relYOut = +relYIn*cosTheta-relZIn*sinTheta;
			relZOut = +relXIn*sinPhi+relYIn*cosPhi*sinTheta+relZIn*cosPhi*cosTheta;
		}else{
			// Rx(zenith)Ry(azimuth)
			relXOut = +relXIn*cosPhi-relZIn*sinPhi;
			relYOut = -relXIn*sinPhi*sinTheta+relYIn*cosTheta-relZIn*cosPhi*sinTheta;
			relZOut = +relXIn*sinPhi*cosTheta+relYIn*sinTheta+relZIn*cosPhi*cosTheta;
		}
		absX = relXOut+(ignoreOrigin ? 0 : getOrgX());
		absY = relYOut+(ignoreOrigin ? 0 : getOrgY());
		absZ = relZOut+(ignoreOrigin ? 0 : getOrgZ());
	}

	@Override
	void bufferValues(){
		relXInPrev = relXIn;
		relYInPrev = relYIn;
		relZInPrev = relZIn;
		relXOutPrev = relXOut;
		relYOutPrev = relYOut;
		relZOutPrev = relZOut;
		absXPrev = absX;
		absYPrev = absY;
		absZPrev = absZ;
	}

	/* Get current value */

	public float getRelXIn(){
		return relXIn;
	}

	public float getRelYIn(){
		return relYIn;
	}

	public float getRelZIn(){
		return relZIn;
	}

	public float getRelXOut(){
		return relXOut;
	}

	public float getRelYOut(){
		return relYOut;
	}

	public float getRelZOut(){
		return relZOut;
	}

	public float getX(){
		return absX;
	}

	public float getY(){
		return absY;
	}

	public float getZ(){
		return absZ;
	}

	/* Get previous value */

	public float getRelXInPrev(){
		return relXInPrev;
	}

	public float getRelYInPrev(){
		return relYInPrev;
	}

	public float getRelZInPrev(){
		return relZInPrev;
	}

	public float getRelXOutPrev(){
		return relXOutPrev;
	}

	public float getRelYOutPrev(){
		return relYOutPrev;
	}

	public float getRelZOutPrev(){
		return relZOutPrev;
	}

	public float getXPrev(){
		return absXPrev;
	}

	public float getYPrev(){
		return absYPrev;
	}

	public float getZPrev(){
		return absZPrev;
	}

	/* Get interpolated value */

	public float getRelXInInp(float partial){
		return inp(relXIn, relXInPrev, partial);
	}

	public float getRelYInInp(float partial){
		return inp(relYIn, relYInPrev, partial);
	}

	public float getRelZInInp(float partial){
		return inp(relZIn, relZInPrev, partial);
	}

	public float getRelXOutInp(float partial){
		return inp(relXOut, relXOutPrev, partial);
	}

	public float getRelYOutInp(float partial){
		return inp(relYOut, relYOutPrev, partial);
	}

	public float getRelZOutInp(float partial){
		return inp(relZOut, relZOutPrev, partial);
	}

	public float getXInp(float partial){
		return inp(absX, absXPrev, partial);
	}

	public float getYInp(float partial){
		return inp(absY, absYPrev, partial);
	}

	public float getZInp(float partial){
		return inp(absZ, absZPrev, partial);
	}

	/* Get vector */

	public Vector3f getRelIn(){
		return new Vector3f(relXIn, relYIn, relZIn);
	}

	public Vector3f getRelOut(){
		return new Vector3f(relXOut, relYOut, relZOut);
	}

	public Vector3f getAbs(){
		return new Vector3f(absX, absY, absZ);
	}

	/* Get interpolated vector */

	public Vector3f getRelInInp(float partial){
		return new Vector3f(getRelXInInp(partial), getRelYInInp(partial), getRelZInInp(partial));
	}

	public Vector3f getRelOutInp(float partial){
		return new Vector3f(getRelXOutInp(partial), getRelYOutInp(partial), getRelZOutInp(partial));
	}

	public Vector3f getAbsInp(float partial){
		return new Vector3f(getXInp(partial), getYInp(partial), getZInp(partial));
	}
}
