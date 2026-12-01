package net.railsofwar.row.stock.fleet.loco;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.client.sound.SoundMinelokMotor;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.auxiliary.AuxTractor;
import net.railsofwar.row.stock.core.enumeration.EnumCoupler;
import net.railsofwar.row.stock.core.plugin.IRegulatorD2;
import net.railsofwar.row.stock.core.plugin.IReverseD3;
import net.railsofwar.row.stock.core.roller.RollerFrame;
import net.railsofwar.row.stock.core.roller.RollerFrame2A;

public class LocoMinelok extends RollingStock implements IReverseD3, IRegulatorD2, AuxTractor.I{
	@SideOnly(Side.CLIENT)
	private SoundMinelokMotor soundMotor;
	public RotaVec driverPos;
	public RotaVec dismountPos;
	private RollerFrame2A frame;
	private AuxTractor tractor;

	public LocoMinelok(World world){
		super(world);
		this.setSize(26/16f, 28/16f);
		this.rearCouplerShift = 31f/16;
		this.frontCouplerShift = 26f/16;
		this.massBare = 3F;
		this.speedCap = 0.3F;
		this.frame2stockOffset = 0f;
		this.wheelRadii = new float[]{3f/16, 3f/16};
		this.wheelAngle = new float[]{0F, 0F};
		this.init();
	}

	@Override
	public void init(){
		super.init();
		this.frame = new RollerFrame2A(world, (float) posX, (float) posY, (float) posZ, rotationYaw, rotationPitch,
				wheelRadii[0], 7.5f/16, -7.5f/16, frame2stockOffset);
		tractor = new AuxTractor<>(this, 1.5f, 0.01F, 15.0f,
				s->s.getReverseMult() > 0f,
				(s, e)->e*getReverseMultAbs()*getRegulatorMult());
		driverPos = new RotaVec(this, 0f/16, 2f/16, -22f/16);
		dismountPos = new RotaVec(this, -40f/16, 2f/16, -22f/16);
	}

	@SideOnly(Side.CLIENT)
	public void addLoopingSounds(){
		super.addLoopingSounds();
		if(world.isRemote){
			if(soundMotor == null) soundMotor = new SoundMinelokMotor(this);
			RoW.proxy.playSound(soundMotor);
		}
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
	public AuxTractor get(){
		return tractor;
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
	public boolean canBeCollidedWith(){
		return true;
	}

	private EnumReserveP3 reverse = EnumReserveP3.NEUTRAL;
	private EnumRegulatorP2 regulator = EnumRegulatorP2.STOP;

	@Override
	public EnumReserveP3 getReverse(){
		return reverse;
	}

	@Override
	public void setReverse(EnumReserveP3 state){
		reverse = state;
	}

	@Override
	public EnumRegulatorP2 getRegulator(){
		return regulator;
	}

	@Override
	public void setRegulator(EnumRegulatorP2 state){
		regulator = state;
	}

	@Override
	public boolean doSound(){
		return true;
	}
}
