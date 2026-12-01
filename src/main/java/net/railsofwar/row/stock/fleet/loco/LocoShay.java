package net.railsofwar.row.stock.fleet.loco;

import net.minecraft.entity.Entity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.client.sound.SoundFirebox;
import net.railsofwar.row.stock.client.sound.SoundShayEngine;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.auxiliary.AuxSmoker;
import net.railsofwar.row.stock.core.auxiliary.AuxTractor;
import net.railsofwar.row.stock.core.enumeration.EnumCoupler;
import net.railsofwar.row.stock.core.plugin.IRegulatorA;
import net.railsofwar.row.stock.core.plugin.IReverseA;
import net.railsofwar.row.stock.core.roller.RollerFrame;
import net.railsofwar.row.stock.core.roller.RollerFrame2T2A;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static net.railsofwar.row.common.math.UtilMath.toDegrees;
import static net.railsofwar.row.common.math.UtilMath.toRevolutions;
import static net.railsofwar.row.stock.client.sound.HandlerStockSounds.shay_piston;
import static net.railsofwar.row.stock.core.UtilPhysics.minute;
import static net.railsofwar.row.stock.core.UtilPhysics.tick;

public class LocoShay extends RollingStock implements IReverseA, IRegulatorA, AuxTractor.I, AuxSmoker.I{
	@SideOnly(Side.CLIENT)
	private SoundFirebox soundFirebox;

	public final float gearRatio = 21/7f;

	public RotaVec shaftEngineDirFrontAx;
	public RotaVec shaftEngineDirFrontRef1;
	public RotaVec shaftEngineDirFrontRef2;
	public RotaVec shaftEnginePivotFront;

	public RotaVec shaftTruckDirFrontAx;
	public RotaVec shaftTruckDirFrontRef1;
	public RotaVec shaftTruckDirFrontRef2;
	public RotaVec shaftTruckPivotFront;
	
	public RotaVec shaftEngineDirRearAx;
	public RotaVec shaftEngineDirRearRef1;
	public RotaVec shaftEngineDirRearRef2;
	public RotaVec shaftEnginePivotRear;

	public RotaVec shaftTruckDirRearAx;
	public RotaVec shaftTruckDirRearRef1;
	public RotaVec shaftTruckDirRearRef2;
	public RotaVec shaftTruckPivotRear;

	public RotaVec driverPos;
	public RotaVec dismountPos;
	public RollerFrame2T2A frame;
	private AuxTractor tractor;

	@SideOnly(Side.CLIENT)
	private AuxSmoker smoker;

	@SideOnly(Side.CLIENT)
	private List<Pair<Pair<Integer, Integer>, SoundShayEngine>> loops;
	@SideOnly(Side.CLIENT)
	private List<Pair<Pair<Integer, Integer>, SoundShayEngine>> loops_b;

	public LocoShay(World world){
		super(world);
		this.rearCouplerShift = 78f/16;
		this.frontCouplerShift = 78f/16;
		this.massBare = 16.609f; // 36'616 lbs
		this.wheelRadii = new float[]{5f/16, 5f/16};
		this.wheelAngle = new float[]{45F, 45F};
		this.init();
	}

