package net.railsofwar.row.stock.core;

import com.google.common.collect.Lists;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.*;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.common.Config;
import net.railsofwar.row.common.math.rota.RotaCord;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.RoWStock;
import net.railsofwar.row.stock.client.sound.SoundStockRoll;
import net.railsofwar.row.stock.client.sound.SoundStockSkirr;
import net.railsofwar.row.stock.core.auxiliary.AuxSmoker;
import net.railsofwar.row.stock.core.auxiliary.AuxTractor;
import net.railsofwar.row.stock.core.enumeration.EnumCoupler;
import net.railsofwar.row.stock.core.plugin.*;
import net.railsofwar.row.stock.core.roller.IRoller;
import net.railsofwar.row.stock.core.roller.RollerFrame;
import net.railsofwar.row.stock.packets.PacketNBT;
import net.railsofwar.row.stock.packets.PacketPosition;
import net.railsofwar.row.stock.packets.PacketRequestServerNBTData;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.railsofwar.row.common.Config.allowCouplerOverstretch;
import static net.railsofwar.row.common.Config.skipStockUpdates;
import static net.railsofwar.row.common.math.UtilMath.dist;
import static net.railsofwar.row.common.math.UtilMath.toRevolutions;
import static net.railsofwar.row.stock.client.sound.HandlerStockSounds.coupler_break;
import static net.railsofwar.row.stock.core.UtilPhysics.*;

public abstract class RollingStock extends Entity implements IRoller{
	public float crankAngle;
	public float crankRPM;
	protected byte crankQuadPrev;
	@SideOnly(Side.CLIENT)
	private SoundStockRoll soundRoll;
	@SideOnly(Side.CLIENT)
	private SoundStockSkirr soundSkirr;
	public float frame2stockOffset;
	public float bogieRearAngle;
	public float bogieFrontAngle;
	public float bogieRearAnglePrev;
	public float bogieFrontAnglePrev;
	protected float bogieRearSpeed;
	protected float bogieFrontSpeed;
	public float[] wheelAngle;
	public float[] wheelRadii;
	public float[] wheelShift;
	public float speed;
	public float speedCap;
	protected float unitX;
	protected float unitY;
	protected float unitZ;
	protected float massBare; // metric tonnes
	//	private float massWorking;
	public boolean drawPoints;
	public boolean couplingModeOn;
	public float rearCouplerShift;
	public float frontCouplerShift;
	public double couplerStretchRear;
	public double couplerStretchFront;
	public RotaCord axes;
	public RotaVec couplerPosFront;
	public RotaVec couplerPosRear;
	public RotaVec couplerAxisPosFront;
	public RotaVec couplerAxisPosRear;
    public boolean renderCouplerRear;
    public boolean renderCouplerFront;
	public String UUID; //Overrides Vanilla UUID usage.
	public String frontCartUUID = "";
	public String rearCartUUID = "";
	public RollingStock couplerCartFront;
	public RollingStock couplerCartRear;
	private boolean couplerFindFlag;
	private int couplerFindCount;
	private int couplerFindTimer;
	private boolean needsUpdate1 = true;
	private boolean needsUpdate2 = true;
	private int mapId;
	private int updateTick;
	public Map<Integer, Entity> passengers;

	public abstract EnumCoupler getCouplerFront();

	public abstract EnumCoupler getCouplerRear();

	public final EnumCoupler getCouplerRespective(boolean front){
		return front ? getCouplerFront() : getCouplerRear();
	}

	public final RotaVec getCouplerPosRespective(boolean front){
		return front ? couplerPosFront : couplerPosRear;
	}

	public RollingStock(World world){
		super(world);
		if(world.isRemote) setRenderDistanceWeight(3f);
		this.passengers = new HashMap<>();
		this.setSize(32f/16, 40f/16);
		this.speedCap = 0.5F;
		this.drawPoints = true;
		this.frame2stockOffset = 8f/16;
		this.rearCouplerShift = 32f/16;
		this.frontCouplerShift = 32f/16;
		this.massBare = 4F;
		this.wheelAngle = new float[]{0F, 0F};
		this.wheelRadii = new float[]{6f/16, 6f/16};
		this.UUID = String.valueOf(this.getUniqueID());
		this.addTag("stock");
		initiateCouplerFind();
		addToMap();
	}

	public void addToMap(){
		mapId = RoW.getRespectiveStockMap(world).size();
		RoW.getRespectiveStockMap(world).put(mapId, this);
	}

	public void init(){
		axes = new RotaCord(this);
		this.couplerPosRear = new RotaVec(this, 0F, 0F, -rearCouplerShift);
		this.couplerPosFront = new RotaVec(this, 0F, 0F, frontCouplerShift);
		this.couplerAxisPosRear = new RotaVec(this, 0F, 0F, -rearCouplerShift+5.5f/16);
		this.couplerAxisPosFront = new RotaVec(this, 0F, 0F, frontCouplerShift-5.5f/16);
		if(world.isRemote) addLoopingSounds();
	}

	@SideOnly(Side.CLIENT)
	public void addLoopingSounds(){
		if(world.isRemote){
			if(soundRoll == null){
				soundRoll = new SoundStockRoll(this);
				RoW.proxy.playSound(soundRoll);
			}
			if(soundSkirr == null){
				soundSkirr = new SoundStockSkirr(this);
				RoW.proxy.playSound(soundSkirr);
			}
		}
	}

	@Override
	protected void entityInit(){
		//this.dataManager.register(CRITICAL, Byte.valueOf((byte)0));
	}

	@Override
	public EnumActionResult applyPlayerInteraction(EntityPlayer player, Vec3d vec, EnumHand hand){
		return EnumActionResult.PASS;
	}

