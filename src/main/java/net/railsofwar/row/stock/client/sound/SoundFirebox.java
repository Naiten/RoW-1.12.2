package net.railsofwar.row.stock.client.sound;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.stock.core.RollingStock;

import static net.railsofwar.row.stock.client.sound.HandlerStockSounds.getSoundEvent;

@SideOnly(Side.CLIENT)
public class SoundFirebox extends MovingSound{
	private RollingStock loco;

	public SoundFirebox(RollingStock loco){
		super(getSoundEvent("row:firebox_idle"), SoundCategory.NEUTRAL);
		this.loco = loco;
		volume = 0.6f;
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
