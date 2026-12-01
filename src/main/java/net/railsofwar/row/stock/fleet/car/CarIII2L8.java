package net.railsofwar.row.stock.fleet.car;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.enumeration.EnumCoupler;
import net.railsofwar.row.stock.core.plugin.IBrakeScrew;
import net.railsofwar.row.stock.core.roller.RollerFrame;
import net.railsofwar.row.stock.core.roller.RollerFrame2A;

public class CarIII2L8 extends RollingStock implements IBrakeScrew{
	private RollerFrame2A frame;
	public RotaVec riderPosCentral;
	public RotaVec riderPosBrake;
	public RotaVec dismountPos;

	public CarIII2L8(World world){
		super(world);
		this.massBare = 3f;
		this.setSize(42f/16, 40f/16);
		this.rearCouplerShift = 71f/16;
		this.frontCouplerShift = 71f/16;
		this.riderPosCentral = new RotaVec(this, 0f/16, 3f/16, 0f/16);
		this.riderPosBrake = new RotaVec(this, 8.5f/16, 3f/16, -54f/16);
		this.dismountPos = new RotaVec(this, -40f/16, 3f/16, -54f/16);
		this.init();
	}

	@Override
	public void init(){
		super.init();
		this.frame = new RollerFrame2A(world, (float) posX, (float) posY, (float) posZ, rotationYaw, rotationPitch,
				wheelRadii[0], 32f/16, -32f/16, frame2stockOffset);
	}

	@Override
	public RotaVec getPositionForPassenger(Entity passenger){
		return passenger == passengers.get(0) ? riderPosBrake : riderPosCentral;
	}

	@Override
	public RotaVec getDismountPosition(Entity passenger){
		return dismountPos;
	}

	@Override
	protected void addPassenger(Entity passenger){
		if(passenger.getRidingEntity() != this){
			throw new IllegalStateException("Use x.startRiding(y), not y.addPassenger(x)");
		}else{
//			if(!passenger.isSprinting())
			passengers.put(0, passenger);
//			else
//				passengers.put(1, passenger);
		}
	}

	@Override
	public int getMaxPassengerIndex(){
		return 0;
	}

	@Override
	public boolean canControl(Entity entity){
		return entity == passengers.get(0);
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
