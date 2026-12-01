package net.railsofwar.row.stock.fleet.car;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.enumeration.EnumCoupler;
import net.railsofwar.row.stock.core.plugin.IBrakeScrew;
import net.railsofwar.row.stock.core.roller.RollerFrame;
import net.railsofwar.row.stock.core.roller.RollerFrame2T2A;

public class CarSpinecar extends RollingStock implements IBrakeScrew{
	public RollerFrame2T2A frame;
	public RotaVec driverPos;
	public RotaVec dismountPos;

	public CarSpinecar(World world){
		super(world);
		this.rearCouplerShift = 65f/16;
		this.frontCouplerShift = 65f/16;
		this.wheelRadii = new float[]{5f/16, 5f/16};
		this.driverPos = new RotaVec(this, -1.5f/16, -9f/16, -45f/16);
		this.dismountPos = new RotaVec(this, -40f/16, -9f/16, -45f/16);
		this.init();
	}

	@Override
	public void init(){
		super.init();
		this.frame = new RollerFrame2T2A(world, (float) posX, (float) posY, (float) posZ, rotationYaw, rotationPitch,
				5f/16, 31f/16, -31f/16, 4f/16, 22f/16, 5.5f/16);
	}

	@Override
	public void updateWheels(){
		wheelAngle[0] += (float) Math.toDegrees(bogieRearSpeed/wheelRadii[0]);
		wheelAngle[1] += (float) Math.toDegrees(bogieFrontSpeed/wheelRadii[1]);
	}

	@Override
	public float getYawOffset(){
		return -180f;
	}

	@Override
	public RotaVec getPositionForPassenger(Entity passenger){
		return driverPos;
	}

	@Override
	public RotaVec getDismountPosition(Entity passenger){
		return dismountPos;
	}

	@Override
	public boolean shouldRiderSit(){
		return true;
	}

	@Override
	public RollerFrame getFrame(){
		return frame;
	}

	@Override
	public EnumCoupler getCouplerFront(){
		return EnumCoupler.BufferNChains750;
	}

	@Override
	public EnumCoupler getCouplerRear(){
		return EnumCoupler.BufferNChains750;
	}

	/* ----- Brake Screw ----- */
	private float brakeScrewPercentile;
	private float brakeScrewPercentilePrev;

	@Override
	public float getBrakeScrewPercentile(){
		return brakeScrewPercentile;
	}

	@Override
	public void setBrakeScrewPercentile(float f){
		brakeScrewPercentile = f;
	}

	@Override
	public float getBrakeScrewPercentilePrev(){
		return brakeScrewPercentilePrev;
	}

	@Override
	public void setBrakeScrewPercentilePrev(float f){
		brakeScrewPercentilePrev = f;
	}

	@Override
	public float getBrakeScrewIncrement(){
		return 0.005f;
	}

	@Override
	public float getBrakeScrewFreeStroke(){
		return 0.0f;
	}

	@Override
	public float getBrakeScrewRevolutions(){
		return 20f;
	}

	@Override
	public float getBrakeScrewStroke(){
		return 1.9f/16;
	}
}
