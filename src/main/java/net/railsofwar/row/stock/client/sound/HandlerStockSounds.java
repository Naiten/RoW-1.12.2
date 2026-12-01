package net.railsofwar.row.stock.client.sound;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber
public class HandlerStockSounds{
	public static final SoundEvent REGULATOR_POSITIONAL_CLICK = getSoundEvent("row:regulator_positional_click");
	public static final SoundEvent REVERSER_POSITIONAL_CLICK = getSoundEvent("row:reverser_positional_click");
	public static final SoundEvent LOCKED_CONTROL = getSoundEvent("row:locked_control");
	public static final SoundEvent shay_piston = getSoundEvent("row:shay_piston");

	public static final SoundEvent coupler_break = getSoundEvent("row:coupler_break");

	public static final SoundEvent turntable = getSoundEvent("row:turntable");

	@SubscribeEvent
	public static void on(RegistryEvent.Register<SoundEvent> on){
		on.getRegistry().registerAll(REGULATOR_POSITIONAL_CLICK, REVERSER_POSITIONAL_CLICK, LOCKED_CONTROL);
		on.getRegistry().registerAll(shay_piston);
	}

	public static SoundEvent getSoundEvent(String s){
		ResourceLocation rl = new ResourceLocation(s);
		return new SoundEvent(rl).setRegistryName(rl);
	}
}
