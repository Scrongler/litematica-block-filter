package litematicablockfilter;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.Stream;

import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiListBase;
import fi.dy.masa.malilib.gui.LeftRight;
import fi.dy.masa.malilib.gui.MaLiLibIcons;
import fi.dy.masa.malilib.gui.button.ButtonBase;
import fi.dy.masa.malilib.gui.button.IButtonActionListener;
import fi.dy.masa.malilib.gui.widgets.WidgetListBase;
import fi.dy.masa.malilib.gui.widgets.WidgetListEntryBase;
import fi.dy.masa.malilib.gui.widgets.WidgetSearchBar;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.input.ScanCodes;

import fi.dy.masa.litematica.materials.MaterialCache;

/** A searchable list of blocks in a panel on the left side, so that the schematic stays visible next to it. */
abstract class PanelScreen extends GuiListBase<Block, PanelScreen.Row, PanelScreen.BlockList>
{
	static final int MARGIN = 8;
	static final int PANEL_WIDTH = 240;
	static final int CONTENT_X = MARGIN + 8;
	static final int CONTENT_WIDTH = PANEL_WIDTH - 16;
	private static final int LIST_Y = 48;
	private static final int FOOTER_HEIGHT = 32;

	private static final int BORDER = 0xFF343B49;
	static final int PANEL = 0xFF14171D;
	private static final int FIELD = 0xFF0C0E12;
	static final int BUTTON = 0xFF252B36;
	static final int BUTTON_HOVER = 0xFF343C4B;
	private static final int ROW_HOVER = 0xFF222833;
	static final int ACCENT = 0xFF3FB68B;
	static final int SWITCH_OFF = 0xFF454C5A;
	static final int TEXT = 0xFFF0F2F5;
	static final int TEXT_DIM = 0xFF8A93A3;
	private static final int TEXT_OFF = 0xFF6B7382;

	PanelScreen()
	{
		super(CONTENT_X - 2, LIST_Y);
	}

	/** The blocks to list, in order. */
	abstract Collection<Block> getBlocks();

	/** The line of text above the search field. */
	abstract String getSummary();

	abstract Row createRow(int x, int y, int width, int height, Block block, int listIndex);

	static String name(Block block)
	{
		return block.getName().getString();
	}

	static String id(Block block)
	{
		return BuiltInRegistries.BLOCK.getKey(block).toString();
	}

	static ItemStack icon(Block block)
	{
		return MaterialCache.getInstance().getRequiredBuildItemForState(block.defaultBlockState());
	}

	static List<Block> sortByName(Stream<Block> blocks)
	{
		return blocks.sorted(Comparator.comparing(PanelScreen::name)).toList();
	}

	void addTabs(SchematicBlocks blocks)
	{
		int width = CONTENT_WIDTH / 2 - 2;
		boolean replace = this instanceof ReplaceScreen;
		this.addTab(CONTENT_X, width, "Filter", replace == false, () -> new BlockFilterScreen(blocks));
		this.addTab(CONTENT_X + width + 4, width, "Replace", replace, () -> new ReplaceScreen(blocks));
	}

	private void addTab(int x, int width, String text, boolean active, Supplier<PanelScreen> screen)
	{
		this.addButton(new FlatButton(x, MARGIN + 6, width, text, active), (button, mouse) -> {
			if (active == false)
			{
				GuiBase.openGui(screen.get());
			}
		});
	}

	FlatButton addFooterButton(int x, int width, String text, IButtonActionListener listener)
	{
		return this.addButton(new FlatButton(CONTENT_X + x, this.getScreenHeight() - MARGIN - 25, width, text, false), listener);
	}

	@Override
	protected BlockList createListWidget(int listX, int listY)
	{
		return new BlockList(listX, listY, this.getBrowserWidth(), this.getBrowserHeight());
	}

	@Override
	protected int getBrowserWidth()
	{
		return PANEL_WIDTH - 10;
	}

	@Override
	protected int getBrowserHeight()
	{
		return this.getScreenHeight() - LIST_Y - MARGIN - FOOTER_HEIGHT;
	}

