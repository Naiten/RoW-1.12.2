package net.railsofwar.row.stock.core.enumeration;

public enum EnumCoupler{
	BufferNChains750(12f/16, /**/  0.10F, 0.20F, 5f/16, /**/ 0.06F, 0.16F, 3f/16, 0.10F, 0.20F),
	LinkNPinMining750(6f/16, /**/  0.03F, 0.10F, 7f/16, /**/ 0.03F, 0.10F, 0f, 0.03F, 0.10F);

	private final float height;
	private final float drawRigidity;
	private final float drawDamping;
	private final float drawFree;
	private final float bufferRigidity;
	private final float bufferDamping;
	private final float bufferFree;
	private final float bufferFrameRigidity;
	private final float bufferFrameDamping;

	EnumCoupler(float height, float drawRigidity, float drawDamping, float drawFree, float bufferRigidity, float bufferDamping, float bufferFree, float bufferFrameRigidity, float bufferFrameDamping){
		this.height = height;
		this.drawRigidity = drawRigidity;
		this.drawDamping = drawDamping;
		this.drawFree = drawFree;
		this.bufferRigidity = bufferRigidity;
		this.bufferDamping = bufferDamping;
		this.bufferFree = bufferFree;
		this.bufferFrameRigidity = bufferFrameRigidity;
		this.bufferFrameDamping = bufferFrameDamping;
	}

	public float getHeight(){
		return height;
	}

	public float getDrawRigidity(){
		return drawRigidity;
	}

	public float getDrawDamping(){
		return drawDamping;
	}

	public float getDrawFree(){
		return drawFree;
	}

	public float getBufferRigidity(){
		return bufferRigidity;
	}

	public float getBufferDamping(){
		return bufferDamping;
	}

	public float getBufferFree(){
		return bufferFree;
	}

	public float getBufferFrameRigidity(){
		return bufferFrameRigidity;
	}

	public float getBufferFrameDamping(){
		return bufferFrameDamping;
	}
}
