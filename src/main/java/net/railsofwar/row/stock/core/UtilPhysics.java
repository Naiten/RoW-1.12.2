package net.railsofwar.row.stock.core;

import net.minecraft.entity.Entity;

import static net.railsofwar.row.common.Config.getGravityFactor;

public class UtilPhysics{
	public static final float tick = 1/20f; // Standard Minecraft tick, seconds
	public static final float minute = 60f; // 1 minute = 60 seconds
	public static final float hour = 3600f; // 1 hour = 3600 seconds

	public static final float km = 1000f; // 1 kilometer = 1000 meters
	public static final float mi = 1609.344f; // 1 mile = 1609.344 meters

	public static final float g = -9.81F; // Gravitational acceleration, m1s-2
	public static final float dv = g*tick; // Velocity gained from gravity by one tick, m1s-1

	public static void applyGravitation(Entity entity){
		entity.addVelocity(0, dv*getGravityFactor(), 0);
	}

	public static void decelerateSimply(Entity entity, float power){
		multiplyVelocity(entity, Math.abs(power)%1F);
	}

	public static void multiplyVelocity(Entity entity, float multiplier){
		entity.motionX *= multiplier;
		entity.motionY *= multiplier;
		entity.motionZ *= multiplier;
	}

	public static void bufferParameters(Entity entity){
		entity.prevDistanceWalkedModified = entity.distanceWalkedModified;
		entity.prevPosX = entity.posX;
		entity.prevPosY = entity.posY;
		entity.prevPosZ = entity.posZ;
		entity.prevRotationPitch = entity.rotationPitch;
		entity.prevRotationYaw = entity.rotationYaw;
	}

	public static float mpt2miph(float mpt){ // m/ti -> mi/h
		return (mpt/tick)*hour/mi;
	}

	public static float mpt2kmph(float mpt){ // m/ti -> km/h
		return (mpt/tick)*hour/km;
	}

	public static float kmph2mpt(float kmph){ // km/h -> m/ti
		return kmph*km/hour*tick;
	}

	public static float mpss2mpt(float mpss){
		return mpss*tick*tick;
	}
}
