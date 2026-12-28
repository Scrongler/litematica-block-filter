package litematicablockfilter;

import java.util.List;

import net.fabricmc.api.ClientModInitializer;

import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.event.InitializationHandler;
import fi.dy.masa.malilib.event.InputEventHandler;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.hotkeys.IKeybindManager;
import fi.dy.masa.malilib.hotkeys.IKeybindProvider;
import fi.dy.masa.malilib.registry.Registry;
import fi.dy.masa.malilib.util.data.ModInfo;

public final class BlockFilter implements ClientModInitializer, IKeybindProvider
{
	static final String MOD_ID = "litematica-block-filter";
	static final String MOD_NAME = "Litematica Block Filter";

	@Override
	public void onInitializeClient()
	{
		InitializationHandler.getInstance().registerInitializationHandler(this::registerModHandlers);
	}

	private void registerModHandlers()
	{
		ConfigManager.getInstance().registerConfigHandler(MOD_ID, new Configs());
		Registry.CONFIG_SCREEN.registerConfigScreenFactory(new ModInfo(MOD_ID, MOD_NAME, HotkeyScreen::new));
		InputEventHandler.getKeybindManager().registerKeybindProvider(this);

		Configs.OPEN_SCREEN.getKeybind().setCallback((action, key) -> {
			GuiBase.openGui(new BlockFilterScreen(new SchematicBlocks()));
			return true;
		});
	}

	@Override
	public void addKeysToMap(IKeybindManager manager)
	{
		manager.addKeybindToMap(Configs.OPEN_SCREEN.getKeybind());
	}

	@Override
	public void addHotkeys(IKeybindManager manager)
	{
		manager.addHotkeysForCategory(MOD_NAME, "Hotkeys", List.of(Configs.OPEN_SCREEN));
	}
}
