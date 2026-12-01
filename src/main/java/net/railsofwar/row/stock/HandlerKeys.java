package net.railsofwar.row.stock;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.railsofwar.row.RoW;
import net.railsofwar.row.common.Config;
import net.railsofwar.row.stock.core.RollingStock;
import net.railsofwar.row.stock.core.plugin.*;
import net.railsofwar.row.stock.packets.PacketBrakeScrew;
import net.railsofwar.row.stock.packets.PacketDismount;
import net.railsofwar.row.stock.packets.PacketRegulator;
import net.railsofwar.row.stock.packets.PacketReverse;
import org.lwjgl.input.Keyboard;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(Side.CLIENT)
public class HandlerKeys{
	private static final String category = "key.categories.row";
	private static final KeyBinding reverseUp = new KeyBinding("1.1. Increase reverse", Keyboard.KEY_Y, category);
	private static final KeyBinding reverseDown = new KeyBinding("1.2. Decrease reverse", Keyboard.KEY_H, category);
	private static final KeyBinding reverseZero = new KeyBinding("1.3. Zero the reverse", Keyboard.KEY_N, category);

	private static final KeyBinding regulatorUp = new KeyBinding("2.1. Increase the regulator", Keyboard.KEY_I, category);
	private static final KeyBinding regulatorDown = new KeyBinding("2.2. Decrease the regulator", Keyboard.KEY_K, category);
	private static final KeyBinding regulatorZero = new KeyBinding("2.3. Zero the regulator", Keyboard.KEY_COMMA, category);

//	private static final KeyBinding whistle = new KeyBinding("3.1. Activate whistle / horn", Keyboard.KEY_L, category);
//	private static final KeyBinding whistleDouble = new KeyBinding("3.2. Activate whistle at double rate", Keyboard.KEY_SEMICOLON, category);

	private static final KeyBinding brakeScrewApply = new KeyBinding("3.1. Apply screw brake", Keyboard.KEY_O, category);
	private static final KeyBinding brakeScrewRelease = new KeyBinding("3.2. Release screw brake", Keyboard.KEY_P, category);

	private static final KeyBinding toggleRenderTrackBoxes = new KeyBinding("4.1. Toggle drawing track boxes", Keyboard.KEY_F6, category);

	public static void init(){
		ClientRegistry.registerKeyBinding(reverseUp);
		ClientRegistry.registerKeyBinding(reverseDown);
		ClientRegistry.registerKeyBinding(reverseZero);

		ClientRegistry.registerKeyBinding(regulatorUp);
		ClientRegistry.registerKeyBinding(regulatorDown);
		ClientRegistry.registerKeyBinding(regulatorZero);

		ClientRegistry.registerKeyBinding(brakeScrewApply);
		ClientRegistry.registerKeyBinding(brakeScrewRelease);

//		ClientRegistry.registerKeyBinding(whistle);
//		ClientRegistry.registerKeyBinding(whistleDouble);

		String name = Launch.blackboard.get("fml.deobfuscatedEnvironment").equals(true) ? "unpressKey" : "func_74505_d";
		unpressKeyMethod = ReflectionHelper.findMethod(KeyBinding.class, name, null);
		unpressKeyMethod.setAccessible(true);
	}

	@SubscribeEvent
	public static void on(InputEvent.KeyInputEvent e){
		if(RoW.config != null){
			if(toggleRenderTrackBoxes.isPressed())
				Config.renderTrackBoxes = !Config.renderTrackBoxes;
			unpressKey(toggleRenderTrackBoxes);
		}
		EntityPlayer player = FMLClientHandler.instance().getClientPlayerEntity();
		if(player == null) return;
		if(player.getRidingEntity() instanceof RollingStock && player.equals(Minecraft.getMinecraft().player)){
			RollingStock stock = (RollingStock) player.getRidingEntity();
			if(stock == null || !stock.canControl(player)) return;
			if(FMLClientHandler.instance().getClient().gameSettings.keyBindSneak.isKeyDown()){
				RoWStock.network.sendToServer(new PacketDismount(player.getEntityId()));
				unpressKey(FMLClientHandler.instance().getClient().gameSettings.keyBindSneak);
			}
//			if(stock instanceof IWhistle && (whistle.isPressed() || whistleDouble.isKeyDown())){
//				RoWStock.network.sendToServer(new PacketWhistle(stock.getEntityId(), whistleDouble.isPressed()));
////				if(whistle.isPressed()) unpressKey(whistle);
////				if(whistleDouble.isPressed())
//					unpressKey(whistleDouble);
//			}
		}
	}

