package net.railsofwar.row.common.client.util;

import com.google.common.collect.ImmutableMap;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraftforge.client.model.pipeline.LightUtil;
import net.minecraftforge.common.model.IModelState;
import net.railsofwar.row.common.math.UtilMath;
import net.railsofwar.row.common.math.rota.RotaVec;
import net.railsofwar.row.stock.core.roller.RollerAxle;
import net.railsofwar.row.stock.core.roller.RollerFrame;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import javax.vecmath.Vector3f;

import static net.railsofwar.row.track.client.util.UtilModelTRSR.st;

public class UtilModels{

	@Nullable
	public static IModel loadModel(String modelLocation, String textureLocation){
		try{
			return ModelLoaderRegistry.getModel(new ResourceLocation(modelLocation))
					.process(ImmutableMap.of("flip-v", "true"))
					.retexture(ImmutableMap.of("#None", textureLocation));
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}

	@Nullable
	public static IModel loadModel(ResourceLocation modelLocation, String textureLocation){
		try{
			return ModelLoaderRegistry.getModel(modelLocation)
					.process(ImmutableMap.of("flip-v", "true"))
					.retexture(ImmutableMap.of("#None", textureLocation));
		}catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}

	public static IModel textureModel(IModel model, String material, String textureLocation){
		return model.retexture(ImmutableMap.of(material, textureLocation));
	}

	public static IBakedModel bake(IModel model){
		return model.bake(st(), DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter());
	}

	public static IBakedModel bakeModel(IModel model, IModelState state){
		return model.bake(state, DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter());
	}

	public static void renderModel(IBakedModel model){
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder renderer = tessellator.getBuffer();
		renderer.begin(GL11.GL_QUADS, DefaultVertexFormats.ITEM);
		for(BakedQuad bakedquad : model.getQuads(null, null, 0))
			LightUtil.renderQuadColor(renderer, bakedquad, 0xFFFFFFFF);
		tessellator.draw();
	}

	public static void translateToRelIn(RotaVec p){
		GL11.glTranslatef(p.getRelXIn(), p.getRelYIn(), p.getRelZIn());
	}

	public static void translateToRelIn(RotaVec p, float scale){
		GL11.glTranslatef(p.getRelXIn()*scale, p.getRelYIn()*scale, p.getRelZIn()*scale);
	}

	public static void translateToRelOut(RotaVec p){
		GL11.glTranslatef(p.getRelXOut(), p.getRelYOut(), p.getRelZOut());
	}

	public static void translateToRelOut(RotaVec p, float scale){
		GL11.glTranslatef(p.getRelXOut()*scale, p.getRelYOut()*scale, p.getRelZOut()*scale);
	}

	public static void translateWOrig(float x, float y, float z, float ox, float oy, float oz){
		GL11.glTranslatef(x-ox, y-oy, z-oz);
	}

	public static void translateWOrig(float x, float y, float z, Entity orig){
		GL11.glTranslatef(x-(float)orig.posX, y-(float)orig.posY, z-(float)orig.posZ);
	}

	public static void translateWOrig(RollerFrame f, Entity orig, float partial){
		translateWOrig(
				UtilMath.inp(f.posX, f.posXPrev, partial),
				UtilMath.inp(f.posY, f.posYPrev, partial),
				UtilMath.inp(f.posZ, f.posZPrev, partial),
				orig);
	}

	public static void translateWOrig(RotaVec p, Entity orig, float partial){
		translateWOrig(p.getXInp(partial), p.getYInp(partial), p.getZInp(partial), orig);
	}

	public static void translateWOrig(RotaVec p, Entity orig){
		GL11.glTranslatef(p.getX()-(float) orig.posX, p.getY()-(float) orig.posY, p.getZ()-(float) orig.posZ);
	}

	/** doBox **/
	public static void doBox(AxisAlignedBB bb, int w){
		doBox(bb, 1, 0, 0, 0, 1, 0, 0, 0, 1, 2);
	}

	public static void doBox(AxisAlignedBB bb, float r, float g, float b, int w){

	}

	public static void doBox(AxisAlignedBB bb,
							 float rx, float gx, float bx,
							 float ry, float gy, float by,
							 float rz, float gz, float bz, int w){
		doVector((float) bb.minX, (float)bb.minY, (float)bb.minZ, (float)bb.maxX, (float) bb.minY, (float) bb.minZ, rx, gx, bx, w);
		doVector((float) bb.minX, (float)bb.minY, (float)bb.maxZ, (float)bb.maxX, (float) bb.minY, (float) bb.maxZ, rx, gx, bx, w);
		doVector((float) bb.minX, (float)bb.maxY, (float)bb.minZ, (float)bb.maxX, (float) bb.maxY, (float) bb.minZ, rx, gx, bx, w);
		doVector((float) bb.minX, (float)bb.maxY, (float)bb.maxZ, (float)bb.maxX, (float) bb.maxY, (float) bb.maxZ, rx, gx, bx, w);

		doVector((float) bb.minX, (float)bb.minY, (float)bb.minZ, (float)bb.minX, (float) bb.maxY, (float) bb.minZ, ry, gy, by, w);
		doVector((float) bb.maxX, (float)bb.minY, (float)bb.minZ, (float)bb.maxX, (float) bb.maxY, (float) bb.minZ, ry, gy, by, w);
		doVector((float) bb.minX, (float)bb.minY, (float)bb.maxZ, (float)bb.minX, (float) bb.maxY, (float) bb.maxZ, ry, gy, by, w);
		doVector((float) bb.maxX, (float)bb.minY, (float)bb.maxZ, (float)bb.maxX, (float) bb.maxY, (float) bb.maxZ, ry, gy, by, w);

		doVector((float) bb.minX, (float)bb.minY, (float)bb.minZ, (float)bb.minX, (float) bb.minY, (float) bb.maxZ, rz, gz, bz, w);
		doVector((float) bb.maxX, (float)bb.minY, (float)bb.minZ, (float)bb.maxX, (float) bb.minY, (float) bb.maxZ, rz, gz, bz, w);
		doVector((float) bb.minX, (float)bb.maxY, (float)bb.minZ, (float)bb.minX, (float) bb.maxY, (float) bb.maxZ, rz, gz, bz, w);
		doVector((float) bb.maxX, (float)bb.maxY, (float)bb.minZ, (float)bb.maxX, (float) bb.maxY, (float) bb.maxZ, rz, gz, bz, w);
	}


	/** doAxes **/
	/* frame, entity */
	public static void doAxes(RollerFrame f, Entity o, float k, int w){
		doAxes(f.posX, f.posY, f.posZ, (float) o.posX, (float) o.posY, (float) o.posZ, k, w);
	}

	public static void doAxes(RollerFrame f, float partial, Entity o, float k, int w){
		doAxes(f.getXInp(partial), f.getYInp(partial), f.getZInp(partial), (float) o.posX, (float) o.posY, (float) o.posZ, k, w);
	}

	/* axle, entity */
	public static void doAxes(RollerAxle a, Entity o, float k, int w){
		doAxes(a.posX, a.posY, a.posZ, (float) o.posX, (float) o.posY, (float) o.posZ, k, w);
	}

	public static void doAxes(RollerAxle a, float partial, Entity o, float k, int w){
		doAxes(a.getXInp(partial), a.getYInp(partial), a.getZInp(partial), (float) o.posX, (float) o.posY, (float) o.posZ, k, w);
	}

	/* rotavec, entity */
	public static void doAxes(RotaVec p, Entity o, float k, int w){
		doAxes(p, (float) o.posX, (float) o.posY, (float) o.posZ, k, w);
	}

	public static void doAxes(RotaVec p, float partial, Entity o, float k, int w){
		doAxes(p.getXInp(partial), p.getYInp(partial), p.getZInp(partial), o, k, w);
	}

	/* xyz, entity */
	public static void doAxes(float x, float y, float z, Entity o, float k, int w){
		doAxes(x, y, z, (float) o.posX, (float) o.posY, (float) o.posZ, k, w);
	}

	/* rotavec, o xyz */
	public static void doAxes(RotaVec p, float ox, float oy, float oz, float k, int w){
		doAxes(p.getX(), p.getY(), p.getZ(), ox, oy, oz, k, w);
	}

	public static void doAxes(RotaVec p, float partial, float ox, float oy, float oz, float k, int w){
		doAxes(p.getXInp(partial), p.getYInp(partial), p.getZInp(partial), ox, oy, oz, k, w);
	}

	/* xyz, o xyz */
	public static void doAxes(float x, float y, float z, float ox, float oy, float oz, float k, int w){
		doVector(x-ox, y-oy, z-oz, 1f, 0f, 0f, k, 1f, 0f, 0f, w);
		doVector(x-ox, y-oy, z-oz, 0f, 1f, 0f, k, 0f, 1f, 0f, w);
		doVector(x-ox, y-oy, z-oz, 0f, 0f, 1f, k, 0f, 0f, 1f, w);
	}


	public static void doAxes(RotaVec p, float k, int w, boolean both) {
		doVector(p, 1f, 0f, 0f, k, 1f, 0f, 0f, w);
		doVector(p, 0f, 1f, 0f, k, 0f, 1f, 0f, w);
		doVector(p, 0f, 0f, 1f, k, 0f, 0f, 1f, w);
		if (both) {
			doVector(p, 1f, 0f, 0f, -k, 1f, 0f, 0f, w);
			doVector(p, 0f, 1f, 0f, -k, 0f, 1f, 0f, w);
			doVector(p, 0f, 0f, 1f, -k, 0f, 0f, 1f, w);
		}
	}

	public static void doAxes(RotaVec p, float k, int w){
		doVector(p, 1f, 0f, 0f, k, 1f, 0f, 0f, w);
		doVector(p, 0f, 1f, 0f, k, 0f, 1f, 0f, w);
		doVector(p, 0f, 0f, 1f, k, 0f, 0f, 1f, w);
	}

	public static void doAxes(Vector3f p, float k, int w){
		doVector(p, 1f, 0f, 0f, k, 1f, 0f, 0f, w);
		doVector(p, 0f, 1f, 0f, k, 0f, 1f, 0f, w);
		doVector(p, 0f, 0f, 1f, k, 0f, 0f, 1f, w);
	}

	public static void doAxes(float px, float py, float pz, float k, int w){
		doVector(px, py, pz, 1f, 0f, 0f, k, 1f, 0f, 0f, w);
		doVector(px, py, pz, 0f, 1f, 0f, k, 0f, 1f, 0f, w);
		doVector(px, py, pz, 0f, 0f, 1f, k, 0f, 0f, 1f, w);
	}


	/* doVector */

	public static void doVector(RotaVec p, Vector3f d, float k, float r, float g, float b, int w){
		doVector(p.getX(), p.getY(), p.getZ(), d.getX(), d.getY(), d.getY(), k, r, g, b, w);
	}

	public static void doVector(RotaVec p, float ox, float oy, float oz, float x, float y, float z, float k, float r, float g, float b, int w){
		doVector(p.getX()-ox, p.getY()-oy, p.getZ()-oz, x, y, z, k, r, g, b, w);
	}

	public static void doVector(RotaVec p, float x, float y, float z, float k, float r, float g, float b, int w){
		doVector(p.getX(), p.getY(), p.getZ(), x, y, z, k, r, g, b, w);
	}


	public static void doVector(Entity o, Vector3f p, Vector3f d, float k, float r, float g, float b, int w){
		doVector(p.getX()-(float)o.posX, p.getY()-(float)o.posY, p.getZ()-(float)o.posZ,
				d.getX(), d.getY(), d.getZ(), k, r, g, b, w);
	}

	public static void doVector(Vector3f p, Vector3f d, float k, float r, float g, float b, int w){
		doVector(p.getX(), p.getY(), p.getZ(), d.getX(), d.getY(), d.getZ(), k, r, g, b, w);
	}

	public static void doVector(Vector3f p, float x, float y, float z, float k, float r, float g, float b, int w){
		doVector(p.getX(), p.getY(), p.getZ(), x, y, z, k, r, g, b, w);
	}

	public static void doVector(float px, float py, float pz, float x, float y, float z, float k, float r, float g, float b, int w){
		doVector(px, py, pz, px+k*x, py+k*y, pz+k*z, r, g, b, w);
	}

	public static void doVector(float x0, float y0, float z0, float x1, float y1, float z1, float r, float g, float b, int w){
		GL11.glPushMatrix();
		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder builder = tessellator.getBuffer();
		GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GlStateManager.disableAlpha();
		GL11.glLineWidth(w);
		builder.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
		builder.pos(x0, y0, z0).color(r, g, b, 1f).endVertex();
		builder.pos(x1, y1, z1).color(r, g, b, 1f).endVertex();
		tessellator.draw();
		GlStateManager.enableAlpha();
		GL11.glPopAttrib();
		GL11.glPopMatrix();
	}
}
