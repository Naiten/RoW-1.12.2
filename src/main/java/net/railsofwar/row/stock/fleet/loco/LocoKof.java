package net.railsofwar.row.stock.fleet.loco;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.client.sound.SoundDieselMotor;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.auxiliary.AuxSmoker;
import net.railsofwar.row.stock.core.auxiliary.AuxTractor;
import net.railsofwar.row.stock.core.enumeration.EnumCoupler;
import net.railsofwar.row.stock.core.plugin.IRegulatorD5;
import net.railsofwar.row.stock.core.plugin.IReverseD3;
import net.railsofwar.row.stock.core.roller.RollerFrame;
import net.railsofwar.row.stock.core.roller.RollerFrame2A;

import java.util.Collections;
import java.util.List;

public class LocoKof extends RollingStock implements IReverseD3, IRegulatorD5, AuxTractor.I, AuxSmoker.I{
	@SideOnly(Side.CLIENT)
	private SoundDieselMotor soundMotor;
	private EnumReserveP3 reverse = EnumReserveP3.NEUTRAL;
	private EnumRegulatorP5 regulator = EnumRegulatorP5.STOP;
	public RotaVec frontPlate;
	public RotaVec footRight;
	public RotaVec footLeft;
	public RotaVec driverPos;
	public RotaVec dismountPos;
	public byte nextPass;
	private RollerFrame2A frame;
	private AuxTractor tractor;
	@SideOnly(Side.CLIENT)
	private AuxSmoker smoker;

	public LocoKof(World world){
		super(world);
		this.rearCouplerShift = 45f/16;
		this.frontCouplerShift = 42f/16;
		this.massBare = 11F;
		this.speedCap = 0.5F;
		this.frontPlate = new RotaVec(this, -16f/16, -8f/16, 20f/16);
		this.footRight = new RotaVec(this, -20f/16, 5f/16, -28f/16);
		this.footLeft = new RotaVec(this, 20f/16, 5f/16, -28f/16);
		this.driverPos = new RotaVec(this, -10f/16, -0f/16, -24f/16);
		this.dismountPos = new RotaVec(this, -40f/16, -0f/16, -24f/16);
		this.init();
	}

	@Override
	public void init(){
		super.init();
		this.frame = new RollerFrame2A(world, (float) posX, (float) posY, (float) posZ, rotationYaw, rotationPitch,
				wheelRadii[0], 18f/16, -18f/16, frame2stockOffset);
		tractor = new AuxTractor<>(this, 2.70f, 0.15f, 2.0f,
				s->s.getReverseMult() > 0f,
				(s, e)->e*getReverseMultAbs()*getRegulatorMult());
		if(world.isRemote) smoker = new AuxSmoker(this, new RotaVec(frame, 4f/16, 40f/16, 4f/16), axes.up,
				5, 6f/16, .45f, .02f, .10f, .09f, .15f, .25f, .3f, 0.5f,
				(f)->60-(int)(Math.random()*30f), (f)->2f+8f*f);
	}

	@SideOnly(Side.CLIENT)
	public void addLoopingSounds(){
		super.addLoopingSounds();
		if(world.isRemote){
			if(soundMotor == null) soundMotor = new SoundDieselMotor(this, SoundDieselMotor.KOF_MOTOR_0);
			RoW.proxy.playSound(soundMotor);
		}
	}

	@SideOnly(Side.CLIENT)
	public void restartMotor(){
		if(world.isRemote){
			RoW.proxy.stopSound(soundMotor);
			switch(getRegulator()){
				case GO_I: soundMotor = new SoundDieselMotor(this, SoundDieselMotor.KOF_MOTOR_1); break;
				case GO_II: soundMotor = new SoundDieselMotor(this, SoundDieselMotor.KOF_MOTOR_2); break;
				case GO_III: soundMotor = new SoundDieselMotor(this, SoundDieselMotor.KOF_MOTOR_3); break;
				case GO_IV: soundMotor = new SoundDieselMotor(this, SoundDieselMotor.KOF_MOTOR_4); break;
				case GO_V: soundMotor = new SoundDieselMotor(this, SoundDieselMotor.KOF_MOTOR_5); break;
				default: soundMotor = new SoundDieselMotor(this, SoundDieselMotor.KOF_MOTOR_0); break;
			}
			RoW.proxy.playSound(soundMotor);
		}
	}

	@Override
	public AuxTractor get(){
		return tractor;
	}

	@Override
	public List<AuxSmoker> getSmokerList(){
		return Collections.singletonList(smoker);
	}

	@Override
	public RotaVec getPositionForPassenger(Entity passenger){
		if(passenger.getRidingEntity() == this && this.isPassenger(passenger)){
			if(passengers.get(0) == passenger)
				return driverPos;
			else if(passengers.get(1) == passenger)
				return footLeft;
			else if(passengers.get(2) == passenger)
				return footRight;
			else if(passengers.get(3) == passenger)
				return frontPlate;
		}
		return driverPos;
	}

	@Override
	protected void addPassenger(Entity passenger) {
		addPassenger(this.nextPass, passenger);
	}

	@Override
	public void updateUnits() {
		super.updateUnits();
		this.frontPlate.onUpdate();
		this.footRight.onUpdate();
		this.footLeft.onUpdate();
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
		return EnumCoupler.BufferNChains750;
	}

	@Override
	public EnumCoupler getCouplerRear(){
		return EnumCoupler.BufferNChains750;
	}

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
		return true;
	}
}
