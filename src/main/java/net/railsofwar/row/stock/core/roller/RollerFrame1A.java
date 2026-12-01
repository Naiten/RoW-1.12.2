package net.railsofwar.row.stock.core.roller;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.railsofwar.row.common.math.rota.RotaVec;

public class RollerFrame1A extends RollerFrame{
	public RollerAxle axle;

	public RollerFrame1A(World world, float posX, float posY, float posZ,
						 float azimuth, float zenith,
						 float radius){
		this.world = world;
		this.posX = posX;
		this.posY = posY;
		this.posZ = posZ;
		this.azimuth = azimuth;
		this.zenith = zenith;
		this.posXPrev = posX;
		this.posYPrev = posY;
		this.posZPrev = posZ;
		this.azimuthPrev = azimuth;
		this.zenithPrev = zenith;
		this.axle = new RollerAxle(world, posX, posY, posZ, radius, radius+1f/16, azimuth, zenith);
		this.jointPos = new RotaVec(this, 0, 0, 0);
	}

	@Override
	public void onUpdate(){
		posXPrev = posX;
		posYPrev = posY;
		posZPrev = posZ;
		azimuthPrev = azimuth;
		zenithPrev = zenith;
		axle.setPosition(posX, posY, posZ);
		axle.onUpdate();
		setPosition(axle.posX, axle.posY, axle.posZ);
		azimuth = axle.azimuth;
		zenith = axle.zenith;
		jointPos.onUpdate();
	}

	@Override
	public boolean isOnSlope(){
		return axle.isOnSlope();
	}

	@Override
	public boolean isOnTrack(){
		return axle.isOnTrack();
	}

	@Override
	public float getFrontAzimuth(){
		return azimuth;
	}

	@Override
	public float getRearAzimuth(){
		return azimuth;
	}

	@Override
	public void forceRotations(float azimuth, float zenith){
		this.azimuth = this.azimuthPrev = this.axle.azimuth = this.axle.azimuthPrev = azimuth;
		this.zenith = this.zenithPrev = this.axle.zenith = this.axle.zenithPrev = zenith;
	}

	@Override
	public void forceRotations(Entity entity){
		forceRotations(entity.rotationYaw, entity.rotationPitch);
	}
}