	@Override
	public boolean processInitialInteract(EntityPlayer player, EnumHand hand){
		if(player.isSneaking() || !canBeRidden(player)) return false;
		else if(!this.world.isRemote && getPositionForPassenger(player) != null) player.startRiding(this);
		return true;
	}

	@Override
	public boolean attackEntityFrom(DamageSource damageSource, float amount){
		if(damageSource.getImmediateSource() instanceof EntityPlayer && damageSource.getImmediateSource().isSneaking() && !world.isRemote){
			this.setDead();
			this.world.removeEntity(this);
			return true;
		}
		sendUpdateToClient();
		return false;
	}

	@Override
	public void onUpdate(){
		onEntityUpdate();
	}

	@Override
	public void onEntityUpdate(){
		if(skipStockUpdates) return;
		if(ticksExisted <= 2) return;
		world.profiler.startSection("entityBaseTick");
		//riding section in vanilla
		drawPoints = false;
		if(needsUpdate1 && ticksExisted >= 3){
			needsUpdate1 = false;
			if(world.isRemote)
				RoWStock.network.sendToServer(new PacketRequestServerNBTData(getEntityId()));
			else
				RoWStock.network.sendToAll(new PacketPosition(getEntityId(), posX, posY, posZ, motionX, motionY, motionZ, true));
		}
		if(needsUpdate2 && ticksExisted >= 20 * 10){
			needsUpdate2 = false;
			if(!world.isRemote) sendUpdateToClient();
		}
		if(couplerFindFlag){
			if(couplerFindCount < 5){
				if(couplerFindTimer == 0)
					findCoupled();
				else if(++couplerFindTimer > 40){
					couplerFindTimer = 0;
					couplerFindCount++;
				}
			}else{
				couplerFindFlag = false;
				if(frontCartUUID.equals("")) couplerCartFront = null;
				if(rearCartUUID.equals("")) couplerCartRear = null;
			}
		}
		bufferParameters(this);
		updateUnits();
		updatePlugins();
		updateFrame();
		onUpdateTraction();
		onUpdateBraking();
		onUpdateCoupling();

		if(getFrame().isOnTrack() && getFrame().isOnSlope() || !getFrame().isOnTrack()) applyGravitation(this);
		if(getFrame().isOnTrack()){
			speed = (float) Math.max(Math.min((motionX*unitX+motionY*unitY+motionZ*unitZ), speedCap), -speedCap);
			setMotionSelf(speed);
		}
		if(getFrame().isOnTrack()) decelerateSimply(this, 0.97F);
		else decelerateSimply(this, 0.75F);
		if(Math.abs(speed) < 0.01f) decelerateSimply(this, 0.85f);
		if(Math.abs(speed) < 0.005f) decelerateSimply(this, 0.50f);
		bogieRearSpeed = (float) (motionX*-Math.sin(Math.toRadians(bogieRearAngle))+motionZ*Math.cos(Math.toRadians(bogieRearAngle)));
		bogieFrontSpeed = (float) (motionX*-Math.sin(Math.toRadians(bogieFrontAngle))+motionZ*Math.cos(Math.toRadians(bogieFrontAngle)));
		//handlePortal(); TODO stockMap sync between dimensions (or use WSD?), rider teleporting
		handleWaterMovement();
		// burning section in vanilla
		if(!world.isRemote) setFlag(6, false); // is burning = false
		// lava section in vanilla
		if(posY < -64.0D) setDead();
		firstUpdate = false;
		world.profiler.endSection();
	}

	public void zeroControls(){
		if(this instanceof IReverseA) ((IReverseA)this).setIsReverseZeroed(true);
		if(this instanceof IReverseD3) ((IReverseD3)this).setReverse(IReverseD3.EnumReserveP3.NEUTRAL);
		if(this instanceof IRegulatorA) ((IRegulatorA)this).setIsRegulatorZeroed(true);
		if(this instanceof IRegulatorD2) ((IRegulatorD2)this).setRegulator(IRegulatorD2.EnumRegulatorP2.STOP);
		if(this instanceof IRegulatorD5) ((IRegulatorD5)this).setRegulator(IRegulatorD5.EnumRegulatorP5.STOP);
	}

	public void updatePlugins(){
		if(this instanceof IRegulatorA && ((IRegulatorA) this).getIsRegulatorZeroed()){
			IRegulatorA regulator = (IRegulatorA) this;
			if(regulator.getRegulator() > regulator.getRegulatorMax()/6) regulator.regulatorGoDown(regulator.getRegulatorMax()/6);
			else{
				regulator.setRegulator(0);
				regulator.setIsRegulatorZeroed(false);
			}
		}
		if(this instanceof IReverseA && ((IReverseA) this).getIsReverseZeroed()){
			IReverseA reverse = (IReverseA) this;
			if(reverse.getReverse() > reverse.getReverseMax()/10) reverse.reverseGoDown(reverse.getReverseMax()/10);
			else if(reverse.getReverse() < -reverse.getReverseMax()/10) reverse.reverseGoUp(reverse.getReverseMax()/10);
			else{
				reverse.setReverse(0);
				reverse.setIsReverseZeroed(false);
			}
		}
		if(this instanceof IWhistle)
			((IWhistle) this).onUpdateWhistle();

		if(world.isRemote && this instanceof AuxSmoker.I && Config.spawnSmoke)
			for(AuxSmoker s : ((AuxSmoker.I) this).getSmokerList())s.doSmoke();
	}

