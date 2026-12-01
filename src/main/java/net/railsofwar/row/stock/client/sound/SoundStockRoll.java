package net.railsofwar.row.stock.client.sound;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.stock.core.RollingStock;

@SideOnly(Side.CLIENT)
public class SoundStockRoll extends MovingSound{
	private RollingStock stock;
	private final float speedCap;
	private final float volumeCap;

	public SoundStockRoll(RollingStock stock){
		super(HandlerStockSounds.getSoundEvent("row:stock_roll"), SoundCategory.NEUTRAL);
		this.stock = stock;
		volume = 0.01F;
		pitch = 1f;
		repeat = true;
		repeatDelay = 0;
		speedCap = 0.56F;
		volumeCap = 0.8F;
	}

	@Override
	public void update(){
		if(stock.isDead)
			donePlaying = true;
		else{
			xPosF = (float) stock.posX;
			yPosF = (float) stock.posY;
			zPosF = (float) stock.posZ;
			float speed = Math.abs(stock.speed);
			if(speed >= 1e-3F)
				if(speed < speedCap)
					volume = volumeCap*(speed/speedCap);
				else
					volume = volumeCap;
			else
				volume = 0F;
		}
	}
}
