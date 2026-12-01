package net.railsofwar.row.stock.fleet.loco;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.client.sound.SoundFirebox;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.UtilPhysics;
import net.railsofwar.row.stock.core.enumeration.EnumCoupler;
import net.railsofwar.row.stock.core.plugin.IRegulatorD5;
import net.railsofwar.row.stock.core.plugin.IReverseD3;
import net.railsofwar.row.stock.core.roller.RollerFrameM2A1T2A;

public class LocoPakisBaru extends RollingStock implements IReverseD3, IRegulatorD5{
	@SideOnly(Side.CLIENT)
	private SoundFirebox soundFirebox;
	private EnumReserveP3 reverse = EnumReserveP3.NEUTRAL;
	private EnumRegulatorP5 regulator = EnumRegulatorP5.STOP;
	private float tractiveEffort;
	private float speedRelease;
	private float effortFactor;
	public RotaVec driverPos;
	public RotaVec dismountPos;
	private RollerFrameM2A1T2A frame;
	public byte nextPass;

	public LocoPakisBaru(World world){
		super(world);
		this.rearCouplerShift = 40.5f/16;
		this.frontCouplerShift = 58.5f/16;
		this.massBare = 11F;
		this.tractiveEffort = 8.07F;
		this.speedRelease = 0.21F;
		this.speedCap = 0.5F;
		this.wheelRadii = new float[]{5f/16, 5f/16};
		this.driverPos = new RotaVec(this, -10f/16, -0f/16, -24f/16);
		this.dismountPos = new RotaVec(this, -40f/16, -0f/16, -24f/16);
		this.init();
	}

	@Override
	public void init(){
		super.init();
		this.frame = new RollerFrameM2A1T2A(world, (float) posX, (float) posY, (float) posZ, rotationYaw, rotationPitch,
				wheelRadii[0], 18f/16, -18f/16, frame2stockOffset, 17.5f/16, 26f/16, 11f/16);
	}

	@SideOnly(Side.CLIENT)
	public void addLoopingSounds(){
		super.addLoopingSounds();
		if(world.isRemote){
			if(soundFirebox == null) soundFirebox = new SoundFirebox(this);
			RoW.proxy.playSound(soundFirebox);
		}
	}

	@SideOnly(Side.CLIENT)
	public void restartMotor(){
		if(world.isRemote){
//			RoW.proxy.stopSound(soundMotor);
//			switch(getRegulator()){
//				case GO_I: soundMotor = new SoundDieselMotor(this, SoundDieselMotor.KOF_MOTOR_1); break;
//				case GO_II: soundMotor = new SoundDieselMotor(this, SoundDieselMotor.KOF_MOTOR_2); break;
//				case GO_III: soundMotor = new SoundDieselMotor(this, SoundDieselMotor.KOF_MOTOR_3); break;
//				case GO_IV: soundMotor = new SoundDieselMotor(this, SoundDieselMotor.KOF_MOTOR_4); break;
//				case GO_V: soundMotor = new SoundDieselMotor(this, SoundDieselMotor.KOF_MOTOR_5); break;
//				default: soundMotor = new SoundDieselMotor(this, SoundDieselMotor.KOF_MOTOR_0); break;
//			}
//			RoW.proxy.playSound(soundMotor);
		}
	}

	@Override
	public void onUpdate(){
		super.onUpdate();
		if(getReverseMult() != 0 && getRegulatorMult() > 0){
			float massCompound = getMassCompound(getReverseMult() > 0);
			float motion = getTractiveEffort()*getReverseMultAbs()*getRegulatorMult()/massCompound*UtilPhysics.tick;
			applyMotionCompound(getReverseMult() > 0, motion);
		}
	}

	public float getTractiveEffort(){
		if(Math.abs(speed) < speedRelease){
			return tractiveEffort;
		}else{
			return (float) Math.max(0F, tractiveEffort-effortFactor*(Math.abs(speed)-Math.sqrt(speedRelease)));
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
	public RollerFrameM2A1T2A getFrame(){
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
