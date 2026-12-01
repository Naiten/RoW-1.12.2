package net.railsofwar.row.stock.core.roller;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.core.RollingStock;

import static net.railsofwar.row.common.client.util.UtilModels.doAxes;

public class RollerFrame2T2A extends RollerFrame{
	public final float shiftFront;
	public final float shiftRear;
	public final float shiftBase;
	public RollerFrame2A truckFront;
	public RollerFrame2A truckRear;
	public RotaVec jointFrontPos;
	public RotaVec jointRearPos;

	public RollerFrame2T2A(World world, float posX, float posY, float posZ, float azimuth, float zenith, float radius,
						   float shiftFront, float shiftRear, float frame2stockOffset, float truckBase, float truck2frameOffset){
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
		this.jointFrontPos = new RotaVec(this, 0f, 0f, shiftFront);
		this.jointRearPos = new RotaVec(this, 0f, 0f, shiftRear);
		this.truckFront = new RollerFrame2A(world, jointFrontPos, azimuth, zenith, radius, truckBase/2f, -truckBase/2f, truck2frameOffset);
		this.truckRear = new RollerFrame2A(world, jointRearPos, azimuth, zenith, radius, truckBase/2f, -truckBase/2f, truck2frameOffset);
		this.jointPos = new RotaVec(this, 0, frame2stockOffset, 0);
	}

	public void onUpdate(){
		posXPrev = posX;
		posYPrev = posY;
		posZPrev = posZ;
		azimuthPrev = azimuth;
		zenithPrev = zenith;
		jointFrontPos.onUpdate();
		jointRearPos.onUpdate();
		truckFront.setExternally(jointFrontPos);
		truckRear.setExternally(jointRearPos);
		truckFront.onUpdate();
		truckRear.onUpdate();
		float
				dx = truckFront.jointPos.getX()-truckRear.jointPos.getX(),
				dy = truckFront.jointPos.getY()-truckRear.jointPos.getY(),
				dz = truckFront.jointPos.getZ()-truckRear.jointPos.getZ();
		float
				px = truckRear.jointPos.getX()-dx*shiftRear/(shiftBase),
				py = truckRear.jointPos.getY()-dy*shiftRear/(shiftBase),
				pz = truckRear.jointPos.getZ()-dz*shiftRear/(shiftBase);
		setPosition(px, py, pz);
		float h = (float) Math.sqrt(dx*dx+dz*dz);
		azimuth = -(float) Math.toDegrees(Math.atan2(dx, dz));
		zenith = -(float) Math.toDegrees(Math.atan2(dy, h));
		jointPos.onUpdate();
	}


	@Override
	public void forceRotations(float azimuth, float zenith){
		this.azimuth = this.azimuthPrev = azimuth;
		this.zenith = this.zenithPrev = zenith;
		truckFront.forceRotations(azimuth, zenith);
		truckRear.forceRotations(azimuth, zenith);
	}

	@Override
	public void forceRotations(Entity entity){
		forceRotations(entity.rotationYaw, entity.rotationPitch);
	}

	public float getFrontAzimuth(){
		return truckFront.azimuth;
	}

	public float getRearAzimuth(){
		return truckRear.azimuth;
	}

	public boolean isOnSlope(){
		return truckRear.isOnSlope() || truckFront.isOnSlope();
	}

	public boolean isOnTrack(){
		return truckRear.isOnTrack() || truckFront.isOnTrack();
	}
	
	@SideOnly(Side.CLIENT)
	public void renderVectors(RollingStock stock, float partial){
		if(true){
			if(true) doAxes(0, 0, 0, 1.5f, 15);
			if(true) doAxes(this, partial, stock, -0.7f, 7);
			if(true) doAxes(this.jointFrontPos, partial, stock, 1.0f, 10);
			if(true) doAxes(this.jointRearPos, partial, stock, 1.0f, 10);
		}
		if(true){
			if(true) doAxes(this.truckFront.jointPos, partial, stock, -0.5f, 7);
			if(true) doAxes(this.truckFront, partial, stock, 0.25f, 7);
			if(true) doAxes(this.truckFront.axleFrontPos, partial, stock, 0.4f, 4);
			if(true) doAxes(this.truckFront.axleFront, stock, -0.4f, 4);
			if(true) doAxes(this.truckFront.axleRearPos, partial, stock, 0.4f, 4);
			if(true) doAxes(this.truckFront.axleRear, stock, -0.4f, 4);
		}
		if(true){
			if(true) doAxes(this.truckRear.jointPos, partial, stock, -0.5f, 7);
			if(true) doAxes(this.truckRear, partial, stock, 0.25f, 7);
			if(true) doAxes(this.truckRear.axleFrontPos, partial, stock, 0.4f, 4);
			if(true) doAxes(this.truckRear.axleFront, stock, -0.4f, 4);
			if(true) doAxes(this.truckRear.axleRearPos, partial, stock, 0.4f, 4);
			if(true) doAxes(this.truckRear.axleRear, stock, -0.4f, 4);
		}
	}
}
