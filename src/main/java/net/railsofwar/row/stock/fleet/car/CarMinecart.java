package net.railsofwar.row.stock.fleet.car;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.enumeration.EnumCoupler;
import net.railsofwar.row.stock.core.roller.RollerFrame;
import net.railsofwar.row.stock.core.roller.RollerFrame2A;

public class CarMinecart extends RollingStock{
	private RollerFrame2A frame;
	public RotaVec driverPos;
	public RotaVec dismountPos;

	public CarMinecart(World world){
		super(world);
		this.setSize(26f/16, 13f/16);
		this.massBare = 0.5F;
		this.rearCouplerShift = 19.5f/16;
		this.frontCouplerShift = 19.5f/16;
		this.speedCap = 1f;
		this.wheelRadii = new float[]{3f/16, 3f/16};
		this.driverPos = new RotaVec(this, 0f/16, 0f/16, 0f/16);
		this.dismountPos = new RotaVec(this, -40f/16, 0f/16, 0f/16);
		this.init();
	}

	@Override
	public void init(){
		super.init();
		this.frame = new RollerFrame2A(world, (float) posX, (float) posY, (float) posZ, rotationYaw, rotationPitch,
				wheelRadii[0], 7f/16, -7f/16, frame2stockOffset);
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
	public RollerFrame getFrame(){
		return frame;
	}

	@Override
	public EnumCoupler getCouplerFront(){
		return EnumCoupler.LinkNPinMining750;
	}

	@Override
	public EnumCoupler getCouplerRear(){
		return EnumCoupler.LinkNPinMining750;
	}

	@Override
	protected void addPassenger(Entity passenger){
		if(passenger.getRidingEntity() != this){
			throw new IllegalStateException("Use x.startRiding(y), not y.addPassenger(x)");
		}else{
			passengers.put(0, passenger);
		}
	}
}
