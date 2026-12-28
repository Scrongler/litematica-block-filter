package litematicablockfilter;

import java.util.Collection;
import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

import fi.dy.masa.malilib.render.GuiContext;

/** Lists every block in the game, to pick the one that replaces another. */
final class BlockPickerScreen extends PanelScreen
{
	private final ReplaceScreen replaceScreen;
	private final Block from;
	private final List<Block> blocks;

	BlockPickerScreen(ReplaceScreen replaceScreen, Block from)
	{
		this.replaceScreen = replaceScreen;
		this.from = from;
		this.blocks = sortByName(BuiltInRegistries.BLOCK.stream().filter(block -> block != from && block.defaultBlockState().isAir() == false));
	}

	@Override
	public void initGui()
	{
		super.initGui();
		this.addFooterButton(0, CONTENT_WIDTH, "Cancel", (button, mouse) -> this.closeGui(true));
	}

	@Override
	protected void drawTitle(GuiContext ctx, int mouseX, int mouseY, float partialTicks)
	{
		ctx.renderItem(icon(this.from), CONTENT_X + 1, MARGIN + 7);
		String title = this.font.plainSubstrByWidth("Replace " + name(this.from), CONTENT_WIDTH - 24);
		ctx.drawString(this.font, title, CONTENT_X + 23, MARGIN + 11, TEXT, false);
		super.drawTitle(ctx, mouseX, mouseY, partialTicks);
	}

	@Override
	Collection<Block> getBlocks()
	{
		return this.blocks;
	}

	@Override
	String getSummary()
	{
		return "Pick the new block";
	}

	@Override
	Row createRow(int x, int y, int width, int height, Block block, int listIndex)
	{
		return new Row(x, y, width, height, block, listIndex, id(block), 0)
		{
			@Override
			void clicked()
			{
				BlockPickerScreen.this.replaceScreen.replace(BlockPickerScreen.this.from, block);
				BlockPickerScreen.this.closeGui(true);
			}
		};
	}
}
