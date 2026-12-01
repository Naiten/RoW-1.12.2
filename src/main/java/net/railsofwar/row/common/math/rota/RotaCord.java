package net.railsofwar.row.common.math.rota;

import net.minecraft.entity.Entity;

public class RotaCord extends RotaBase{
	public RotaVec left;
	public RotaVec up;
	public RotaVec forward;

	public RotaCord(){
		this.left 		= new RotaVec(1, 0, 0);
		this.up 		= new RotaVec(0, 1, 0);
		this.forward 	= new RotaVec(0, 0, 1);
	}

	public <T extends IRotaOrigin & IRotaAngles> RotaCord(T org){
		this.left 		= new RotaVec(org, 1, 0, 0);
		this.up 		= new RotaVec(org, 0, 1, 0);
		this.forward 	= new RotaVec(org, 0, 0, 1);
	}

	public RotaCord(Entity org){
		this.left 		= new RotaVec(org, 1, 0, 0);
		this.up 		= new RotaVec(org, 0, 1, 0);
		this.forward 	= new RotaVec(org, 0, 0, 1);
	}

	public RotaCord disableOrigin(){
		ignoreOrigin = true;
		left.disableOrigin();
		up.disableOrigin();
		forward.disableOrigin();
		return this;
	}

	@Override
	public void onUpdate(){
		left.onUpdate();
		up.onUpdate();
		forward.onUpdate();
	}

	@Override
	void bufferValues(){
		left.bufferValues();
		up.bufferValues();
		forward.bufferValues();
	}
}