	public void onUpdateTraction(){
		if(this instanceof AuxTractor.I){
			boolean forward = ((AuxTractor.I)this).get().getTractorForward();
			float motion = ((AuxTractor.I)this).get().getEffortCombined()/getMassCompound(forward)*UtilPhysics.tick;
			applyMotionCompound(forward, motion);
		}
	}

	public void onUpdateBraking(){
		if(this instanceof IBrakeScrew){
			if(((IBrakeScrew) this).getBrakeScrewPercentile() > 0f){
				IBrakeScrew brake = (IBrakeScrew) this;
				if(Math.abs(speed) > 0.0001f){
					float K = brake.getBrakeK()*brake.getBrakeScrewPercentile();
					float Bt = 3f*0.35f*K*-UtilPhysics.g;
					float massCompound = getMassCompound(-speed > 0);
					float motion = Bt/massCompound*UtilPhysics.tick;
					motion = Math.min(motion, Math.abs(speed)-0.0001f);
					applyMotionCompound(-speed > 0, motion);
				}else{
//					decelerateSimply(this, 1f-0.7f*brake.getBrakeScrewPercentile());
				}
			}
			((IBrakeScrew) this).setBrakeScrewPercentilePrev(((IBrakeScrew) this).getBrakeScrewPercentile());
		}
	}

	public void onUpdateCoupling(){
		updateBufferCollisions();
		updateCouplings();
	}

	public void onUpdatePost(){
		if(skipStockUpdates) return;
		if(!world.isRemote && ticksExisted%20 == 0){
			RoWStock.network.sendToAll(new PacketPosition(this, false));
		}
//		if(!world.isRemote && ticksExisted%200 == 0){
//			RoWStock.network.sendToAll(new PacketPosition(this, true));
//		}
		updateWheels();
		move(MoverType.SELF, motionX, motionY, motionZ);
		updateFrame();
		for(Entity passenger : getPassengers()){
			if(passenger.getRidingEntity() == this && this.isPassenger(passenger)){
//				passenger.setPosition(this.posX, this.posY + this.getMountedYOffset() + passenger.getYOffset(), this.posZ);
				applyPositionToPassenger(passenger, getPositionForPassenger(passenger));
			}
		}
	}

	public void handlePortal(){
		if(!world.isRemote && world instanceof WorldServer){
			world.profiler.startSection("portal");
			if(inPortal){
				MinecraftServer minecraftserver = world.getMinecraftServer();
				if(minecraftserver.getAllowNether()){
					if(!isRiding()){
						if(portalCounter++ >= getMaxInPortalTime()){
							portalCounter = getMaxInPortalTime();
							timeUntilPortal = getPortalCooldown();
							changeDimension(world.provider.getDimensionType().getId()*-1-1);
						}
					}
					inPortal = false;
				}
			}else{
				if(portalCounter > 0)
					portalCounter -= 4;
				if(portalCounter < 0)
					portalCounter = 0;
			}
			decrementTimeUntilPortal();
			world.profiler.endSection();
		}
	}

	@Override
	public int getMaxInPortalTime(){
		return 1;
	}

	public void updateWheels(){
		for(int i = 0; i < wheelAngle.length; i++){
			wheelAngle[i] += (float) Math.toDegrees(speed/wheelRadii[i]);
		}
		crankRPM = toRevolutions(speed/wheelRadii[0])*minute/tick;
	}

	public void updateFrame(){
		if(ticksExisted <= 5){
			if(!world.isRemote)
				RoWStock.network.sendToAll(new PacketPosition(getEntityId(), posX, posY, posZ, motionX, motionY, motionZ, true));
			updateUnits();
			getFrame().setExternally(this);
			getFrame().forceRotations(this);
			getFrame().onUpdate();
		}
		updateUnits();
		getFrame().setExternally(this);
		getFrame().setRotations(this);
		getFrame().onUpdate();

		setPosition(getFrame().jointPos.getX(), getFrame().jointPos.getY(), getFrame().jointPos.getZ());
		rotationYaw = getFrame().azimuth;
		rotationPitch = getFrame().zenith;
		bogieFrontAnglePrev = bogieFrontAngle;
		bogieRearAnglePrev = bogieRearAngle;
		bogieFrontAngle = getFrame().getFrontAzimuth();
		bogieRearAngle = getFrame().getRearAzimuth();
	}

	public void updateCouplings(){
		if(isCoupledFront() && couplerPosFront != null){
			float drawLimit = 3f * getCouplerFront().getDrawFree();
			float stretch = 0f;
			if(couplerCartFront.isCoupledToRear(this) && couplerCartFront.couplerPosRear != null){
				stretch = resolveCoupling(couplerPosFront, couplerCartFront, couplerCartFront.couplerPosRear, getCouplerFront(), true);
				couplerCartFront.couplerStretchRear = couplerStretchFront = stretch;
			}else if(couplerCartFront.isCoupledToFront(this) && couplerCartFront.couplerPosFront != null){
				stretch = resolveCoupling(couplerPosFront, couplerCartFront, couplerCartFront.couplerPosFront, getCouplerFront(), true);
				couplerCartFront.couplerStretchFront = couplerStretchFront = stretch;
			}
			if(!world.isRemote && ticksExisted > 20 && stretch > drawLimit && !allowCouplerOverstretch) {
				releaseFront();
				world.playSound(null, posX, posY, posZ, coupler_break, SoundCategory.MASTER, 0.5F, 1.0F);
			}
		}
		if(isCoupledRear() && couplerPosRear != null){
			float drawLimit = 3f * getCouplerRear().getDrawFree();
			float stretch = 0f;
			if(couplerCartRear.isCoupledToRear(this) && couplerCartRear.couplerPosRear != null){
				stretch = resolveCoupling(couplerPosRear, couplerCartRear, couplerCartRear.couplerPosRear, getCouplerRear(), true);
				couplerCartRear.couplerStretchRear = couplerStretchRear = stretch;
			}else if(couplerCartRear.isCoupledToFront(this) && couplerCartRear.couplerPosFront != null){
				stretch = resolveCoupling(couplerPosRear, couplerCartRear, couplerCartRear.couplerPosFront, getCouplerRear(), true);
				couplerCartRear.couplerStretchFront = couplerStretchRear = stretch;
			}
			if(!world.isRemote && ticksExisted > 20 && stretch > drawLimit && !allowCouplerOverstretch) {
				releaseRear();
				world.playSound(null, posX, posY, posZ, coupler_break, SoundCategory.MASTER, 0.5F, 1.0F);
			}
		}
	}

