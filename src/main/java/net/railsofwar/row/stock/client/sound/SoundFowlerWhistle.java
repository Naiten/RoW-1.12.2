package net.railsofwar.row.stock.client.sound;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.plugin.IWhistle;

import static net.railsofwar.row.stock.client.sound.HandlerStockSounds.getSoundEvent;

@SideOnly(Side.CLIENT)
public class SoundFowlerWhistle extends MovingSound{
	private RollingStock loco;

	public SoundFowlerWhistle(RollingStock loco){
		super(getSoundEvent("row:whistle_steam"), SoundCategory.NEUTRAL);
		this.loco = loco;
		volume = ((IWhistle)loco).getLoudnessWhistle();
		pitch = ((IWhistle)loco).getPitchWhistle();
		repeat = true;
		repeatDelay = 0;
	}

	@Override
	public void update(){
		if(loco.isDead)
			donePlaying = true;
		else{
			volume = ((IWhistle)loco).getLoudnessWhistle();
			pitch = ((IWhistle)loco).getPitchWhistle();
			xPosF = (float) loco.posX;
			yPosF = (float) loco.posY;
			zPosF = (float) loco.posZ;
		}
	}
}
