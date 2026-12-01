package net.railsofwar.row.track.block;

import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.model.obj.OBJModel;
import net.minecraftforge.common.property.ExtendedBlockState;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;
import net.railsofwar.row.stock.item.ItemStock;
import net.railsofwar.row.track.tileentity.TileTurntable;

import static net.railsofwar.row.stock.client.sound.HandlerStockSounds.turntable;

public class BlockTurntable extends BlockTrackSWNE{
	public BlockTurntable(String name){
		super(name);
	}


	@Override
	protected BlockStateContainer createBlockState(){
		IProperty[] listedProperties = new IProperty[0];
		IUnlistedProperty[] unlistedProperties =
				new IUnlistedProperty[]{
						OBJModel.OBJProperty.INSTANCE,
						shape,
						mirrored,
						scalarA,
						scalarB,
						railway,
						trackState,
						seed,
						direction};
		return new ExtendedBlockState(this, listedProperties, unlistedProperties);
	}

	@Override
	public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos){
		if(!(state instanceof IExtendedBlockState)) return state;
		return ((IExtendedBlockState) super.getExtendedState(state, world, pos));
//				.withProperty(BlockTrackSWNE.direction, dir);
	}
	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ){
		if(!world.isRemote){
			if(!(player.getHeldItem(hand).getItem() instanceof ItemStock)){
				TileTurntable tile = (TileTurntable) world.getTileEntity(pos);
				if(tile != null){
					tile.step(!player.isSneaking());
					world.notifyBlockUpdate(pos, state, world.getBlockState(pos), 3);
					world.playSound(null, player.posX, player.posY, player.posZ, turntable, SoundCategory.BLOCKS, 1.0F, 1.0F);
				}
			}else return false;
		}
		return true;
	}

	@Override
	public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack){
		if(world.isRemote) return;
		// todo
	}

	@Override
	public boolean hasTileEntity(IBlockState state){
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, IBlockState state){
		return new TileTurntable();
	}
}