	private float resolveCoupling(RotaVec posA, RollingStock stock, RotaVec posB, EnumCoupler coupler, boolean doDraw){
		float dYaw = Math.abs(MathHelper.wrapDegrees(this.rotationYaw-stock.rotationYaw));
		float alpha = dYaw < 90f ? 180f-dYaw : dYaw;
		float current = (float) Math.hypot(this.posX-stock.posX, this.posZ-stock.posZ);
		float l1 = Math.abs(posA.getRelZIn());
		float l2 = Math.abs(posB.getRelZIn());
		float ideal = (float) Math.sqrt(l1*l1+l2*l2-2*l1*l2*Math.cos(Math.toRadians(alpha)));

		float stretch = current-ideal;
		float d = dist(posA, posB);
		stretch = Math.signum(stretch) * d;



		float damper = Math.signum(posA.getRelZIn())*speed+Math.signum(posB.getRelZIn())*stock.speed;

		float drawFree = coupler.getDrawFree();
		float bufferFree = coupler.getBufferFree();

		if(doDraw && stretch > drawFree){
			float drawBase = coupler.getDrawRigidity()*(stretch-drawFree);
			float drawDamp = coupler.getDrawDamping()*damper;
			applyMotionSelfForward(Math.signum(posA.getRelZIn())*drawBase-Math.signum(posA.getRelZIn())*drawDamp);
			stock.applyMotionSelfForward(Math.signum(posB.getRelZIn())*drawBase-Math.signum(posB.getRelZIn())*drawDamp);
		}else if(stretch < 0f){
			float bufferBase = stretch*(stretch < -bufferFree ? coupler.getBufferFrameRigidity() : coupler.getBufferRigidity());
			float bufferDamp = damper*(stretch < -bufferFree ? coupler.getBufferFrameDamping() : coupler.getBufferDamping());
			applyMotionSelfForward(Math.signum(posA.getRelZIn())*bufferBase-Math.signum(posA.getRelZIn())*bufferDamp);
			stock.applyMotionSelfForward(Math.signum(posB.getRelZIn())*bufferBase-Math.signum(posB.getRelZIn())*bufferDamp);
		}
		return stretch;
	}

	public void initiateCouplerFind(){
		couplerFindFlag = true;
	}

	public void findCoupled(){
		if(!frontCartUUID.equals("")){
			for(RollingStock stock : RoW.getRespectiveStockMap(world).values())
				if(stock instanceof RollingStock && stock.UUID.equals(frontCartUUID)){
					couplerCartFront = stock;
					if(stock.frontCartUUID.equals(UUID)) stock.couplerCartFront = this;
					else if(stock.rearCartUUID.equals(UUID)) stock.couplerCartRear = this;
					break;
				}
		}else couplerCartFront = null;
		if(!rearCartUUID.equals("")){
			for(RollingStock stock : RoW.getRespectiveStockMap(world).values())
				if(stock instanceof RollingStock && stock.UUID.equals(rearCartUUID)){
					couplerCartRear = stock;
					if(stock.frontCartUUID.equals(UUID)) stock.couplerCartFront = this;
					else if(stock.rearCartUUID.equals(UUID)) stock.couplerCartRear = this;
					break;
				}
		}else couplerCartRear = null;
	}

	public void updateBufferCollisions(){
		if(isCoupledRear() && isCoupledFront()) return;
		for(Map.Entry<Integer, RollingStock> entry : RoW.getRespectiveStockMap(world).entrySet()){
			RollingStock stock = entry.getValue();
			if(stock != null && stock != this && !isCoupledToFront(stock) && !isCoupledToRear(stock)){
				updateUnits();
				stock.updateUnits();
				float dx = 0;
				float dz = 0;
				float df1 = (float) Math.hypot(stock.couplerPosFront.getX()-posX, stock.couplerPosFront.getZ()-posZ);
				float dr1 = (float) Math.hypot(stock.couplerPosRear.getX()-posX, stock.couplerPosRear.getZ()-posZ);
				float df2 = (float) Math.hypot(couplerPosFront.getX()-stock.posX, couplerPosFront.getZ()-stock.posZ);
				float dr2 = (float) Math.hypot(couplerPosRear.getX()-stock.posX, couplerPosRear.getZ()-stock.posZ);
				if(df2 < dr2){ // if this cart front couplerBuffer
					if(df1 < frontCouplerShift){
						dx = -couplerPosFront.getX()+stock.couplerPosFront.getX();
						dz = -couplerPosFront.getZ()+stock.couplerPosFront.getZ();
					}else if(dr1 < frontCouplerShift){
						dx = -couplerPosFront.getX()+stock.couplerPosRear.getX();
						dz = -couplerPosFront.getZ()+stock.couplerPosRear.getZ();
					}
				}else{
					if(df1 < rearCouplerShift){
						dx = -couplerPosRear.getX()+stock.couplerPosFront.getX();
						dz = -couplerPosRear.getZ()+stock.couplerPosFront.getZ();
					}else if(dr1 < rearCouplerShift){
						dx = -couplerPosRear.getX()+stock.couplerPosRear.getX();
						dz = -couplerPosRear.getZ()+stock.couplerPosRear.getZ();
					}
				}
				if(!(dx == 0 && dz == 0)){
					if(Math.hypot(dx, dz) < 2.75F)
						if(couplingModeOn && stock.couplingModeOn)
							applyEntityCollision(stock);
						else if(df2 < dr2)
							couplerStretchFront = resolveCoupling(couplerPosFront, stock,
									df1 < dr1 ? stock.couplerPosFront : stock.couplerPosRear,
									getCouplerFront(), false);
						else
							couplerStretchRear = resolveCoupling(couplerPosRear, stock,
									df1 < dr1 ? stock.couplerPosFront : stock.couplerPosRear,
									getCouplerRear(), false);
					//addVelocity(bufferConst*dx, 0, bufferConst*dz);
				}
			}
		}
	}

