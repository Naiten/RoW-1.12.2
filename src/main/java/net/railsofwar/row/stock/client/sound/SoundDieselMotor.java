package net.railsofwar.row.stock.client.sound;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.stock.core.RollingStock;

import static net.railsofwar.row.stock.client.sound.HandlerStockSounds.getSoundEvent;

@SideOnly(Side.CLIENT)
public class SoundDieselMotor extends MovingSound{
	public static final SoundEvent KOF_MOTOR_0 = getSoundEvent("row:kof_motor_0");
	public static final SoundEvent KOF_MOTOR_1 = getSoundEvent("row:kof_motor_1");
	public static final SoundEvent KOF_MOTOR_2 = getSoundEvent("row:kof_motor_2");
	public static final SoundEvent KOF_MOTOR_3 = getSoundEvent("row:kof_motor_3");
	public static final SoundEvent KOF_MOTOR_4 = getSoundEvent("row:kof_motor_4");
	public static final SoundEvent KOF_MOTOR_5 = getSoundEvent("row:kof_motor_5");
	private RollingStock loco;

	public SoundDieselMotor(RollingStock loco, SoundEvent e){
		super(e, SoundCategory.NEUTRAL);
		this.loco = loco;
		volume = 0.5f;
		repeat = true;
		repeatDelay = 0;
	}

	@Override
	public void update(){
		if(loco.isDead)
			donePlaying = true;
		else{
			xPosF = (float) loco.posX;
			yPosF = (float) loco.posY;
			zPosF = (float) loco.posZ;
		}
	}
}
