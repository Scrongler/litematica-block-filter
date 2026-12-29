package litematicablockfilter.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.WritableLevelData;

import fi.dy.masa.litematica.world.WorldSchematic;

import litematicablockfilter.HiddenBlocks;

/** Lithium makes Level read the chunk sections directly, which never reaches ChunkSchematic.getBlockState(). */
@Mixin(WorldSchematic.class)
abstract class WorldSchematicMixin extends Level
{
	private WorldSchematicMixin(WritableLevelData data, ResourceKey<Level> key, RegistryAccess registries, Holder<DimensionType> type)
	{
		super(data, key, registries, type, true, false, 0L, 0);
	}

	@Override
	public BlockState getBlockState(BlockPos pos)
	{
		return HiddenBlocks.filterEasyPlace(super.getBlockState(pos));
	}

	@Override
	public FluidState getFluidState(BlockPos pos)
	{
		return this.getBlockState(pos).getFluidState();
	}
}