	@Override
	public void applyEntityCollision(Entity entity){
		if(entity instanceof RollingStock){
			RollingStock stock = (RollingStock) entity;
			this.entityCollisionReduction = 0;
			if(couplingModeOn){
				if(stock.couplingModeOn){
					if(world.isRemote) return;
					float df = (float) Math.hypot(couplerPosFront.getX()-stock.posX, couplerPosFront.getZ()-stock.posZ);
					float dr = (float) Math.hypot(couplerPosRear.getX()-stock.posX, couplerPosRear.getZ()-stock.posZ);
                    boolean front1 = df < dr; // self
					df = (float) Math.hypot(posX-stock.couplerPosFront.getX(), posZ-stock.couplerPosFront.getZ());
					dr = (float) Math.hypot(posX-stock.couplerPosRear.getX(), posZ-stock.couplerPosRear.getZ());
                    boolean front2 = df < dr; // another
					boolean canCouple = (front1 ? getCouplerFront() : getCouplerRear()) == (front2 ? stock.getCouplerFront() : stock.getCouplerRear());
					if(canCouple){
						if(front1){
							couplerCartFront = stock;
							frontCartUUID = stock.UUID;
                            renderCouplerFront = true;
						}else{
							couplerCartRear = stock;
							rearCartUUID = stock.UUID;
                            renderCouplerRear = true;
						}
						if(front2){
							stock.couplerCartFront = this;
							stock.frontCartUUID = this.UUID;
//							stock.renderCouplerFront = true;
						}else{
							stock.couplerCartRear = this;
							stock.rearCartUUID = this.UUID;
//							stock.renderCouplerRear = true;
						}
						if(!world.isRemote)
							FMLCommonHandler.instance().getMinecraftServerInstance().getServer().getPlayerList().sendMessage(new TextComponentTranslation("Coupled!"));
					}else{
						if(!world.isRemote)
							FMLCommonHandler.instance().getMinecraftServerInstance().getServer().getPlayerList().sendMessage(new TextComponentTranslation("Coupler mismatch!"));
					}
					couplingModeOn = false;
					stock.couplingModeOn = false;
					sendUpdateToClient();
					stock.sendUpdateToClient();
				}
			}else{
				super.applyEntityCollision(entity);
			}
			this.entityCollisionReduction = 1.0f;
		}else if(entity instanceof EntityPlayer && Config.canPushStock){
			this.entityCollisionReduction = 0.95F;
			super.applyEntityCollision(entity);
			this.entityCollisionReduction = 1.0F;
		}
	}

	@Override
	public void onCollideWithPlayer(EntityPlayer player){
		applyEntityCollision(player);
	}

	/* ----------  ---------- */

	public void setMotionSelf(float v){
		motionX = unitX*v;
		motionY = unitY*v;
		motionZ = unitZ*v;
	}

	public void applyMotionCompound(boolean forward, float motion){
		if(forward){
			applyMotionDrawnForward(motion);
			applyMotionBufferedForward(motion);
			applyMotionSelfReverse(motion);
		}else{
			applyMotionDrawnReverse(motion);
			applyMotionBufferedReverse(motion);
			applyMotionSelfForward(motion);
		}
	}

	private void applyMotionSelfForward(float v){
		this.addVelocity(unitX*v, unitY*v, unitZ*v);
	}

	private void applyMotionSelfReverse(float v){
		this.addVelocity(-unitX*v, -unitY*v, -unitZ*v);
	}

	private void applyMotionBufferedForward(float motion){
		applyMotionSelfForward(motion);
		if(isCoupledFront() && isBufferedFront()){
			if(couplerCartFront.isCoupledToFront(this)){
				couplerCartFront.applyMotionBufferedReverse(motion);
			}else if(couplerCartFront.isCoupledToRear(this)){
				couplerCartFront.applyMotionBufferedForward(motion);
			}
		}
	}

	private void applyMotionBufferedReverse(float motion){
		applyMotionSelfReverse(motion);
		if(isCoupledRear() && isBufferedRear()){
			if(couplerCartRear.isCoupledToFront(this)){
				couplerCartRear.applyMotionBufferedReverse(motion);
			}else if(couplerCartRear.isCoupledToRear(this)){
				couplerCartRear.applyMotionBufferedForward(motion);
			}
		}
	}

	private void applyMotionDrawnForward(float motion){
		applyMotionSelfForward(motion);
		if(isCoupledRear() && isDrawnRear()){
			if(couplerCartRear.isCoupledToFront(this)){
				couplerCartRear.applyMotionDrawnForward(motion);
			}else if(couplerCartRear.isCoupledToRear(this)){
				couplerCartRear.applyMotionDrawnReverse(motion);
			}
		}
	}