	@SideOnly(Side.CLIENT)
	@SubscribeEvent
	public static void on(TickEvent.PlayerTickEvent e){
		if(e.side.isServer()) return;
		if(e.player.getRidingEntity() instanceof RollingStock && e.player.equals(Minecraft.getMinecraft().player)){
			RollingStock stock = (RollingStock) e.player.getRidingEntity();
			if(stock == null || !stock.canControl(e.player)) return;
			if(stock instanceof IReverseD3){
				if(reverseUp.isPressed()){
					RoWStock.network.sendToServer(new PacketReverse(stock.getEntityId(), (byte) 1));
					unpressKey(reverseUp);
				}else if(reverseDown.isPressed()){
					RoWStock.network.sendToServer(new PacketReverse(stock.getEntityId(), (byte) -1));
					unpressKey(reverseDown);
				}
			}
			if(stock instanceof IRegulatorD5 || stock instanceof IRegulatorD2){
				if(regulatorUp.isPressed()){
					RoWStock.network.sendToServer(new PacketRegulator(stock.getEntityId(), (byte) 1));
					unpressKey(regulatorUp);
				}else if(regulatorDown.isPressed()){
					RoWStock.network.sendToServer(new PacketRegulator(stock.getEntityId(), (byte) -1));
					unpressKey(regulatorDown);
				}
			}
			if(stock instanceof IReverseA)
				if(reverseUp.isKeyDown()) RoWStock.network.sendToServer(new PacketReverse(stock.getEntityId(), (byte) 1));
				else if(reverseDown.isKeyDown()) RoWStock.network.sendToServer(new PacketReverse(stock.getEntityId(), (byte) -1));
				else if(reverseZero.isPressed()) RoWStock.network.sendToServer(new PacketReverse(stock.getEntityId(), (byte) 0));
			if(stock instanceof IRegulatorA)
				if(regulatorUp.isKeyDown()) RoWStock.network.sendToServer(new PacketRegulator(stock.getEntityId(), (byte) 1));
				else if(regulatorDown.isKeyDown()) RoWStock.network.sendToServer(new PacketRegulator(stock.getEntityId(), (byte) -1));
				else if(regulatorZero.isPressed() && !((IRegulatorA) stock).getIsRegulatorZeroed())
					RoWStock.network.sendToServer(new PacketRegulator(stock.getEntityId(), (byte) 0));
			if(stock instanceof IBrakeScrew){
				boolean apply = brakeScrewApply.isKeyDown();
				boolean release = brakeScrewRelease.isKeyDown();
				if(apply^release){
					RoWStock.network.sendToServer(new PacketBrakeScrew(stock.getEntityId(), apply, release));
				}
			}
//			if(stock instanceof IWhistle){
//				boolean b1 = whistle.isPressed();
//				boolean b2 = whistleDouble.isPressed();
//				if(b1 || b2){
//					RoWStock.network.sendToServer(new PacketWhistle(stock.getEntityId(), b1, b2));
//					if(b1) unpressKey(whistle);
//					if(b2) unpressKey(whistleDouble);
//				}
//				else if(!b1 && ((IWhistle)stock).getIsWhistlePressed())
//					RoWStock.network.sendToServer(new PacketWhistle(stock.getEntityId(), false, false));
//			}
			unpressDiscreteKeys();
		}
	}


	public static void unpressDiscreteKeys(){
		unpressKey(reverseZero);
		unpressKey(regulatorZero);
//		unpressKey(brake);
//		unpressKey(stoker);
//		unpressKey(horn);
//		unpressKey(light);
//		unpressKey(debug);
//		unpressKey(boxes);
	}

	private static Method unpressKeyMethod;

	public static void unpressKey(KeyBinding keyBinding){
		try{
			unpressKeyMethod.invoke(keyBinding);
		}catch(IllegalAccessException|InvocationTargetException e){
			e.printStackTrace();
		}
	}
}