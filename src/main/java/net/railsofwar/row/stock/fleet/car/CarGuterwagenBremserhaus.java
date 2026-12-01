package net.railsofwar.row.stock.fleet.car;

import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.core.plugin.IBrakeScrew;
import net.railsofwar.row.stock.core.roller.RollerFrame2A;

public class CarGuterwagenBremserhaus extends CarGuterwagen implements IBrakeScrew{
	public CarGuterwagenBremserhaus(World world){
		super(world);
		this.rearCouplerShift = 58f/16;
		this.frontCouplerShift = 58f/16;
		this.driverPos = new RotaVec(this, 0f/16, 22f/16, -40f/16);
		this.dismountPos = new RotaVec(this, -40f/16, 2f/16, -40f/16);
		this.init();
	}

	@Override
	public void init(){
		super.init();
		this.frame = new RollerFrame2A(world, (float) posX, (float) posY, (float) posZ, rotationYaw, rotationPitch,
				wheelRadii[0], 23f/16, -23f/16, frame2stockOffset);
	}

	@Override
	public void onUpdate(){
		super.onUpdate();
//		spawnParticle(EnumParticleTypes.SMOKE_NORMAL, couplerPosFront);
//		spawnParticle(EnumParticleTypes.REDSTONE, couplerPosRear);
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