	@Override
	protected void drawScreenBackground(GuiContext ctx, int mouseX, int mouseY)
	{
		int height = this.getScreenHeight() - 2 * MARGIN;
		drawBox(ctx, MARGIN - 1, MARGIN - 1, PANEL_WIDTH + 2, height + 2, BORDER);
		drawBox(ctx, MARGIN, MARGIN, PANEL_WIDTH, height, PANEL);
	}

	@Override
	protected void drawTitle(GuiContext ctx, int mouseX, int mouseY, float partialTicks)
	{
		ctx.drawString(this.font, this.getSummary(), CONTENT_X + 1, LIST_Y - 12, TEXT_DIM, false);
	}

	/** A filled rectangle with the corner pixels cut off. */
	static void drawBox(GuiContext ctx, int x, int y, int width, int height, int color)
	{
		RenderUtils.drawRect(ctx, x + 1, y, width - 2, height, color);
		RenderUtils.drawRect(ctx, x, y + 1, 1, height - 2, color);
		RenderUtils.drawRect(ctx, x + width - 1, y + 1, 1, height - 2, color);
	}

	static final class FlatButton extends ButtonBase
	{
		private final boolean active;

		/** @param active marks the button as the current tab */
		private FlatButton(int x, int y, int width, String text, boolean active)
		{
			super(x, y, width, 18, text);
			this.active = active;
		}

		@Override
		public void render(GuiContext ctx, int mouseX, int mouseY, boolean selected)
		{
			this.hovered = this.isMouseOver(mouseX, mouseY);
			drawBox(ctx, this.x, this.y, this.width, this.height, this.hovered || this.active ? BUTTON_HOVER : BUTTON);

			if (this.active)
			{
				RenderUtils.drawRect(ctx, this.x + 1, this.y + this.height - 2, this.width - 2, 2, ACCENT);
			}

			String text = this.textRenderer.plainSubstrByWidth(this.displayString, this.width - 6);
			this.drawCenteredString(ctx, this.x + this.width / 2, this.y + 5, this.enabled ? TEXT : TEXT_OFF, text);
		}

		@Override
		public boolean onMouseScrolledImpl(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
		{
			return false; // By default scrolling over a button clicks it
		}
	}

	/** Always open, unlike MaLiLib's own, which starts as just an icon. */
	private static final class SearchField extends WidgetSearchBar
	{
		private SearchField(int x, int y, int width)
		{
			super(x, y, width, 18, 0, MaLiLibIcons.SEARCH, LeftRight.LEFT);
			this.iconSearch.setPosition(x + 4, y + 3);
			this.searchBox.setX(x + 21);
			this.searchBox.setY(y + 5);
			this.searchBox.setBordered(false);
			this.setSearchOpen(true);
		}

		@Override
		protected boolean onMouseClickedImpl(MouseButtonEvent click, boolean doubleClick)
		{
			if (this.isMouseOver((int) click.x(), (int) click.y()) == false)
			{
				return false;
			}

			this.searchBox.mouseClicked(click, doubleClick);
			this.searchBox.setFocused(true);
			return true;
		}

		@Override
		protected boolean onKeyTypedImpl(KeyEvent input)
		{
			// Escape closes the screen instead of just the search
			return input.key() != ScanCodes.SCAN_ESCAPE && this.searchBox.keyPressed(input);
		}

		@Override
		protected boolean onCharTypedImpl(CharacterEvent input)
		{
			this.searchBox.setFocused(true);
			return super.onCharTypedImpl(input);
		}

		@Override
		public void render(GuiContext ctx, int mouseX, int mouseY, boolean selected)
		{
			drawBox(ctx, this.x, this.y, this.width, this.height, FIELD);

			if (this.searchBox.getValue().isEmpty())
			{
				this.drawString(ctx, this.x + 28, this.y + 5, TEXT_OFF, "Search blocks");
			}

			super.render(ctx, mouseX, mouseY, selected);
		}
	}

	final class BlockList extends WidgetListBase<Block, Row>
	{
		private BlockList(int x, int y, int width, int height)
		{
			super(x, y, width, height, null);
			this.browserEntryHeight = 24;
			this.widgetSearchBar = new SearchField(x + 2, y, width - 6);
			this.browserEntriesOffsetY = 18;
		}

		@Override
		protected Collection<Block> getAllEntries()
		{
			return PanelScreen.this.getBlocks();
		}

