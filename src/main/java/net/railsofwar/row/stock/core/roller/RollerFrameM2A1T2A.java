package net.railsofwar.row.stock.core.roller;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.railsofwar.row.common.math.rota.RotaVec;

public class RollerFrameM2A1T2A extends RollerFrame{
	public final float shiftFront;
	public final float shiftRear;
	public final float shiftBase;
	public RollerFrame2A truck;
	public RollerAxle axleFront;
	public RollerAxle axleRear;
	public RotaVec truckPos;
	public RotaVec axleFrontPos;
	public RotaVec axleRearPos;

	public RollerFrameM2A1T2A(World world, float posX, float posY, float posZ, float azimuth, float zenith, float radius,
							  float shiftFront, float shiftRear, float bodyOffset, float shiftTruck, float truckShiftFront, float truckShiftRear){
		this.world = world;
		this.posX = posX;
		this.posY = posY;
		this.posZ = posZ;
		this.azimuth = azimuth;
		this.zenith = zenith;
		this.shiftFront = shiftFront;
		this.shiftRear = shiftRear;
		this.shiftBase = shiftFront-shiftRear;
		this.truckPos = new RotaVec(this, 0f, 0f, shiftTruck);
		this.axleFrontPos = new RotaVec(this, 0f, 0f, shiftFront);
		this.axleRearPos = new RotaVec(this, 0f, 0f, shiftRear);
		this.truck = new RollerFrame2A(world, truckPos, azimuth, zenith, radius, truckShiftFront, truckShiftRear, 1f/16);
		this.axleFront = new RollerAxle(world, axleFrontPos, radius, radius+1f/16, azimuth, zenith);
		this.axleRear = new RollerAxle(world, axleRearPos, radius, radius+1f/16, azimuth, zenith);
		this.jointPos = new RotaVec(this, 0, bodyOffset, 0);
	}

	public boolean isOnSlope(){
		return axleRear.isOnSlope() || axleFront.isOnSlope();
	}

	public boolean isOnTrack(){
		return axleRear.isOnTrack() || axleFront.isOnTrack();
	}

	public float getTruckAzimuth(){
		return truck.azimuth;
	}

	public float getFrontAzimuth(){
		return axleFront.azimuth;
	}

	public float getRearAzimuth(){
		return axleRear.azimuth;
	}

	@Override
	public void onUpdate(){
		truckPos.onUpdate();
		axleFrontPos.onUpdate();
		axleRearPos.onUpdate();
		truck.setPosition(truckPos);
		axleFront.setPosition(axleFrontPos, azimuth, zenith);
		axleRear.setPosition(axleRearPos, azimuth, zenith);
		truck.onUpdate();
		axleFront.onUpdate();
		axleRear.onUpdate();
		float dx = (axleFront.posX-axleRear.posX),
				dy = (axleFront.posY-axleRear.posY),
				dz = (axleFront.posZ-axleRear.posZ);
		setPosition(
				axleRear.posX-dx*shiftRear/(shiftBase),
				axleRear.posY-dy*shiftRear/(shiftBase),
				axleRear.posZ-dz*shiftRear/(shiftBase));
		float h = (float) Math.sqrt(dx*dx+dz*dz);
		azimuth = -(float) Math.toDegrees(Math.atan2(dx, dz));
		zenith = -(float) Math.toDegrees(Math.atan2(dy, h));
		jointPos.onUpdate();
		//world.spawnParticle(REDSTONE, truckFront.posX, truckFront.posY, truckFront.posZ, 0, 0, 0);
		//world.spawnParticle(REDSTONE, truckRear.posX, truckRear.posY, truckRear.posZ, 0, 0, 0);
		//world.spawnParticle(REDSTONE, axleFrontPos.getX(), axleFrontPos.getY(),axleFrontPos.getZ(), 0, 0, 0);
		//world.spawnParticle(REDSTONE, axleRearPos.getX(), axleRearPos.getY(),axleRearPos.getZ(), 0, 0, 0);
	}

	@Override
	public void forceRotations(float azimuth, float zenith){
		this.azimuth = this.azimuthPrev = azimuth;
		this.zenith = this.zenithPrev = zenith;
		this.truck.forceRotations(azimuth, zenith);
	}

	public void forceRotations(Entity entity){
		forceRotations(entity.rotationYaw, entity.rotationPitch);
		truck.forceRotations(azimuth, zenith);
	}
}