	@Override
	public void init(){
		super.init();
		this.frame = new RollerFrame2T2A(world, (float) posX, (float) posY, (float) posZ, rotationYaw, rotationPitch,
				wheelRadii[0], 43f/16, -43f/16, 4f/16, 18f/16, 8f/16);
		frame.forceRotations(this);

		shaftEngineDirFrontAx = new RotaVec(frame, 0, 0, -1).disableOrigin();
		shaftEngineDirFrontRef1 = new RotaVec(frame, 0, 1, 0).disableOrigin();
		shaftEngineDirFrontRef2 = new RotaVec(frame, 1, 0, 0).disableOrigin();
		shaftEnginePivotFront = new RotaVec(frame, -12f/16, -7f/16, 12f/16);

		shaftTruckDirFrontAx = new RotaVec(frame.truckFront, 0, 0, 1).disableOrigin();
		shaftTruckDirFrontRef1 = new RotaVec(frame.truckFront, 0, 1, 0).disableOrigin();
		shaftTruckDirFrontRef2 = new RotaVec(frame.truckFront, 1, 0, 0).disableOrigin();
		shaftTruckPivotFront = new RotaVec(frame.truckFront, -10f/16, 0f/16, -20f/16);
		
		shaftEngineDirRearAx = new RotaVec(frame, 0, 0, 1).disableOrigin();
		shaftEngineDirRearRef1 = new RotaVec(frame, 0, 1, 0).disableOrigin();
		shaftEngineDirRearRef2 = new RotaVec(frame, 1, 0, 0).disableOrigin();
		shaftEnginePivotRear = new RotaVec(frame, -12f/16, -7f/16, -12f/16);

		shaftTruckDirRearAx = new RotaVec(frame.truckRear, 0, 0, -1).disableOrigin();
		shaftTruckDirRearRef1 = new RotaVec(frame.truckRear, 0, 1, 0).disableOrigin();
		shaftTruckDirRearRef2 = new RotaVec(frame.truckRear, 1, 0, 0).disableOrigin();
		shaftTruckPivotRear = new RotaVec(frame.truckRear, -10f/16, 0f/16, 20f/16);

		tractor = new AuxTractor<>(this, 3.71F /* 8'177 Lbs, 3.709 tf*/, 0.03F, 15.0f,
				s->s.getReverseMult() > 0f,
				(s, e)->e*getReverseMultAbs()*getRegulatorMult());
		if(world.isRemote){
			smoker = new AuxSmoker(this, new RotaVec(frame, 0, 42f/16, 56.5f/16), axes.up, 3, 6f/16, .65f, .01f, .04f, .06f, .15f, .15f, .3f, 2f,
					(f)->160-(int)(Math.random()*30f), (f)->3f+16f*f);
		}
		
		driverPos = new RotaVec(this, -10f/16, 3f/16, -29f/16); // cabside controls right
		dismountPos = new RotaVec(this, -48f/16, -1f/16, -29f/16);
//		driverPos = new RotaVec(this, 10f/16, 3f/16, -29f/16); // cabside controls left
//		driverPos = new RotaVec(this, -20f/16, 9f/16, -29f/16); // cabside door view right
//		driverPos = new RotaVec(this, -40f/16, 5f/16, 45f/16); // front truck view
//		driverPos = new RotaVec(this, -40f/16, -8f/16, 15f/16); // engine view
//		driverPos = new RotaVec(this, -40f/16, -8f/16, -25f/16); // engine view
//		driverPos = new RotaVec(this, -25f/16, -8f/16, -20f/16); // engine view
//		driverPos = new RotaVec(frame, -20f/16, -16f/16, -18f/16); // engine view
//		driverPos = new RotaVec(frame, -40f/16, -16f/16, -10f/16); // engine view
	}

	@SideOnly(Side.CLIENT)
	public void addLoopingSounds(){
		super.addLoopingSounds();
		if(world.isRemote){
			if(soundFirebox == null) soundFirebox = new SoundFirebox(this);
			RoW.proxy.playSound(soundFirebox);
			loops = new ArrayList<>();
			loops.add(Pair.of(Pair.of(30, 35), new SoundShayEngine(this, SoundShayEngine.shay_loop_030)));
			loops.add(Pair.of(Pair.of(35, 40), new SoundShayEngine(this, SoundShayEngine.shay_loop_035)));
			loops.add(Pair.of(Pair.of(40, 50), new SoundShayEngine(this, SoundShayEngine.shay_loop_040)));
			loops.add(Pair.of(Pair.of(50, 60), new SoundShayEngine(this, SoundShayEngine.shay_loop_050)));
			loops.add(Pair.of(Pair.of(60, 75), new SoundShayEngine(this, SoundShayEngine.shay_loop_060)));
			loops.add(Pair.of(Pair.of(75, 90), new SoundShayEngine(this, SoundShayEngine.shay_loop_075)));
			loops.add(Pair.of(Pair.of(90, 105), new SoundShayEngine(this, SoundShayEngine.shay_loop_090)));
			loops.add(Pair.of(Pair.of(105, 125), new SoundShayEngine(this, SoundShayEngine.shay_loop_105)));
			loops.add(Pair.of(Pair.of(125, 150), new SoundShayEngine(this, SoundShayEngine.shay_loop_125)));
			loops.add(Pair.of(Pair.of(150, 175), new SoundShayEngine(this, SoundShayEngine.shay_loop_150)));
			loops.add(Pair.of(Pair.of(175, 300), new SoundShayEngine(this, SoundShayEngine.shay_loop_175)));
			loops_b = new ArrayList<>();
			loops_b.add(Pair.of(Pair.of(105, 125), new SoundShayEngine(this, SoundShayEngine.shay_loop_105b)));
			loops_b.add(Pair.of(Pair.of(125, 150), new SoundShayEngine(this, SoundShayEngine.shay_loop_125b)));
			loops_b.add(Pair.of(Pair.of(150, 175), new SoundShayEngine(this, SoundShayEngine.shay_loop_150b)));
			loops_b.add(Pair.of(Pair.of(175, 300), new SoundShayEngine(this, SoundShayEngine.shay_loop_175b)));
			loops_b.add(Pair.of(Pair.of(300, 500), new SoundShayEngine(this, SoundShayEngine.shay_loop_300b)));
			for(Pair<Pair<Integer, Integer>, SoundShayEngine> p : loops){
				p.getRight().silence();
				RoW.proxy.playSound(p.getRight());
			}
			for(Pair<Pair<Integer, Integer>, SoundShayEngine> p : loops_b){
				p.getRight().silence();
				RoW.proxy.playSound(p.getRight());
			}
		}
	}

