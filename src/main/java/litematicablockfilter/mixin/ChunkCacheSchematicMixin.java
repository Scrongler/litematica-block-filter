package litematicablockfilter.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

import fi.dy.masa.litematica.render.schematic.ChunkCacheSchematic;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import fi.dy.masa.litematica.world.WorldSchematic;

import litematicablockfilter.HiddenBlocks;

@Mixin(ChunkCacheSchematic.class)
abstract class ChunkCacheSchematicMixin
{
	@Shadow @Final protected Level world;
	@Shadow protected int chunkStartX;
	@Shadow protected int chunkStartZ;
	@Shadow protected LevelChunk[][] chunkArray;

	/** Client view only: the schematic chunks at the same positions as {@link #chunkArray}. */
	@Unique private LevelChunk[][] blockfilter$schematicChunks;

	@ModifyReturnValue(method = "getBlockState", at = @At("RETURN"))
	private BlockState blockfilter$hideBlock(BlockState original, BlockPos pos)
	{
		if (HiddenBlocks.get().isEmpty() || original.isAir())
		{
			return original;
		}

		if (this.world instanceof WorldSchematic)
		{
			return HiddenBlocks.filter(original, original);
		}

		LevelChunk[][] chunks = this.blockfilter$schematicChunks;

		if (chunks == null && (chunks = this.blockfilter$findSchematicChunks()) == null)
		{
			return original;
		}

		// Always in bounds: outside of chunkArray the original state is air
		LevelChunk chunk = chunks[(pos.getX() >> 4) - this.chunkStartX][(pos.getZ() >> 4) - this.chunkStartZ];
		return HiddenBlocks.filter(original, chunk.getBlockState(pos));
	}

	/**
	 * Runs once per view (one chunk rebuild). WorldSchematic.getBlockState() boxes a Long
	 * for its chunk map lookup, so calling that for every block would allocate.
	 */
	@Unique
	private LevelChunk[][] blockfilter$findSchematicChunks()
	{
		WorldSchematic schematic = SchematicWorldHandler.getSchematicWorld();

		if (schematic == null)
		{
			return null;
		}

		LevelChunk[][] chunks = new LevelChunk[this.chunkArray.length][this.chunkArray[0].length];

		for (int x = 0; x < chunks.length; ++x)
		{
			for (int z = 0; z < chunks[x].length; ++z)
			{
				chunks[x][z] = schematic.getChunk(this.chunkStartX + x, this.chunkStartZ + z);
			}
		}

		return this.blockfilter$schematicChunks = chunks;
	}
}
