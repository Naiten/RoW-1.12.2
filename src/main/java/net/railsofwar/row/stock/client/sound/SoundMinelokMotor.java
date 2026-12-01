package net.railsofwar.row.stock.client.sound;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.stock.core.plugin.IRegulatorD2;
import net.railsofwar.row.stock.fleet.loco.LocoMinelok;

@SideOnly(Side.CLIENT)
public class SoundMinelokMotor extends MovingSound{
	private LocoMinelok loco;
	private final float volumeCap;

	public SoundMinelokMotor(LocoMinelok loco){
		super(HandlerStockSounds.getSoundEvent("row:minelock_motor"), SoundCategory.NEUTRAL);
		this.loco = loco;
		volume = 0.01f;
		repeat = true;
		repeatDelay = 0;
		volumeCap = 1.2F;
	}

	@Override
	public void update(){
		if(loco.isDead)
			donePlaying = true;
		else{
			xPosF = (float) loco.posX;
			yPosF = (float) loco.posY;
			zPosF = (float) loco.posZ;
			float pitchTarget = 1F;
			float volumeTarget = 0.01F;
			if(((IRegulatorD2) loco).getRegulator() != null && ((IRegulatorD2) loco).getRegulator() != IRegulatorD2.EnumRegulatorP2.STOP){
				volumeTarget = volumeCap;
				pitchTarget = 1F + 0.75F*(((IRegulatorD2) loco).getRegulator().ordinal() - 1F)/4F;
			}
			if(volume < volumeTarget- 0.06F)
				volume += 0.03F;
			else if(volume > volumeTarget+ 0.06F)
				volume -= 0.03F;
			else
				volume = volumeTarget;
			if(pitch < pitchTarget- 0.02F)
				pitch += 0.01F;
			else if(pitch > pitchTarget+ 0.02F)
				pitch -= 0.01F;
			else
				pitch = pitchTarget;
		}
	}
}
