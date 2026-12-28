package litematicablockfilter;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.world.level.block.Block;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.render.GuiContext;

import fi.dy.masa.litematica.util.SchematicWorldRefresher;

/** The tab for showing and hiding block types. */
final class BlockFilterScreen extends PanelScreen
{
	private final SchematicBlocks schematicBlocks;
	private final List<Block> blocks;
	private String summary;

	BlockFilterScreen(SchematicBlocks schematicBlocks)
	{
		this.schematicBlocks = schematicBlocks;
		this.blocks = sortByName(schematicBlocks.types().stream());
		this.updateSummary();
	}

	/** Saves the new hidden set and redraws the schematic with it right away. */
	private void apply(Set<Block> hidden)
	{
		if (hidden.equals(HiddenBlocks.get()) == false)
		{
			Configs.setHiddenBlocks(hidden);
			SchematicWorldRefresher.INSTANCE.updateAll();
			this.updateSummary();
		}
	}

	private void toggle(Block block)
	{
		Set<Block> hidden = new HashSet<>(HiddenBlocks.get());

		if (hidden.remove(block) == false)
		{
			hidden.add(block);
		}

		this.apply(hidden);
	}

	private void hideAll()
	{
		Set<Block> hidden = new HashSet<>(HiddenBlocks.get());
		hidden.addAll(this.blocks);
		this.apply(hidden);
	}

	private void updateSummary()
	{
		long hidden = this.blocks.stream().filter(HiddenBlocks.get()::contains).count();
		this.summary = this.blocks.size() + " block types, " + (hidden == 0 ? "all shown" : hidden + " hidden");
	}

	@Override
	public void initGui()
	{
		super.initGui();

		this.addTabs(this.schematicBlocks);
		this.addFooterButton(0, 62, "Show all", (button, mouse) -> this.apply(Set.of()));
		this.addFooterButton(66, 62, "Hide all", (button, mouse) -> this.hideAll());
		this.addFooterButton(132, 92, "Key: " + Configs.OPEN_SCREEN.getKeybind().getKeysDisplayString(),
				(button, mouse) -> GuiBase.openGui(new HotkeyScreen().setParent(this)))
				.setHoverStrings("Change the hotkey that opens this panel");
	}

	@Override
	Collection<Block> getBlocks()
	{
		return this.blocks;
	}

	@Override
	String getSummary()
	{
		return this.summary;
	}

	@Override
	Row createRow(int x, int y, int width, int height, Block block, int listIndex)
	{
		return new Row(x, y, width, height, block, listIndex, id(block), 30)
		{
			@Override
			void clicked()
			{
				BlockFilterScreen.this.toggle(block);
			}

			@Override
			boolean isFaded()
			{
				return HiddenBlocks.get().contains(block);
			}

			@Override
			void drawRightSide(GuiContext ctx, boolean hovered)
			{
				int switchX = this.x + this.width - 27;
				drawBox(ctx, switchX, this.y + 6, 22, 12, this.isFaded() ? SWITCH_OFF : ACCENT);
				drawBox(ctx, this.isFaded() ? switchX + 2 : switchX + 12, this.y + 8, 8, 8, TEXT);
			}
		};
	}
}