	private void applyMotionDrawnReverse(float motion){
		applyMotionSelfReverse(motion);
		if(isCoupledFront() && isDrawnFront()){
			if(couplerCartFront.isCoupledToFront(this)){
				couplerCartFront.applyMotionDrawnForward(motion);
			}else if(couplerCartFront.isCoupledToRear(this)){
				couplerCartFront.applyMotionDrawnReverse(motion);
			}
		}
	}

	public float getMassSelf(){
		return massBare;
	}

	public float getMassCompound(boolean forward){
		return (forward ? getMassDrawnRear()+getMassBufferedFront() : getMassDrawnFront()+getMassBufferedRear())-getMassSelf();
	}

	public float getMassDrawnRear(){
		if(isCoupledRear() && isDrawnRear())
			if(couplerCartRear.isCoupledToFront(this)) return getMassSelf()+couplerCartRear.getMassDrawnRear();
			else if(couplerCartRear.isCoupledToRear(this)) return getMassSelf()+couplerCartRear.getMassDrawnFront();
		return getMassSelf();
	}

	public float getMassDrawnFront(){
		if(isCoupledFront() && isDrawnFront())
			if(couplerCartFront.isCoupledToFront(this)) return getMassSelf()+couplerCartFront.getMassDrawnRear();
			else if(couplerCartFront.isCoupledToRear(this)) return getMassSelf()+couplerCartFront.getMassDrawnFront();
		return getMassSelf();
	}

	public float getMassBufferedRear(){
		if(isBufferedRear())
			if(couplerCartRear.isCoupledToFront(this)) return getMassSelf()+couplerCartRear.getMassBufferedRear();
			else if(couplerCartRear.isCoupledToRear(this)) return getMassSelf()+couplerCartRear.getMassBufferedFront();
		return getMassSelf();
	}

	public float getMassBufferedFront(){
		if(isBufferedFront())
			if(couplerCartFront.isCoupledToFront(this)) return getMassSelf()+couplerCartFront.getMassBufferedRear();
			else if(couplerCartFront.isCoupledToRear(this)) return getMassSelf()+couplerCartFront.getMassBufferedFront();
		return getMassSelf();
	}

	private boolean isBufferedRear(){
		return isCoupledRear() && couplerStretchRear <= 0f;
	}

	private boolean isBufferedFront(){
		return isCoupledFront() && couplerStretchFront <= 0f;
	}

	private boolean isDrawnRear(){
		return isCoupledRear() && couplerStretchRear >= getCouplerRear().getDrawFree()*0.89f;
	}

	private boolean isDrawnFront(){
		return isCoupledFront() && couplerStretchFront >= getCouplerFront().getDrawFree()*0.89f;
	}

	private boolean isCoupledToRear(RollingStock stock){
		return stock == couplerCartRear;
	}

	private boolean isCoupledToFront(RollingStock stock){
		return stock == couplerCartFront;
	}

	public boolean isCoupledRear(){
		return couplerCartRear != null;
	}

	public boolean isCoupledFront(){
		return couplerCartFront != null;
	}

	/* ----------  ---------- */

	public void updateUnits(){
		unitX = (float) (-Math.sin(Math.toRadians(rotationYaw)));
		unitY = 0;
		unitZ = (float) (Math.cos(Math.toRadians(rotationYaw)));
		if(getFrame() != null && getFrame().isOnSlope()){
			unitX *= Math.cos(Math.toRadians(rotationPitch));
			unitY = (float) -Math.sin(Math.toRadians(rotationPitch));
			unitZ *= Math.cos(Math.toRadians(rotationPitch));
		}
		if(couplerPosRear != null) couplerPosRear.onUpdate();
		if(couplerPosFront != null) couplerPosFront.onUpdate();
		if(couplerAxisPosRear != null) couplerAxisPosRear.onUpdate();
		if(couplerAxisPosFront != null) couplerAxisPosFront.onUpdate();
		if(this instanceof IDriveableTruck){
			((IDriveableTruck) this).getDriverPos().onUpdate();
			((IDriveableTruck) this).getDriverPosRear().onUpdate();
			((IDriveableTruck) this).getDriverPosFront().onUpdate();
		}
	}

	@Override
	public abstract RollerFrame getFrame();

