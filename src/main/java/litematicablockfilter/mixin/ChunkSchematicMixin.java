package litematicablockfilter.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;

import fi.dy.masa.litematica.world.ChunkSchematic;

import litematicablockfilter.HiddenBlocks;

/** Reads of schematic chunks, including those of other easy place mods. WorldSchematicMixin covers the world itself. */
@Mixin(ChunkSchematic.class)
abstract class ChunkSchematicMixin extends LevelChunk
{
	private ChunkSchematicMixin(Level level, ChunkPos pos)
	{
		super(level, pos);
	}

	@ModifyReturnValue(method = "getBlockState", at = @At("RETURN"))
	private BlockState blockfilter$skipHidden(BlockState original)
	{
		return HiddenBlocks.filterEasyPlace(original);
	}

	/** LevelChunk reads fluids straight from the section, which would still let easy place aim at hidden water. */
	@Override
	public FluidState getFluidState(BlockPos pos)
	{
		return this.getBlockState(pos).getFluidState();
	}
}
