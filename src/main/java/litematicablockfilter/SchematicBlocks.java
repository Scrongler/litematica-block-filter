package litematicablockfilter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.litematica.schematic.container.LitematicaBitArray;
import fi.dy.masa.litematica.schematic.container.LitematicaBlockStateContainer;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacement;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacementManager;

/** Reads and replaces the blocks of all placed schematics. One instance lives as long as the panel is open. */
final class SchematicBlocks
{
	/** The palette a region had before a replacement. */
	private record Previous(LitematicaSchematic schematic, LitematicaBlockStateContainer container, List<BlockState> palette)
	{
	}

	private final Deque<List<Previous>> undoSteps = new ArrayDeque<>();

	private static Set<LitematicaSchematic> schematics()
	{
		Set<LitematicaSchematic> schematics = new LinkedHashSet<>();

		for (SchematicPlacement placement : DataManager.getSchematicPlacementManager().getAllSchematicsPlacements())
		{
			schematics.add(placement.getSchematic());
		}

		return schematics;
	}

	private static List<LitematicaBlockStateContainer> regions(LitematicaSchematic schematic)
	{
		return schematic.getAreaSizes().keySet().stream().map(schematic::getSubRegionContainer).filter(Objects::nonNull).toList();
	}

	/** The block types in the placed schematics, without air. */
	Set<Block> types()
	{
		Set<Block> types = new HashSet<>();

		for (LitematicaSchematic schematic : schematics())
		{
			for (LitematicaBlockStateContainer region : regions(schematic))
			{
				region.getPalette().fromMapping().stream().filter(state -> state.isAir() == false).forEach(state -> types.add(state.getBlock()));
			}
		}

		return types;
	}

	/** How often each block type is used, without air. Goes through every block, so it is only for when the list is opened. */
	Map<Block, Long> counts()
	{
		Map<Block, Long> counts = new HashMap<>();

		for (LitematicaSchematic schematic : schematics())
		{
			regions(schematic).forEach(region -> count(region, counts));
		}

		return counts;
	}

	static void count(LitematicaBlockStateContainer region, Map<Block, Long> counts)
	{
		List<BlockState> palette = region.getPalette().fromMapping();
		LitematicaBitArray ids = region.getArray();
		long[] countById = new long[palette.size()];

		for (long i = 0, size = ids.size(); i < size; ++i)
		{
			int id = ids.getAt(i);

			if (id < countById.length)
			{
				++countById[id];
			}
		}

		for (int id = 0; id < countById.length; ++id)
		{
			if (countById[id] > 0 && palette.get(id).isAir() == false)
			{
				counts.merge(palette.get(id).getBlock(), countById[id], Long::sum);
			}
		}
	}

	/** Replaces a block type in all placed schematics, in memory like Litematica's own rebuild mode does. */
	void replace(Block from, Block to)
	{
		List<Previous> step = new ArrayList<>();

		for (LitematicaSchematic schematic : schematics())
		{
			for (LitematicaBlockStateContainer region : regions(schematic))
			{
				List<BlockState> before = replace(region, from, to);

				if (before != null)
				{
					step.add(new Previous(schematic, region, before));
				}
			}
		}

		if (step.isEmpty() == false)
		{
			this.undoSteps.push(step);
			onModified(step);
		}
	}

	/**
	 * Only swaps the palette entries: the block ids stored per position stay the same. This can leave two entries with
	 * the same state, which the palettes allow. The palette must keep its size, as the file format derives the id size from it.
	 *
	 * @return the previous palette, or null if the region doesn't contain the block
	 */
	static List<BlockState> replace(LitematicaBlockStateContainer region, Block from, Block to)
	{
		List<BlockState> before = region.getPalette().fromMapping();

		if (before.stream().noneMatch(state -> state.is(from)))
		{
			return null;
		}

		// Keeps the shared properties, such as the direction of stairs
		region.getPalette().setMapping(before.stream().map(state -> state.is(from) ? to.withPropertiesOf(state) : state).toList());
		return before;
	}

	boolean canUndo()
	{
		return this.undoSteps.isEmpty() == false;
	}

	void undo()
	{
		List<Previous> step = this.undoSteps.pop();
		step.forEach(previous -> previous.container.getPalette().setMapping(previous.palette));
		onModified(step);
	}

	private static void onModified(Collection<Previous> step)
	{
		SchematicPlacementManager manager = DataManager.getSchematicPlacementManager();

		step.stream().map(Previous::schematic).distinct().forEach(schematic -> {
			schematic.getMetadata().setTimeModifiedToNow();
			schematic.getMetadata().setModifiedSinceSaved();
			manager.markAllPlacementsOfSchematicForRebuild(schematic);
		});
	}

	/** @return a placed schematic with changes that are not in its file yet, or null */
	LitematicaSchematic unsaved()
	{
		return schematics().stream().filter(schematic -> schematic.getMetadata().wasModifiedSinceSaved()).findFirst().orElse(null);
	}
}
