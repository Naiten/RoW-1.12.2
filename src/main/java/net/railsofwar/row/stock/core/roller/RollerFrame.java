package net.railsofwar.row.stock.core.roller;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.railsofwar.row.common.math.rota.IRotaAngles;
import net.railsofwar.row.common.math.rota.IRotaOrigin;
import net.railsofwar.row.common.math.rota.RotaVec;

import javax.vecmath.Vector3f;

import static net.railsofwar.row.common.math.UtilMath.inp;

public abstract class RollerFrame implements IRotaOrigin, IRotaAngles{
	public World world;
	public float posX;
	public float posY;
	public float posZ;
	public float azimuth; // deg
	public float zenith; // deg
	public float posXPrev;
	public float posYPrev;
	public float posZPrev;
	public float azimuthPrev;
	public float zenithPrev;
	public RotaVec jointPos;

	public abstract boolean isOnSlope();
	public abstract boolean isOnTrack();
	public abstract float getFrontAzimuth();
	public abstract float getRearAzimuth();
	public abstract void onUpdate();

	public abstract void forceRotations(float azimuth, float zenith);
	public abstract void forceRotations(Entity entity);

	public void setExternally(float extX, float extY, float extZ){
		jointPos.onUpdate();
		double dx = extX - jointPos.getX();
		double dy = extY - jointPos.getY();
		double dz = extZ - jointPos.getZ();
		addPosition(dx, dy, dz);
		jointPos.onUpdate();
	}

	public void setExternally(RotaVec extP){
		extP.onUpdate();
		setExternally(extP.getX(), extP.getY(), extP.getZ());
	}

	public void setExternally(Entity e){
		setExternally((float) e.posX, (float) e.posY, (float) e.posZ);
	}

	public void addPosition(float dx, float dy, float dz){
		setPosition(posX + dx, posY + dy, posZ + dz);
	}

	public void addPosition(double dx, double dy, double dz){
		setPosition(posX + dx, posY + dy, posZ + dz);
	}


	public void checkPosition(double x, double y, double z){
		double dx = posX - x;
		double dy = posY - y;
		double dz = posZ - z;
		System.out.printf("dx: %f dy: %f dz: %f\n", dx, dy, dz);
	}

	/* * Basic setters * */

	public void setPosition(double x, double y, double z){
		posX = (float) x;
		posY = (float) y;
		posZ = (float) z;
	}

	public void setPosition(float x, float y, float z){
		posX = x;
		posY = y;
		posZ = z;
	}

	public void setRotations(float az, float zn){
		azimuthPrev = azimuth;
		zenithPrev = zenith;
		azimuth = az;
		zenith = zn;
	}

	public void setRotations(Entity e){
		setRotations(e.rotationYaw, e.rotationPitch);
	}

	public void setPosition(Vector3f pos){
		setPosition(pos.x, pos.y, pos.z);
	}

	public void setPosition(RotaVec pos){
		setPosition(pos.getX(), pos.getY(), pos.getZ());
	}

	public void setPosition(float x, float y, float z, float az, float zn){
		setPosition(x, y, z);
		setRotations(az, zn);
	}

	public void setPosition(Vector3f pos, float az, float zn){
		this.setPosition(pos);
		setRotations(az, zn);
	}

	public void setPosition(RotaVec pos, float az, float zn){
		this.setPosition(pos);
		setRotations(az, zn);
	}

	/* Getters */

	public float getX(){
		return posX;
	}

	public float getY(){
		return posY;
	}

	public float getZ(){
		return posZ;
	}

	@Override
	public float getRotaAzimuth(){
		return azimuth;
	}

	@Override
	public float getRotaZenith(){
		return zenith;
	}

	public float getXInp(float partial){
		return inp(posX, posXPrev, partial);
	}

	public float getYInp(float partial){
		return inp(posY, posYPrev, partial);
	}

	public float getZInp(float partial){
		return inp(posZ, posZPrev, partial);
	}
}