	private void silenceLoops(boolean l, boolean lb){
		if(l)for(Pair<Pair<Integer, Integer>, SoundShayEngine> p : this.loops) p.getRight().silence();
		if(lb)for(Pair<Pair<Integer, Integer>, SoundShayEngine> p : this.loops_b) p.getRight().silence();
	}

	@Override
	public void updateUnits(){
		super.updateUnits();

		if(shaftEngineDirFrontAx != null) shaftEngineDirFrontAx.onUpdate();
		if(shaftEngineDirFrontRef1 != null) shaftEngineDirFrontRef1.onUpdate();
		if(shaftEngineDirFrontRef2 != null) shaftEngineDirFrontRef2.onUpdate();
		if(shaftEnginePivotFront != null) shaftEnginePivotFront.onUpdate();

		if(shaftTruckDirFrontAx != null) shaftTruckDirFrontAx.onUpdate();
		if(shaftTruckDirFrontRef1 != null) shaftTruckDirFrontRef1.onUpdate();
		if(shaftTruckDirFrontRef2 != null) shaftTruckDirFrontRef2.onUpdate();
		if(shaftTruckPivotFront != null) shaftTruckPivotFront.onUpdate();

		if(shaftEngineDirRearAx != null) shaftEngineDirRearAx.onUpdate();
		if(shaftEngineDirRearRef1 != null) shaftEngineDirRearRef1.onUpdate();
		if(shaftEngineDirRearRef2 != null) shaftEngineDirRearRef2.onUpdate();
		if(shaftEnginePivotRear != null) shaftEnginePivotRear.onUpdate();

		if(shaftTruckDirRearAx != null) shaftTruckDirRearAx.onUpdate();
		if(shaftTruckDirRearRef1 != null) shaftTruckDirRearRef1.onUpdate();
		if(shaftTruckDirRearRef2 != null) shaftTruckDirRearRef2.onUpdate();
		if(shaftTruckPivotRear != null) shaftTruckPivotRear.onUpdate();

		if(driverPos != null) driverPos.onUpdate();
	}

	@Override
	public void onUpdate(){
		super.onUpdate();
	}

	public void adaptSounds(float rpm){
		float a = 105f;
		float b = 175f;
		for(Pair<Pair<Integer, Integer>, SoundShayEngine> pair : loops){
			float r0 = pair.getLeft().getLeft();
			float r1 = pair.getLeft().getRight();
			float v = rpm <= a ? 1f : rpm >= b ? 0f : ((b - rpm) / (b - a));
			if(rpm > r0 && rpm <= r1){
				float p = 1f + 0.5f * ((rpm - r0) / r0);
				pair.getRight().set(v, p);
			}else{
				pair.getRight().silenceTarget();
			}
		}
		for(Pair<Pair<Integer, Integer>, SoundShayEngine> pair : loops_b){
			float r0 = pair.getLeft().getLeft();
			float r1 = pair.getLeft().getRight();
			float v = rpm <= a ? 0f : rpm >= b ? 1f : ((rpm - a) / (b - a));
			if(rpm > r0 && rpm <= r1){
				float p = 1f + 0.5f * ((rpm - r0) / r0);
				pair.getRight().set(v, p);
			}else{
				pair.getRight().silenceTarget();
			}
		}
	}

	@Override
	public void updateWheels(){
		crankRPM = toRevolutions(speed/wheelRadii[0])*gearRatio*minute/tick;
		crankAngle -= toDegrees(speed/wheelRadii[0])*gearRatio;
		crankAngle = crankAngle%(3*360);
		float a = MathHelper.wrapDegrees(crankAngle);
		float r = Math.abs(crankRPM);
		float threshold = 30f; // todo
		boolean flag = true;// getRegulatorMult() > 0;
		if(world.isRemote){
			if(r > threshold && flag)
				adaptSounds(r);
			else{
				silenceLoops(true, true);
			}
		}
		if(!world.isRemote && flag && r  < threshold){
			byte crankQuad;
			if(a < -90F) crankQuad = 0;
			else if(a > -90 && a < 0) crankQuad = 1;
			else if(a > 0 && a < 90) crankQuad = 2;
			else crankQuad = 3;
			if(crankQuad != crankQuadPrev)
				world.playSound(null, posX, posY, posZ, shay_piston, SoundCategory.NEUTRAL, 1F, 1.0F+0.2F*getReverseMultAbs());
			crankQuadPrev = crankQuad;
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
	public AuxTractor get(){
		return tractor;
	}

	@Override
	public List<AuxSmoker> getSmokerList(){
		return Collections.singletonList(smoker);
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
}
