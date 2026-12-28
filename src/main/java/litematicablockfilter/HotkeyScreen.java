package litematicablockfilter;

import java.util.List;

import fi.dy.masa.malilib.gui.GuiConfigsBase;

/** MaLiLib only lets hotkeys be rebound in game from a config screen. */
final class HotkeyScreen extends GuiConfigsBase
{
	HotkeyScreen()
	{
		super(10, 50, BlockFilter.MOD_ID, null, BlockFilter.MOD_NAME);
		this.useTitleHierarchy = false;
	}

	@Override
	public List<ConfigOptionWrapper> getConfigs()
	{
		return ConfigOptionWrapper.createFor(List.of(Configs.OPEN_SCREEN));
	}
}
