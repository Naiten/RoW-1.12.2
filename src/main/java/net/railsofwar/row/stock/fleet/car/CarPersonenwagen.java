package net.railsofwar.row.stock.fleet.car;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.enumeration.EnumCoupler;
import net.railsofwar.row.stock.core.plugin.IDriveableTruck;
import net.railsofwar.row.stock.core.roller.RollerFrame;
import net.railsofwar.row.stock.core.roller.RollerFrame2A;
import net.railsofwar.row.stock.core.roller.RollerFrame2T2A;

public class CarPersonenwagen extends RollingStock implements IDriveableTruck {
	public RollerFrame2T2A frame;
	public RotaVec driverPos;
	public RotaVec driverPosRear;
	public RotaVec driverPosFront;
	public RotaVec dismountPos;
	public int nextPass;

	public CarPersonenwagen(World world){
		super(world);
		this.rearCouplerShift = 80f/16;
		this.frontCouplerShift = 80f/16;
		this.wheelRadii = new float[]{5f/16, 5f/16};
		this.init();
	}

	@Override
	public void init(){
		super.init();
		this.frame = new RollerFrame2T2A(world, (float) posX, (float) posY, (float) posZ, rotationYaw, rotationPitch,
				4.5f/16, 56f/16, -56f/16, 16f/16, 18f/16, -4f/16);
		this.driverPos = new RotaVec(this, 0f/16, 0f/16, 12f/16);
		this.driverPosRear = new RotaVec(frame.truckRear, 0f/16, 7.5f/16, -11.5f/16);
		this.driverPosFront = new RotaVec(frame.truckFront, 0f/16, 7.5f/16, 11.5f/16);
		this.dismountPos = new RotaVec(this, -40f/16, 2f/16, 0f/16);
	}


	@Override
	public RotaVec getDriverPos() {
		return driverPos;
	}

	@Override
	public RotaVec getDriverPosRear() {
		return driverPosRear;
	}

	@Override
	public RotaVec getDriverPosFront() {
		return driverPosFront;
	}

	@Override
	public int getNextPass() {
		return nextPass;
	}

	@Override
	public void setNextPass(int p) {
		this.nextPass = p;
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

}
