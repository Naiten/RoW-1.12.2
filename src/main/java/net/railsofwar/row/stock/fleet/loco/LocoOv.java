package net.railsofwar.row.stock.fleet.loco;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.enumeration.EnumCoupler;
import net.railsofwar.row.stock.core.plugin.IRegulatorD5;
import net.railsofwar.row.stock.core.plugin.IReverseD3;
import net.railsofwar.row.stock.core.roller.RollerFrame;
import net.railsofwar.row.stock.core.roller.RollerFrame2A;
import net.railsofwar.row.stock.core.valvegear.Walschaert;

public class LocoOv extends RollingStock implements IReverseD3, IRegulatorD5{
	public RotaVec driverPos;
	public RotaVec dismountPos;
	private RollerFrame2A frame;
	private float tractiveEffort;
	private float speedRelease;
	public final Walschaert valvegear;

	public LocoOv(World world){
		super(world);
		this.setSize(8f/16, 0.5F);
		this.rearCouplerShift = 67f/16;
		this.frontCouplerShift = 92f/16;
		this.massBare = 18F;
		this.speedCap = 0.5F;
		this.tractiveEffort = 3.07F;
		this.speedRelease = 0.07F;
		this.wheelRadii = new float[]{8f/16, 8f/16};
		this.wheelAngle = new float[]{0F, 0F};
		this.valvegear = new Walschaert(5f/16, 42f/16, 0f,
				3f/16, 25f/16, 7.5969f/16,
				22f/16, 8f/16, 26f/16, 3.0f/16,
				16f/16, 1f/16,
				6f/16, 3.5f/16, 7f/16, 11.5f/16);
		this.init();
	}

	@Override
	public void init(){
		super.init();
		driverPos = new RotaVec(this, -40f/16, 5f/16, 45f/16);
		dismountPos = new RotaVec(this, -40f/16, 5f/16, 45f/16);
		frame = new RollerFrame2A(world, (float) posX, (float) posY, (float) posZ, rotationYaw, rotationPitch,
				wheelRadii[0], 8f/16, 8f/16, frame2stockOffset);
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
	protected void addPassenger(Entity passenger){
		if(passenger.getRidingEntity() != this){
			throw new IllegalStateException("Use x.startRiding(y), not y.addPassenger(x)");
		}else{
			passengers.put(0, passenger);
		}
	}

	@Override
	public void onUpdate(){
		super.onUpdate();
//		float motion = getTractiveEffort()/massBare;
//		applyMotionSelfForward(motion*(reverse.ordinal()-1F)*regulator.ordinal()/100F);
//		setMotionSelf(0f);
	}

	public float getTractiveEffort(){
		if(Math.abs(speed) < speedRelease){
			return tractiveEffort;
		}else{
			return (float) Math.max(0F, tractiveEffort-1.0f*(Math.abs(speed)-Math.sqrt(speedRelease)));
		}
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

	@Override
	public boolean canBeCollidedWith(){
		return true;
	}

	@Override
	public boolean canBePushed(){
		return false;
	}

	private EnumReserveP3 reverse = EnumReserveP3.NEUTRAL;
	private EnumRegulatorP5 regulator = EnumRegulatorP5.STOP;

	@Override
	public EnumReserveP3 getReverse(){
		return reverse;
	}

	@Override
	public void setReverse(EnumReserveP3 state){
		reverse = state;
	}

	@Override
	public EnumRegulatorP5 getRegulator(){
		return regulator;
	}

	@Override
	public void setRegulator(EnumRegulatorP5 state){
		regulator = state;
	}

	@Override
	public boolean doSound(){
		return false;
	}
}
