package litematicablockfilter;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import com.google.common.collect.ImmutableList;
import com.google.gson.JsonObject;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

import fi.dy.masa.malilib.config.ConfigUtils;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.IConfigHandler;
import fi.dy.masa.malilib.config.options.ConfigHotkey;
import fi.dy.masa.malilib.config.options.ConfigStringList;
import fi.dy.masa.malilib.util.FileUtils;
import fi.dy.masa.malilib.util.data.json.JsonUtils;

final class Configs implements IConfigHandler
{
	static final ConfigHotkey OPEN_SCREEN = new ConfigHotkey("openBlockFilter", "M,B",
			"Opens the list of schematic block types to show or hide", "Open block filter", "Open block filter");
	private static final ConfigStringList HIDDEN_BLOCKS = new ConfigStringList("hiddenBlocks", ImmutableList.of());
	private static final List<IConfigBase> OPTIONS = List.of(OPEN_SCREEN, HIDDEN_BLOCKS);

	static void setHiddenBlocks(Set<Block> blocks)
	{
		HiddenBlocks.set(blocks);
		HIDDEN_BLOCKS.setStrings(blocks.stream().map(block -> BuiltInRegistries.BLOCK.getKey(block).toString()).sorted().toList());
		write();
	}

	@Override
	public void load()
	{
		if (JsonUtils.parseJsonFile(file()) instanceof JsonObject root)
		{
			ConfigUtils.readConfigBase(root, "Generic", OPTIONS);
		}

		List<Block> blocks = new ArrayList<>();

		for (String id : HIDDEN_BLOCKS.getStrings())
		{
			// Skips malformed IDs and blocks that no longer exist
			BuiltInRegistries.BLOCK.getOptional(Identifier.tryParse(id)).ifPresent(blocks::add);
		}

		HiddenBlocks.set(Set.copyOf(blocks));
	}

	@Override
	public void save()
	{
		write();
	}

	private static void write()
	{
		JsonObject root = new JsonObject();
		ConfigUtils.writeConfigBase(root, "Generic", OPTIONS);
		FileUtils.createDirectoriesIfMissing(FileUtils.getConfigDirectory());
		JsonUtils.writeJsonToFile(root, file());
	}

	private static Path file()
	{
		return FileUtils.getConfigDirectory().resolve(BlockFilter.MOD_ID + ".json");
	}
}