	@Override
	@SideOnly(Side.CLIENT)
	public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch, int posRotationIncrements, boolean teleport){
	}

	public void setPositionAndPrev(double x, double y, double z){
		setPosition(x, y, z);
		prevPosX = x;
		prevPosY = y;
		prevPosZ = z;
	}

	public float getYawOffset(){
		return 0f;
	}

	protected void applyYawToEntity(Entity entity){
		// todo BLAAAAAAAARGH!!!
		entity.setRenderYawOffset(this.rotationYaw);
		float yawMin = getYawOffset()-105f;
		float yawMax = getYawOffset()+105f;
//		float deltaYawPrev = MathHelper.wrapDegrees(entity.prevRotationYaw - this.prevRotationYaw);
//		float clampedYawPrev = MathHelper.clamp(deltaYawPrev, yawMin, yawMax);
		float deltaYaw = MathHelper.wrapDegrees(entity.rotationYaw - this.rotationYaw);
		float clampedYaw = MathHelper.clamp(deltaYaw, yawMin, yawMax);
		entity.prevRotationYaw += clampedYaw - deltaYaw;
		entity.rotationYaw += clampedYaw - deltaYaw;
		entity.setRotationYawHead(entity.getRotationYawHead()+getYawOffset());

		entity.setRenderYawOffset(this.rotationYaw + getYawOffset());
		entity.setRotationYawHead(entity.getRotationYawHead() + getYawOffset());
	}

	@SideOnly(Side.CLIENT)
	public void applyOrientationToEntity(Entity e)
	{
//		this.applyYawToEntity(e);
	}

	public void applyPositionToPassenger(Entity passenger, RotaVec point){
		if(point != null && passenger.getRidingEntity() == this && this.isPassenger(passenger)){
			point.onUpdate();
//			passenger.setPosition(point.getX(), point.getY(), point.getZ());
			passenger.setPositionAndRotation(point.getX(), point.getY(), point.getZ(), passenger.rotationYaw, passenger.rotationPitch);
//			passenger.setPositionAndRotation(passenger.posX, passenger.posY, passenger.posZ, passenger.rotationYaw, passenger.rotationPitch);
//			passenger.setPosition(point.getX(), point.getY(), point.getZ());
			float deltaRotation = MathHelper.wrapDegrees(rotationYaw - prevRotationYaw);
			passenger.rotationYaw += deltaRotation;
			passenger.setRotationYawHead(passenger.getRotationYawHead() + deltaRotation);
//			this.applyYawToEntity(passenger);
			passenger.motionX = this.motionX;
			passenger.motionY = this.motionY;
			passenger.motionZ = this.motionZ;
		}
	}

	public RotaVec getPositionForPassenger(Entity passenger){
		if(this instanceof IDriveableTruck){
			if(passenger.getRidingEntity() == this && this.isPassenger(passenger)){
				if(passengers.get(0) == passenger)
					return ((IDriveableTruck) this).getDriverPos();
				else if(passengers.get(1) == passenger)
					return ((IDriveableTruck) this).getDriverPosRear();
				else if(passengers.get(2) == passenger)
					return ((IDriveableTruck) this).getDriverPosFront();
			}
		}
		return null;
	}

	public abstract RotaVec getDismountPosition(Entity passenger);

	@Override
	public void updatePassenger(Entity passenger){
		if(passenger.getRidingEntity() == this && this.isPassenger(passenger)){
//			passenger.setPosition(this.posX, this.posY + this.getMountedYOffset() + passenger.getYOffset(), this.posZ);
			applyPositionToPassenger(passenger, getPositionForPassenger(passenger));
		}
	}

	@Override
	public void removePassenger(Entity passenger){
		if(passenger.getRidingEntity() == this){
			throw new IllegalStateException("Use x.stopRiding(y), not y.removePassenger(x)");
		}else{
			for(Map.Entry<Integer, Entity> entry : passengers.entrySet())
				if(entry.getValue() == passenger) passengers.remove(entry.getKey());
			//sendUpdateToClient();
		}
	}

	@Override
	public void removePassengers(){
		for(Map.Entry<Integer, Entity> entry : passengers.entrySet()) entry.getValue().dismountRidingEntity();
	}

	public void addPassenger(int index, Entity passenger){
		if(passenger.getRidingEntity() != this){
			throw new IllegalStateException("Use x.startRiding(y), not y.addPassenger(x)");
		}else{
			passengers.put(index, passenger);
		}
	}

	@Override
	protected void addPassenger(Entity passenger){
		if(passenger.getRidingEntity() != this){
			throw new IllegalStateException("Use x.startRiding(y), not y.addPassenger(x)");
		}else{
			if(this instanceof IDriveableTruck){
				addPassenger(((IDriveableTruck) this).getNextPass(), passenger);
			}else
				passengers.put(0, passenger);
		}
	}

	@Override
	public List<Entity> getPassengers(){
		return (List<Entity>) (this.passengers.isEmpty() ? Collections.emptyList() : Lists.newArrayList(this.passengers.values()));
	}

	public int getMaxPassengerIndex(){
		return 0;
	}

	public boolean canControl(Entity entity){
		return passengers.get(0) == entity;
	}

	@Override
	public boolean shouldRiderSit(){
		return false;
	}

	@Override
	public boolean canBeAttackedWithItem(){
		return true;
	}

	@Override
	public boolean canBeCollidedWith(){
		return true;
	}

	@Override
	public boolean canBePushed(){
		return true;
	}

	@Override
	@Nullable
	public AxisAlignedBB getCollisionBoundingBox(){
		return getEntityBoundingBox();
	}

	public void sendUpdateToClient(){
		if(world.isRemote) return;
		NBTTagCompound nbttagcompound = new NBTTagCompound();
		writeToNBT(nbttagcompound);
		RoWStock.network.sendToAll(new PacketNBT(this.getEntityId(), nbttagcompound));
	}

	@Override
	protected void playStepSound(BlockPos pos, Block block){
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound tag){
		UUID = tag.getString("UUID");
		rearCartUUID = tag.getString("rearCartUUID");
		frontCartUUID = tag.getString("frontCartUUID");
		couplingModeOn = tag.getBoolean("couplingModeOn");
        renderCouplerRear = tag.getBoolean("renderCouplerRear");
        renderCouplerFront = tag.getBoolean("renderCouplerFront");
		initiateCouplerFind();
		if(this instanceof IReverseD3)
			((IReverseD3) this).setReverse(IReverseD3.EnumReserveP3.values()[tag.getByte("reverse")]);
		if(this instanceof IRegulatorD5)
			((IRegulatorD5) this).setRegulator(IRegulatorD5.EnumRegulatorP5.values()[tag.getByte("regulator5")]);
		if(this instanceof IRegulatorD2)
			((IRegulatorD2) this).setRegulator(IRegulatorD2.EnumRegulatorP2.values()[tag.getByte("regulator2")]);
		if(this instanceof IRegulatorA){
			((IRegulatorA) this).setRegulator(tag.getInteger("regulatorA"));
			((IRegulatorA) this).setIsRegulatorZeroed(tag.getBoolean("regulatorA_isZeroed"));
		}
		if(this instanceof IReverseA){
			((IReverseA) this).setReverse(tag.getInteger("reverseA"));
			((IReverseA) this).setIsReverseZeroed(tag.getBoolean("reverseA_isZeroed"));
		}
		if(this instanceof IBrakeScrew){
			((IBrakeScrew) this).setBrakeScrewPercentile(tag.getFloat("brakeScrew"));
			((IBrakeScrew) this).setBrakeScrewPercentilePrev(tag.getFloat("brakeScrew"));
		}
		if(!world.isRemote){
			NBTTagCompound pass = tag.getCompoundTag("passengers");
			int passCount = tag.getInteger("passCount");
			passengers = new HashMap<>();
			if(passCount > 0){
				for(int i = 0; i < world.loadedEntityList.size(); i++){
					Entity entity = world.loadedEntityList.get(i);
					for(int j = 0; j <= getMaxPassengerIndex(); j++)
						if(String.valueOf(entity.getUniqueID()).equals(pass.getString("_"+j))){
							entity.dismountRidingEntity();
							passengers.put(j, entity);
						}
				}
			}
		}
		getFrame().forceRotations(this);
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound tag){
		tag.setString("UUID", UUID);
		tag.setString("rearCartUUID", rearCartUUID);
		tag.setString("frontCartUUID", frontCartUUID);
		tag.setBoolean("couplingModeOn", couplingModeOn);
        tag.setBoolean("renderCouplerRear", renderCouplerRear);
        tag.setBoolean("renderCouplerFront", renderCouplerFront);
		if(this instanceof IReverseD3)
			tag.setByte("reverse", (byte) ((IReverseD3) this).getReverse().ordinal());
		if(this instanceof IRegulatorD5)
			tag.setByte("regulator5", (byte) ((IRegulatorD5) this).getRegulator().ordinal());
		if(this instanceof IRegulatorD2)
			tag.setByte("regulator2", (byte) ((IRegulatorD2) this).getRegulator().ordinal());
		if(this instanceof IRegulatorA){
			tag.setInteger("regulatorA", ((IRegulatorA) this).getRegulator());
			tag.setBoolean("regulatorA_isZeroed", ((IRegulatorA) this).getIsRegulatorZeroed());
		}
		if(this instanceof IReverseA){
			tag.setInteger("reverseA", ((IReverseA) this).getReverse());
			tag.setBoolean("reverseA_isZeroed", ((IReverseA) this).getIsReverseZeroed());
		}
		if(this instanceof IBrakeScrew)
			tag.setFloat("brakeScrew", ((IBrakeScrew) this).getBrakeScrewPercentile());
		NBTTagCompound pass = new NBTTagCompound();
		for(Map.Entry<Integer, Entity> entry : passengers.entrySet()){
			pass.setString("_"+entry.getKey(), String.valueOf(entry.getValue().getUniqueID()));
		}
		tag.setTag("passengers", pass);
		tag.setInteger("passCount", pass.getSize());
	}

	public void release(){
		releaseFront();
		releaseRear();
	}

	public void releaseFront(){
		if(isCoupledFront()){
			if(couplerCartFront.isCoupledToFront(this)){
				couplerCartFront.frontCartUUID = "";
				couplerCartFront.couplerCartFront = null;
			}else if(couplerCartFront.isCoupledToRear(this)){
				couplerCartFront.rearCartUUID = "";
				couplerCartFront.couplerCartRear = null;
			}
			couplerCartFront.sendUpdateToClient();
		}
		frontCartUUID = "";
		couplerCartFront = null;
		sendUpdateToClient();
	}

	public void releaseRear(){
		if(isCoupledRear()){
			if(couplerCartRear.couplerCartFront == this){
				couplerCartRear.frontCartUUID = "";
				couplerCartRear.couplerCartFront = null;
			}else if(couplerCartRear.couplerCartRear == this){
				couplerCartRear.rearCartUUID = "";
				couplerCartRear.couplerCartRear = null;
			}
			couplerCartRear.sendUpdateToClient();
		}
		rearCartUUID = "";
		couplerCartRear = null;
		sendUpdateToClient();
	}


	@Override
	public void setDead(){
		release();
		isDead = true;
		RoW.getRespectiveStockMap(world).put(mapId, null);
	}

	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox(){
		return getEntityBoundingBox().grow(Math.max(frontCouplerShift, rearCouplerShift));
	}

	@SideOnly(Side.CLIENT)
	public boolean isInRangeToRenderDist(double distance){
		double d0 = this.getEntityBoundingBox().getAverageEdgeLength();

		if(Double.isNaN(d0)){
			d0 = 1.0D;
		}

		d0 = d0*64.0D*getRenderDistanceWeight()*5f;
		return distance < d0*d0;
	}

	public void spawnParticle(EnumParticleTypes type, RotaVec point){
		world.spawnParticle(type, point.getX(), point.getY(), point.getZ(), motionX, motionY, motionZ);
	}

	public void spawnParticle(EnumParticleTypes type, Vec3d point){
		world.spawnParticle(type, point.x, point.y, point.z, motionX, motionY, motionZ);
	}

	public void spawnParticle(EnumParticleTypes type, double x, double y, double z){
		world.spawnParticle(type, x, y, z, motionX, motionY, motionZ);
	}


}
