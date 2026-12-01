package net.railsofwar.row.stock.core.roller;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.railsofwar.row.common.math.rota.RotaVec;

public class RollerFrame2A extends RollerFrame{
	public final float shiftFront;
	public final float shiftRear;
	public final float shiftBase;
	public RollerAxle axleFront;
	public RollerAxle axleRear;
	public RotaVec axleFrontPos;
	public RotaVec axleRearPos;

	public RollerFrame2A(World world, float posX, float posY, float posZ,
						 float azimuth, float zenith,
						 float radius, float shiftFront, float shiftRear, float frame2stockOffset){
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
		this.shiftFront = shiftFront;
		this.shiftRear = shiftRear;
		this.shiftBase = shiftFront-shiftRear;
		this.axleFrontPos = (new RotaVec(this, 0f, 0f, shiftFront));
		this.axleRearPos = (new RotaVec(this, 0f, 0f, shiftRear));
		this.axleFront = new RollerAxle(world, axleFrontPos, radius, radius+1f/16, azimuth, zenith);
		this.axleRear = new RollerAxle(world, axleRearPos, radius, radius+1f/16, azimuth, zenith);
		this.jointPos = new RotaVec(this, 0, frame2stockOffset, 0);
	}

	public RollerFrame2A(World world, RotaVec pos, float azimuth, float zenith, float radius, float shiftFront, float shiftRear, float truck2frameOffset){
		this(world, pos.getX(), pos.getY(), pos.getZ(), azimuth, zenith, radius, shiftFront, shiftRear, truck2frameOffset);
	}

	public void onUpdate(){
		posXPrev = posX;
		posYPrev = posY;
		posZPrev = posZ;
		azimuthPrev = azimuth;
		zenithPrev = zenith;
		axleFrontPos.onUpdate();
		axleRearPos.onUpdate();
		axleFront.setPosition(axleFrontPos, azimuth, zenith);
		axleRear.setPosition(axleRearPos, azimuth, zenith);
		axleFront.onUpdate();
		axleRear.onUpdate();
		double
				dx = (axleFront.posX-axleRear.posX),
				dy = (axleFront.posY-axleRear.posY),
				dz = (axleFront.posZ-axleRear.posZ);
		double
				px = axleRear.posX-dx*shiftRear/(shiftBase),
				py = axleRear.posY-dy*shiftRear/(shiftBase),
				pz = axleRear.posZ-dz*shiftRear/(shiftBase);
		setPosition(px, py, pz);
		double h = Math.sqrt(dx*dx+dz*dz);
		azimuth = -(float) Math.toDegrees(Math.atan2(dx, dz));
		zenith = -(float) Math.toDegrees(Math.atan2(dy, h));
		jointPos.onUpdate();
	}

	public void forceRotations(float azimuth, float zenith){
		this.azimuth = this.azimuthPrev = azimuth;
		this.zenith = this.zenithPrev = zenith;
		axleRear.forceRotations(azimuth, zenith);
		axleFront.forceRotations(azimuth, zenith);
	}

	public void forceRotations(Entity entity){
		forceRotations(entity.rotationYaw, entity.rotationPitch);
	}

	public float getFrontAzimuth(){
		return axleFront.azimuth;
	}

	public float getRearAzimuth(){
		return axleRear.azimuth;
	}

	public boolean isOnSlope(){
		return axleRear.isOnSlope() || axleFront.isOnSlope();
	}

	public boolean isOnTrack(){
		return axleRear.isOnTrack() || axleFront.isOnTrack();
	}
}
