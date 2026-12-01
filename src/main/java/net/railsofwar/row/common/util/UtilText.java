package net.railsofwar.row.common.util;

import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;

public class UtilText{
	public static TextComponentTranslation format(TextFormatting color, String str, Object... args){
		TextComponentTranslation ret = new TextComponentTranslation(str, args);
		ret.getStyle().setColor(color);
		return ret;
	}
}
