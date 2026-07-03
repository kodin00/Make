package dev.kodin.make.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

public final class PoweredDrillItem extends Item {
	public static final long CAPACITY = 20_000;
	public static final long ENERGY_PER_BLOCK = 50;
	private static final ThreadLocal<Boolean> MINING_AREA = ThreadLocal.withInitial(() -> false);

	public PoweredDrillItem(Properties properties) {
		super(properties);
	}

	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		return energy(stack) >= ENERGY_PER_BLOCK ? super.getDestroySpeed(stack, state) : 0.2F;
	}

	@Override
	public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
		return energy(stack) >= ENERGY_PER_BLOCK && super.isCorrectToolForDrops(stack, state);
	}

	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
		if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0.0F) {
			ModItems.drillEnergy(stack).extract(ENERGY_PER_BLOCK, false);
			if (miner instanceof ServerPlayer player && !MINING_AREA.get()) {
				mineThreeByThree(stack, level, pos, player);
			}
		}
		return true;
	}

	private static void mineThreeByThree(ItemStack stack, Level level, BlockPos center, ServerPlayer player) {
		MINING_AREA.set(true);
		try {
			Vec3 look = player.getLookAngle();
			for (int first = -1; first <= 1; first++) {
				for (int second = -1; second <= 1; second++) {
					if (first == 0 && second == 0) {
						continue;
					}
					BlockPos target;
					if (Math.abs(look.y) > Math.max(Math.abs(look.x), Math.abs(look.z))) {
						target = center.offset(first, 0, second);
					} else if (Math.abs(look.x) > Math.abs(look.z)) {
						target = center.offset(0, second, first);
					} else {
						target = center.offset(first, second, 0);
					}
					if (energy(stack) < ENERGY_PER_BLOCK) {
						return;
					}
					BlockState targetState = level.getBlockState(target);
					if (!targetState.isAir()
							&& targetState.getDestroySpeed(level, target) >= 0
							&& level.getBlockEntity(target) == null) {
						player.gameMode.destroyBlock(target);
					}
				}
			}
		} finally {
			MINING_AREA.set(false);
		}
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return energy(stack) < CAPACITY;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.round(13.0F * energy(stack) / CAPACITY);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return 0x4BD7E8;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> text, TooltipFlag flag) {
		text.accept(Component.translatable("tooltip.make.energy", energy(stack), CAPACITY).withStyle(ChatFormatting.AQUA));
		text.accept(Component.translatable("tooltip.make.drill").withStyle(ChatFormatting.GRAY));
	}

	private static long energy(ItemStack stack) {
		return stack.getOrDefault(ModComponents.ENERGY, 0L);
	}
}
