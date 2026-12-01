package net.railsofwar.row.stock.fleet.loco;

import net.minecraft.entity.Entity;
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

public class LocoFowler extends RollingStock implements IRegulatorA, IReverseA, AuxTractor.I, AuxSmoker.I{
	@SideOnly(Side.CLIENT)
	private SoundFirebox soundFirebox;
//	@SideOnly(Side.CLIENT)
//	private SoundFowlerWhistle soundWhistle;
//	private float whistlePercentilePrev;
//	private float whistlePercentile;
//	private boolean whistlePressed;
//	private boolean whistleDoublePressed;
//	private float loudnessWhistle = 0.001f;
//	private float pitchWhistle = 1.0f;
	public RotaVec driverPos;
	public RotaVec dismountPos;
//	public RotaVec whistlePos;
//	public RotaVec whistleDir;
	private RollerFrame2A frame;
	public final StephensonRadial valvegear;
	private AuxTractor tractor;
	@SideOnly(Side.CLIENT)
	private AuxSmoker smoker;

	public LocoFowler(World world){
		super(world);
		this.rearCouplerShift = 48f/16;
		this.frontCouplerShift = 38f/16;
		this.massBare = 16F;
		this.speedCap = 0.5F;
		this.wheelRadii = new float[]{4f/16, 4f/16};
		this.wheelAngle = new float[]{0F, 0F};
		this.wheelShift = new float[]{-8.5f/16, 8.5f/16};
		this.valvegear = new StephensonRadial(2f/16, 17f/16, 5f, 7.4875f, .75f/16, 14.3f/16, 3.5f/16, 6.5f/16, 15.9454f/16, 13f/16,
				6f/16f, new Vector2f(6f/16, 12.5f/16));
		this.init();
	}

	@Override
	public void init(){
		super.init();
		driverPos = new RotaVec(this, -8f/16, 3f/16, -30f/16);
		dismountPos = new RotaVec(this, -40f/16, 3f/16, -30f/16);
//		whistlePos = new RotaVec(this, 0, 27.5f/16, 5f/16);
//		whistleDir = new RotaVec(this, 0, 0.866f, 0.5f);
		frame = new RollerFrame2A(world, (float)posX, (float)posY, (float)posZ, rotationYaw, rotationPitch,
				wheelRadii[0], 8.5f/16, -8.5f/16, frame2stockOffset);
		tractor = new AuxTractor<>(this, 1.68f /*3,699 lbf, 1.677 tf*/, 0.01F, 15.0f,
				s->s.getReverseMult() > 0f,
				(s, e)->e*getReverseMultAbs()*getRegulatorMult());
		if(world.isRemote)
			smoker = new AuxSmoker(this, new RotaVec(frame, 0, 46f/16, 19.5f/16), axes.up, 10, 6f/16, .65f, .05f, .1f, .01f, .15f, .25f, .3f, 1f,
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
	public void updateUnits(){
		super.updateUnits();
//		whistlePos.onUpdate();
//		whistleDir.onUpdate();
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

	/* ----- Whistle ----- */
/*
	@Override
	public float getWhistlePercentilePrev(){
		return whistlePercentilePrev;
	}

	@Override
	public void setWhistlePercentilePrev(float f){
		whistlePercentilePrev = f;
	}

	@Override
	public float getWhistlePercentile(){
		return whistlePercentile;
	}

	@Override
	public void setWhistlePercentile(float f){
		whistlePercentile = f;
	}

	@Override
	public boolean getIsWhistlePressed(){
		return whistlePressed;
	}

	@Override
	public void setIsWhistlePressed(boolean b){
		whistlePressed = b;
	}

	@Override
	public boolean getIsWhistleDoublePressed(){
		return whistleDoublePressed;
	}

	@Override
	public void setIsWhistleDoublePressed(boolean b){
		whistleDoublePressed = b;
	}

	@Override
	public float getLoudnessWhistle(){
		return loudnessWhistle;
	}

	@Override
	public void setLoudnessWhistle(float f){
		loudnessWhistle = f;
	}

	@Override
	public float getPitchWhistle(){
		return pitchWhistle;
	}

	@Override
	public void setPitchWhistle(float f){
		pitchWhistle = f;
	}

	@Override
	public float getIncrement(){
		return 0.1f;
	}

	@Override
	public float getDecrement(){
		return 0.05f;
	}

	@Override
	public float getLoudnessBase(){
		return 1.0f;
	}

	@Override
	public float getLoudnessSpan(){
		return 1.5f;
	}

	@Override
	public float getMaxPitch(){
		return 1.1f;
	}
*/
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
