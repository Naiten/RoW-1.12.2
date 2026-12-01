package net.railsofwar.row.stock.fleet.car;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.enumeration.EnumCoupler;
import net.railsofwar.row.stock.core.plugin.IDriveableTruck;
import net.railsofwar.row.stock.core.roller.RollerFrame;
import net.railsofwar.row.stock.core.roller.RollerFrame2T2A;

import static net.railsofwar.row.common.math.UtilMath.getAABB;

public class CarBrigadetender extends RollingStock{
	public RollerFrame2T2A frame;
	public RotaVec driverPos;
	public RotaVec dismountPos;
	public RotaVec driverPosRear;
	public RotaVec driverPosFront;
    public RotaVec couplerLinkRear;
    public RotaVec couplerLinkFront;
	public AxisAlignedBB seatBoxRear;
	public AxisAlignedBB seatBoxFront;
	public AxisAlignedBB couplerBoxRear;
	public AxisAlignedBB couplerBoxFront;
    public float seatBoxRadius;
    public float couplerBoxRadius;
	public int nextPass;
	public float stockRadius;

	public CarBrigadetender(World world){
		super(world);
        this.rearCouplerShift = 55f / 16;
        this.frontCouplerShift = 55f / 16;
		this.wheelRadii = new float[]{4.5f/16, 4.5f/16};
		this.seatBoxRadius = 6f/16;
		this.stockRadius = 60f/16;
		this.couplerBoxRadius = 3f/16;
		this.driverPos = new RotaVec(this, 3f/16, 4f/16, 0f/16);
		this.driverPosRear = new RotaVec(this, 3f/16, 18f/16, 48f/16);
		this.driverPosFront = new RotaVec(this, -3f/16, 18f/16, -48f/16);
		this.dismountPos = new RotaVec(this, -40f/16, 2f/16, 0f/16);
		this.init();
		this.updateBB();
	}

	@Override
	public void init(){
		super.init();
		this.frame = new RollerFrame2T2A(world, (float) posX, (float) posY, (float) posZ, rotationYaw, rotationPitch,
				4.5f/16, 29.5f/16, -29.5f/16, 9.5f/16, 15f/16, 0f/16);
        float dyr = -(frame.truckRear.axleRear.radius + frame.truckRear.jointPos.getRelYIn()
                + frame.jointPos.getRelYIn()) + getCouplerRear().getHeight();
        float dyf = -(frame.truckFront.axleFront.radius + frame.truckFront.jointPos.getRelYIn()
                + frame.jointPos.getRelYIn()) + getCouplerFront().getHeight();
        this.couplerPosRear = new RotaVec(this, 0F, dyr, -rearCouplerShift);
        this.couplerPosFront = new RotaVec(this, 0F, dyf, frontCouplerShift);
        this.couplerLinkRear = new RotaVec(couplerPosRear, 0F, 2.5f / 16, 2f / 16);
        this.couplerLinkFront = new RotaVec(couplerPosFront, 0F, 2.5f / 16, -2f / 16);
	}


	@Override
	public void onEntityUpdate() {
		super.onEntityUpdate();
		this.updateBB();
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
	}

	@Override
	public void updateUnits() {
		super.updateUnits();
        if (driverPosRear != null) driverPosRear.onUpdate();
        if (driverPosFront != null) driverPosFront.onUpdate();
        if (couplerLinkRear != null) couplerLinkRear.onUpdate();
        if (couplerLinkFront != null) couplerLinkFront.onUpdate();
		updateBB();
	}

	public void updateBB(){
		this.seatBoxFront = getAABB(driverPosFront, seatBoxRadius);
		this.seatBoxRear = getAABB(driverPosRear, seatBoxRadius);
        this.couplerBoxFront = getAABB(couplerPosFront, couplerBoxRadius);
        this.couplerBoxRear = getAABB(couplerPosRear, couplerBoxRadius);
	}


	@Override
	public RotaVec getPositionForPassenger(Entity passenger){
		if(this instanceof IDriveableTruck){
			if(passenger.getRidingEntity() == this && this.isPassenger(passenger)){
				if(passengers.get(0) == passenger)
					return this.driverPos;
				else if(passengers.get(1) == passenger)
					return this.driverPosFront;
				else if(passengers.get(2) == passenger)
					return this.driverPosRear;
			}
		}
		return driverPos;
	}

	@Override
	protected void addPassenger(Entity passenger) {
		addPassenger(this.nextPass, passenger);
	}

	@Override
	protected boolean canBeRidden(Entity entityIn) {
		return false;
	}

	@Override
	public boolean shouldRiderSit() {
		return true;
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

}
