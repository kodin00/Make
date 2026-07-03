import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reproducibly generates Make's tiny pixel textures. The palette follows the
 * generated icon direction: warm copper/wood, dark iron, and cyan energy.
 */
public final class TextureGenerator {
	private static final Path BLOCKS = Path.of("src/main/resources/assets/make/textures/block");
	private static final Path ITEMS = Path.of("src/main/resources/assets/make/textures/item");
	private static final Path GUI = Path.of("src/main/resources/assets/make/textures/gui");
	private static final Color IRON = new Color(58, 66, 70);
	private static final Color IRON_LIGHT = new Color(112, 120, 120);
	private static final Color COPPER = new Color(184, 91, 51);
	private static final Color COPPER_LIGHT = new Color(229, 139, 82);
	private static final Color WOOD = new Color(105, 62, 31);
	private static final Color WOOD_LIGHT = new Color(167, 105, 48);
	private static final Color CYAN = new Color(55, 211, 226);
	private static final Color CYAN_LIGHT = new Color(167, 255, 249);

	public static void main(String[] args) throws Exception {
		Files.createDirectories(BLOCKS);
		Files.createDirectories(ITEMS);
		Files.createDirectories(GUI);
		write("water_wheel_generator", waterWheel(false));
		write("water_wheel_generator_active", activeWheel());
		write("energy_cable", cable());
		write("energy_cable_powered", poweredCable());
		write("battery", battery());
		write("electric_furnace", furnace());
		write("crusher", crusher());
		write("block_drill", blockDrill(false));
		write("block_drill_active", activeBlockDrill());
		write("drill_shaft", drillShaft(false));
		write("drill_head", drillShaft(true));
		ImageIO.write(drill(), "PNG", ITEMS.resolve("powered_drill.png").toFile());
		ImageIO.write(machineGui(), "PNG", GUI.resolve("machine.png").toFile());
	}

	private static BufferedImage base(Color fill) {
		BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setColor(fill);
		g.fillRect(0, 0, 16, 16);
		g.setColor(IRON);
		g.fillRect(0, 0, 16, 2);
		g.fillRect(0, 14, 16, 2);
		g.fillRect(0, 0, 2, 16);
		g.fillRect(14, 0, 2, 16);
		g.setColor(IRON_LIGHT);
		g.fillRect(2, 2, 12, 1);
		g.fillRect(2, 2, 1, 12);
		g.dispose();
		return image;
	}

	private static BufferedImage waterWheel(boolean active) {
		BufferedImage image = base(WOOD);
		Graphics2D g = image.createGraphics();
		g.setColor(WOOD_LIGHT);
		for (int i = 3; i < 14; i += 3) g.fillRect(i, 3, 1, 10);
		g.setColor(COPPER);
		g.fillRect(3, 7, 10, 2);
		g.fillRect(7, 3, 2, 10);
		g.fillRect(4, 4, 2, 2);
		g.fillRect(10, 4, 2, 2);
		g.fillRect(4, 10, 2, 2);
		g.fillRect(10, 10, 2, 2);
		g.setColor(COPPER_LIGHT);
		g.fillRect(7, 7, 2, 2);
		if (active) {
			g.setColor(CYAN);
			g.fillRect(3, 12, 10, 1);
			g.setColor(CYAN_LIGHT);
			g.fillRect(6, 12, 4, 1);
		}
		g.dispose();
		return image;
	}

