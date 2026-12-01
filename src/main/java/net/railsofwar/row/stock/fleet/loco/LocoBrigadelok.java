package net.railsofwar.row.stock.fleet.loco;

import net.minecraft.entity.Entity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.client.sound.SoundFirebox;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.auxiliary.AuxSmoker;
import net.railsofwar.row.stock.core.auxiliary.AuxTractor;
import net.railsofwar.row.stock.core.enumeration.EnumCoupler;
import net.railsofwar.row.stock.core.plugin.IRegulatorA;
import net.railsofwar.row.stock.core.plugin.IReverseA;
import net.railsofwar.row.stock.core.roller.RollerFrame;
import net.railsofwar.row.stock.core.roller.RollerFrame2A;
import net.railsofwar.row.stock.core.valvegear.StephensonRadial;

import javax.vecmath.Vector2f;
import java.util.Collections;
import java.util.List;

public class LocoBrigadelok extends RollingStock implements IRegulatorA, IReverseA, AuxTractor.I, AuxSmoker.I{
	@SideOnly(Side.CLIENT)
	private SoundFirebox soundFirebox;
	public RotaVec driverPos;
	public RotaVec dismountPos;
	private RollerFrame2A frame;
	// public final StephensonRadial valvegear;
	private AuxTractor tractor;
	@SideOnly(Side.CLIENT)
	private AuxSmoker smoker;

	public LocoBrigadelok(World world){
		super(world);
		this.rearCouplerShift = 60f/16;
		this.frontCouplerShift = 48f/16;
		this.massBare = 12F;
		this.speedCap = 0.5F;
		this.wheelRadii = new float[]{5f/16, 5f/16};
		this.wheelAngle = new float[]{0F, 0F};
		this.wheelShift = new float[]{-8.5f/16, 8.5f/16};
//		this.valvegear = new StephensonRadial(2f/16, 17f/16, 5f, 7.4875f, .75f/16, 14.3f/16, 3.5f/16, 6.5f/16, 15.9454f/16, 13f/16,
//				6f/16f, new Vector2f(6f/16, 12.5f/16));
		this.init();
	}

	@Override
	public void init(){
		super.init();
		driverPos = new RotaVec(this, -12f/16, -5f/16, -48f/16);
		dismountPos = new RotaVec(this, -40f/16, 3f/16, -30f/16);
		frame = new RollerFrame2A(world, (float)posX, (float)posY, (float)posZ, rotationYaw, rotationPitch,
				5f/16, 7.5f/16, -8f/16, 8f/16);
		tractor = new AuxTractor<>(this, 2.04f, 0.01F, 15.0f,
				s->s.getReverseMult() > 0f,
				(s, e)->e*getReverseMultAbs()*getRegulatorMult());
		if(world.isRemote)
			smoker = new AuxSmoker(this, new RotaVec(frame, 0, 55f/16, 36f/16), axes.up, 10, 6f/16, .65f, .05f, .1f, .01f, .15f, .25f, .3f, 1f,
					(f)->80-(int)(Math.random()*30f), (f)->2f+8f*f);
	}

	@SideOnly(Side.CLIENT)
	public void addLoopingSounds(){
		super.addLoopingSounds();
		if(world.isRemote){
			if(soundFirebox == null) soundFirebox = new SoundFirebox(this);
			RoW.proxy.playSound(soundFirebox);
		}
	}

	@Override
	public void onUpdate(){
		super.onUpdate();
//		spawnParticle(EnumParticleTypes.SMOKE_NORMAL, couplerPosFront);
//		spawnParticle(EnumParticleTypes.REDSTONE, couplerPosRear);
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
	public AuxTractor get(){
		return tractor;
	}

	@Override
	public List<AuxSmoker> getSmokerList(){
		return Collections.singletonList(smoker);
	}

	/* ----- Frame ----- */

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

	/* ----- Regulator ----- */

	private int regulator;
	private boolean isRegulatorZeroed;

	@Override
	public int getRegulatorMax(){
		return 180;
	}

	@Override
	public int getRegulator(){
		return regulator;
	}

	@Override
	public void setRegulator(int r){
		regulator = r;
	}

	@Override
	public boolean getIsRegulatorZeroed(){
		return isRegulatorZeroed;
	}

	@Override
	public void setIsRegulatorZeroed(boolean b){
		isRegulatorZeroed = b;
	}

	/* ----- Reverse ----- */

	private int reverse;
	private boolean isReverseZeroed;

	@Override
	public int getReverseMax(){
		return 150;
	}

	@Override
	public int getReverse(){
		return reverse;
	}

	@Override
	public void setReverse(int r){
		reverse = r;
	}

	@Override
	public boolean getIsReverseZeroed(){
		return isReverseZeroed;
	}

	@Override
	public void setIsReverseZeroed(boolean b){
		isReverseZeroed = b;
	}
}
