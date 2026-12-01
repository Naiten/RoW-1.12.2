package net.railsofwar.row.common.math.rota;

import net.minecraft.entity.Entity;

public abstract class RotaBase{
	IRotaOrigin origin;
	IRotaAngles angles;
	Entity entity;
	RotaVec vec;
	boolean ignoreOrigin;

//	public RotaBase disableOrigin(){
//		ignoreOrigin = true;
//		return this;
//	}


	float getOrgX(){
		if(origin != null) return origin.getX();
		if(entity != null) return (float) entity.posX;
		if (vec != null) return vec.getX();
		return 0f;
	}
	
	float getOrgY(){
		if(origin != null) return origin.getY();
		if(entity != null) return (float) entity.posY;
		if (vec != null) return vec.getY();
		return 0f;
	}
	
	float getOrgZ(){
		if(origin != null) return origin.getZ();
		if(entity != null) return (float) entity.posZ;
		if (vec != null) return vec.getZ();
		return 0f;
	}
	
	float getOrgAzimuth(){
		if(angles != null) return angles.getRotaAzimuth();
		if(entity != null) return entity.rotationYaw;
		if (vec != null) return vec.getOrgAzimuth();
		return 0f;
	} // in degrees
	
	float getOrgZenith(){
		if(angles != null) return angles.getRotaZenith();
		if(entity != null) return entity.rotationPitch;
		if (vec != null) return vec.getOrgZenith();
		return 0f;
	} // in degrees
	
	abstract public void onUpdate();
	abstract void bufferValues();
}