	private static BufferedImage activeWheel() {
		BufferedImage strip = new BufferedImage(16, 64, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = strip.createGraphics();
		for (int frame = 0; frame < 4; frame++) {
			BufferedImage wheel = waterWheel(true);
			Graphics2D wg = wheel.createGraphics();
			wg.setColor(frame % 2 == 0 ? CYAN : CYAN_LIGHT);
			wg.fillRect(3 + frame * 2, 12, 3, 1);
			wg.dispose();
			g.drawImage(wheel, 0, frame * 16, null);
		}
		g.dispose();
		return strip;
	}

	private static BufferedImage cable() {
		BufferedImage image = base(IRON);
		Graphics2D g = image.createGraphics();
		g.setColor(COPPER);
		g.fillRect(3, 3, 10, 10);
		g.setColor(new Color(25, 47, 51));
		g.fillRect(5, 5, 6, 6);
		g.setColor(CYAN);
		g.fillRect(7, 4, 2, 8);
		g.fillRect(4, 7, 8, 2);
		g.setColor(CYAN_LIGHT);
		g.fillRect(7, 7, 2, 2);
		g.dispose();
		return image;
	}

	private static BufferedImage poweredCable() {
		BufferedImage strip = new BufferedImage(16, 64, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = strip.createGraphics();
		for (int frame = 0; frame < 4; frame++) {
			BufferedImage image = cable();
			Graphics2D frameGraphics = image.createGraphics();
			frameGraphics.setColor(frame % 2 == 0 ? CYAN_LIGHT : CYAN);
			frameGraphics.fillRect(3 + frame * 3, 7, 3, 2);
			frameGraphics.fillRect(7, 3 + frame * 3, 2, 3);
			frameGraphics.dispose();
			g.drawImage(image, 0, frame * 16, null);
		}
		g.dispose();
		return strip;
	}

	private static BufferedImage battery() {
		BufferedImage image = base(new Color(38, 45, 49));
		Graphics2D g = image.createGraphics();
		g.setColor(COPPER);
		g.fillRect(2, 2, 3, 3);
		g.fillRect(11, 2, 3, 3);
		g.fillRect(2, 11, 3, 3);
		g.fillRect(11, 11, 3, 3);
		g.setColor(new Color(22, 75, 81));
		g.fillRect(5, 4, 6, 9);
		g.setColor(CYAN);
		g.fillRect(6, 6, 4, 6);
		g.setColor(CYAN_LIGHT);
		g.fillRect(7, 6, 2, 5);
		g.dispose();
		return image;
	}

	private static BufferedImage furnace() {
		BufferedImage image = base(new Color(77, 81, 80));
		Graphics2D g = image.createGraphics();
		g.setColor(COPPER);
		g.fillRect(3, 3, 10, 2);
		g.fillRect(3, 11, 10, 2);
		g.setColor(new Color(25, 31, 33));
		g.fillRect(4, 6, 8, 4);
		g.setColor(CYAN);
		g.fillRect(5, 9, 6, 1);
		g.setColor(CYAN_LIGHT);
		g.fillRect(7, 8, 2, 1);
		g.dispose();
		return image;
	}

	private static BufferedImage crusher() {
		BufferedImage image = base(new Color(70, 73, 72));
		Graphics2D g = image.createGraphics();
		g.setColor(COPPER);
		g.fillRect(3, 3, 10, 2);
		g.setColor(new Color(27, 31, 31));
		g.fillRect(3, 6, 10, 5);
		g.setColor(IRON_LIGHT);
		for (int x = 4; x < 12; x += 2) {
			g.fillRect(x, 6, 1, 3);
			g.fillRect(x + 1, 9, 1, 2);
		}
		g.setColor(CYAN);
		g.fillRect(4, 12, 8, 1);
		g.dispose();
		return image;
	}

	private static BufferedImage blockDrill(boolean active) {
		BufferedImage image = base(new Color(48, 53, 55));
		Graphics2D g = image.createGraphics();
		g.setColor(COPPER);
		g.fillRect(3, 3, 10, 3);
		g.fillRect(3, 10, 10, 3);
		g.setColor(IRON_LIGHT);
		g.fillRect(5, 6, 6, 4);
		g.setColor(WOOD);
		g.fillRect(7, 6, 2, 4);
		if (active) {
			g.setColor(CYAN);
			g.fillRect(4, 13, 8, 1);
			g.setColor(CYAN_LIGHT);
			g.fillRect(6, 13, 4, 1);
		}
		g.dispose();
		return image;
	}

	private static BufferedImage activeBlockDrill() {
		BufferedImage strip = new BufferedImage(16, 64, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = strip.createGraphics();
		for (int frame = 0; frame < 4; frame++) {
			BufferedImage image = blockDrill(true);
			Graphics2D frameGraphics = image.createGraphics();
			frameGraphics.setColor(frame % 2 == 0 ? COPPER_LIGHT : CYAN_LIGHT);
			frameGraphics.fillRect(4 + frame * 2, 13, 3, 1);
			frameGraphics.dispose();
			g.drawImage(image, 0, frame * 16, null);
		}
		g.dispose();
		return strip;
	}

	private static BufferedImage drillShaft(boolean head) {
		BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setColor(IRON);
		g.fillRect(0, 0, 16, 16);
		g.setColor(COPPER);
		for (int y = 0; y < 16; y += 4) {
			g.fillRect(2, y, 12, 2);
		}
		g.setColor(COPPER_LIGHT);
		g.fillRect(6, 0, 4, 16);
		if (head) {
			g.setColor(IRON_LIGHT);
			g.fillRect(2, 10, 12, 4);
			g.setColor(CYAN);
			g.fillRect(5, 11, 6, 2);
		}
		g.dispose();
		return image;
	}

	private static BufferedImage drill() {
		BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setColor(IRON);
		g.fillRect(7, 1, 3, 3);
		g.setColor(IRON_LIGHT);
		g.fillRect(6, 3, 5, 3);
		g.setColor(COPPER);
		g.fillRect(5, 5, 7, 4);
		g.setColor(CYAN);
		g.fillRect(7, 6, 3, 2);
		g.setColor(WOOD);
		g.fillRect(7, 9, 3, 5);
		g.setColor(COPPER_LIGHT);
		g.fillRect(6, 13, 5, 2);
		g.dispose();
		return image;
	}

	private static BufferedImage machineGui() {
		BufferedImage image = new BufferedImage(176, 166, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setColor(new Color(34, 39, 41));
		g.fillRect(0, 0, 176, 166);
		g.setColor(IRON);
		g.fillRect(3, 3, 170, 160);
		g.setColor(new Color(143, 103, 68));
		g.fillRect(6, 6, 164, 154);
		g.setColor(new Color(211, 180, 135));
		g.fillRect(8, 8, 160, 150);
		g.setColor(new Color(75, 61, 51));
		g.drawRect(7, 7, 161, 151);

		drawSlot(g, 55, 34);
		drawSlot(g, 115, 34);
		g.setColor(COPPER);
		g.fillRect(79, 34, 24, 17);
		g.setColor(new Color(53, 34, 26));
		g.fillRect(81, 36, 20, 13);

		g.setColor(new Color(31, 43, 46));
		g.fillRect(15, 15, 8, 55);
		g.setColor(COPPER);
		g.drawRect(14, 14, 9, 56);

		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				drawSlot(g, 7 + column * 18, 83 + row * 18);
			}
		}
		for (int column = 0; column < 9; column++) {
			drawSlot(g, 7 + column * 18, 141);
		}
		g.dispose();
		return image;
	}

	private static void drawSlot(Graphics2D g, int x, int y) {
		g.setColor(new Color(72, 57, 46));
		g.fillRect(x, y, 18, 18);
		g.setColor(new Color(238, 208, 162));
		g.fillRect(x + 1, y + 1, 16, 1);
		g.fillRect(x + 1, y + 1, 1, 16);
		g.setColor(new Color(117, 89, 65));
		g.fillRect(x + 1, y + 16, 16, 1);
		g.fillRect(x + 16, y + 1, 1, 16);
		g.setColor(new Color(50, 44, 40));
		g.fillRect(x + 2, y + 2, 14, 14);
	}

	private static void write(String name, BufferedImage image) throws Exception {
		ImageIO.write(image, "PNG", BLOCKS.resolve(name + ".png").toFile());
	}
}