		@Override
		protected List<String> getEntryStringsForFilter(Block block)
		{
			return List.of(name(block).toLowerCase(Locale.ROOT), id(block));
		}

		@Override
		protected Row createListEntryWidget(int x, int y, int listIndex, boolean isOdd, Block block)
		{
			return PanelScreen.this.createRow(x, y, this.browserEntryWidth + 4, this.browserEntryHeight, block, listIndex);
		}

		@Override
		protected boolean onMouseClickedSearchBar(MouseButtonEvent click, boolean doubleClick)
		{
			String before = this.getFilterText();
			boolean handled = super.onMouseClickedSearchBar(click, doubleClick);

			if (before.equals(this.getFilterText()) == false) // Cleared by a right click
			{
				this.refreshBrowserEntries();
			}

			return handled;
		}

		@Override
		public void drawContents(GuiContext ctx, int mouseX, int mouseY, float partialTicks)
		{
			super.drawContents(ctx, mouseX, mouseY, partialTicks);
			this.drawScrollBar(ctx);

			if (this.listContents.isEmpty())
			{
				String text = this.hasFilter() ? "No matching blocks" : "No schematic is placed";
				ctx.drawString(this.font, text, this.posX + (this.browserWidth - this.font.width(text)) / 2, this.posY + 50, TEXT_DIM, false);
			}
		}

		/** Paints over MaLiLib's plain white scroll bar, which has no style options but still handles the dragging. */
		private void drawScrollBar(GuiContext ctx)
		{
			int x = this.posX + this.browserWidth - 9;
			int y = this.browserEntriesStartY + this.browserEntriesOffsetY;
			int height = this.browserHeight - this.browserEntriesOffsetY - 8;
			RenderUtils.drawRect(ctx, x, y, 8, height, PANEL);

			if (this.scrollBar.getMaxValue() > 0)
			{
				int barHeight = Math.max((height - 2) * (height - 2) / (this.listContents.size() * this.browserEntryHeight), 8);
				int barY = y + 1 + this.scrollBar.getValue() * (height - 2 - barHeight) / this.scrollBar.getMaxValue();
				drawBox(ctx, x + 3, barY, 4, barHeight, this.scrollBar.wasMouseOver() ? TEXT_DIM : SWITCH_OFF);
			}
		}
	}

	/** A block with its icon, name and a line of details. Clicking anywhere on it triggers its action. */
	abstract static class Row extends WidgetListEntryBase<Block>
	{
		private final ItemStack icon;
		private final String name;
		private final String details;

		/** @param reserved the width to keep free on the right side */
		Row(int x, int y, int width, int height, Block block, int listIndex, String details, int reserved)
		{
			super(x, y, width, height, block, listIndex);
			this.icon = icon(block);
			this.name = this.textRenderer.plainSubstrByWidth(name(block), width - 30 - reserved);
			this.details = this.textRenderer.plainSubstrByWidth(details, width - 30 - reserved);
		}

		abstract void clicked();

		boolean isFaded()
		{
			return false;
		}

		void drawRightSide(GuiContext ctx, boolean hovered)
		{
		}

		@Override
		protected boolean onMouseClickedImpl(MouseButtonEvent click, boolean doubleClick)
		{
			if (click.input() != ScanCodes.OFFSET_MOUSE_LEFT)
			{
				return false;
			}

			this.mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
			this.clicked();
			return true;
		}

		@Override
		public void render(GuiContext ctx, int mouseX, int mouseY, boolean selected)
		{
			boolean hovered = this.isMouseOver(mouseX, mouseY);
			boolean faded = this.isFaded();
			int background = hovered ? ROW_HOVER : PANEL;

			if (hovered)
			{
				drawBox(ctx, this.x, this.y, this.width, this.height, background);
			}

			ctx.renderItem(this.icon, this.x + 5, this.y + 4);

			if (faded)
			{
				RenderUtils.drawRect(ctx, this.x + 5, this.y + 4, 16, 16, background & 0xB0FFFFFF);
			}

			this.drawString(ctx, this.x + 27, this.y + 3, faded ? TEXT_OFF : TEXT, this.name);
			this.drawString(ctx, this.x + 27, this.y + 13, faded ? SWITCH_OFF : TEXT_DIM, this.details);
			this.drawRightSide(ctx, hovered);
		}
	}
}
