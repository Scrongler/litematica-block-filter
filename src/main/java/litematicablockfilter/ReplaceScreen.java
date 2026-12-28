package litematicablockfilter;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import net.minecraft.world.level.block.Block;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.render.GuiContext;

import fi.dy.masa.litematica.gui.GuiSchematicSave;
import fi.dy.masa.litematica.schematic.LitematicaSchematic;

/** The tab that lists the used blocks with their amounts, like a material list, for replacing them. */
final class ReplaceScreen extends PanelScreen
{
	private final SchematicBlocks schematicBlocks;
	private Map<Block, Long> counts = Map.of();
	private List<Block> blocks = List.of();
	private String summary = "";

	ReplaceScreen(SchematicBlocks schematicBlocks)
	{
		this.schematicBlocks = schematicBlocks;
	}

	void replace(Block from, Block to)
	{
		this.schematicBlocks.replace(from, to);
	}

	/** Also runs when coming back from the block picker or the save screen. */
	@Override
	public void initGui()
	{
		LitematicaSchematic unsaved = this.schematicBlocks.unsaved();
		this.counts = this.schematicBlocks.counts();
		this.blocks = this.counts.keySet().stream()
				.sorted(Comparator.<Block, Long>comparing(this.counts::get).reversed().thenComparing(PanelScreen::name)).toList();
		this.summary = this.blocks.size() + " block types" + (unsaved != null ? GuiBase.TXT_GOLD + ", changes not saved to file" : "");
		super.initGui();

		this.addTabs(this.schematicBlocks);
		FlatButton undo = this.addFooterButton(0, 62, "Undo", (button, mouse) -> {
			this.schematicBlocks.undo();
			this.initGui();
		});
		undo.setEnabled(this.schematicBlocks.canUndo());
		undo.setHoverStrings("Undo the last replacement. Works until you close this panel.");

		FlatButton save = this.addFooterButton(66, CONTENT_WIDTH - 66, "Save schematic",
				(button, mouse) -> GuiBase.openGui(new GuiSchematicSave(unsaved).setParent(this)));
		save.setEnabled(unsaved != null);
		save.setHoverStrings("Replacements are lost when you close the game, unless you save them.",
				"To overwrite the original file, hold Shift while saving.");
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
		String details = String.format("%s%,d%s  %s", GuiBase.TXT_WHITE, this.counts.get(block), GuiBase.TXT_RST, id(block).replace("minecraft:", ""));

		return new Row(x, y, width, height, block, listIndex, details, 56)
		{
			@Override
			void clicked()
			{
				GuiBase.openGui(new BlockPickerScreen(ReplaceScreen.this, block).setParent(ReplaceScreen.this));
			}

			@Override
			boolean isFaded()
			{
				return HiddenBlocks.get().contains(block);
			}

			@Override
			void drawRightSide(GuiContext ctx, boolean hovered)
			{
				drawBox(ctx, this.x + this.width - 54, this.y + 4, 50, 16, hovered ? ACCENT : BUTTON);
				this.drawCenteredString(ctx, this.x + this.width - 29, this.y + 8, TEXT, "Replace");
			}
		};
	}
}
