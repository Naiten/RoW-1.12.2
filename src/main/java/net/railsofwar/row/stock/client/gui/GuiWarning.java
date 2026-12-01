package net.railsofwar.row.stock.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.IOException;

@SideOnly(Side.CLIENT)
public class GuiWarning extends GuiScreen{
	public GuiWarning(Minecraft m){
		this.mc = m;
	}

	private static final String[] lines = {
			"Warning!", "",
			"This is an early 1.12.2 build of the Rails of War mod",
			"Tracks are fine, but trains are yet buggy",
			"Press Esc to close this screen",
			"", "Use caution", ""
	};

	private boolean expired = false;

	public boolean isExpired(){
		return expired;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks){
		this.drawDefaultBackground();
		drawLines(lines, -2*mc.fontRenderer.FONT_HEIGHT);
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		super.drawScreen(mouseX, mouseY, partialTicks);
	}

	public void drawLines(String[] lines, int h){
		for(String line : lines)
			drawCenteredString(mc.fontRenderer, line, width/2, (height/2)+(h += mc.fontRenderer.FONT_HEIGHT), Integer.parseInt("FFAA00", 16));
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) throws IOException{
		expired = true;
		super.keyTyped(typedChar, keyCode);
	}
}
