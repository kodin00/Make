package dev.kodin.make.client;

import dev.kodin.make.menu.MachineMenu;
import dev.kodin.make.MakeMod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class MachineScreen extends AbstractContainerScreen<MachineMenu> {
	private static final Identifier TEXTURE = MakeMod.id("textures/gui/machine.png");

	public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractBackground(graphics, mouseX, mouseY, delta);
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0, 0,
				imageWidth, imageHeight, 176, 166);

		int energyHeight = menu.capacity() <= 0 ? 0 : 52 * menu.energy() / menu.capacity();
		graphics.fill(leftPos + 16, topPos + 69 - energyHeight, leftPos + 22, topPos + 69, 0xFF42D7E8);
		graphics.outline(leftPos + 15, topPos + 16, 8, 54, 0xFF2B3740);

		int progressWidth = menu.totalProgress() <= 0 ? 0 : 24 * menu.progress() / menu.totalProgress();
		graphics.fill(leftPos + 79, topPos + 34, leftPos + 79 + progressWidth, topPos + 51, 0xFFD4863B);

		if (mouseX >= leftPos + 15 && mouseX < leftPos + 23 && mouseY >= topPos + 16 && mouseY < topPos + 70) {
			graphics.setTooltipForNextFrame(font,
					Component.translatable("tooltip.make.energy", menu.energy(), menu.capacity()), mouseX, mouseY);
		}
	}
}
