package dev.kodin.make.client;

import dev.kodin.make.block.entity.BlockDrillBlockEntity;
import dev.kodin.make.menu.BlockDrillMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class BlockDrillScreen extends AbstractContainerScreen<BlockDrillMenu> {
	public BlockDrillScreen(BlockDrillMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 194, 178);
		inventoryLabelY = 84;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractBackground(graphics, mouseX, mouseY, delta);
		graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF3A4246);
		graphics.outline(leftPos, topPos, imageWidth, imageHeight, 0xFFB85B33);
		graphics.fill(leftPos + 7, topPos + 7, leftPos + 187, topPos + 15, 0xFF192F33);
		int width = menu.capacity() == 0 ? 0 : 180 * menu.energy() / menu.capacity();
		graphics.fill(leftPos + 7, topPos + 7, leftPos + 7 + width, topPos + 15, 0xFF37D3E2);
		graphics.outline(leftPos + 6, topPos + 6, 182, 10, 0xFFE58B52);

		int progress = 160 * menu.progress() / BlockDrillBlockEntity.TICKS_PER_BLOCK;
		graphics.fill(leftPos + 17, topPos + 77, leftPos + 17 + progress, topPos + 81, 0xFFE58B52);

		if (mouseX >= leftPos + 6 && mouseX < leftPos + 188 && mouseY >= topPos + 6 && mouseY < topPos + 16) {
			graphics.setTooltipForNextFrame(font,
					Component.translatable("tooltip.make.energy", menu.energy(), menu.capacity()), mouseX, mouseY);
		}
	}
}
