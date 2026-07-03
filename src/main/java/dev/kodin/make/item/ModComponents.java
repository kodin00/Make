package dev.kodin.make.item;

import com.mojang.serialization.Codec;
import dev.kodin.make.MakeMod;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;

public final class ModComponents {
	public static final DataComponentType<Long> ENERGY = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			MakeMod.id("energy"),
			DataComponentType.<Long>builder()
					.persistent(Codec.LONG)
					.networkSynchronized(ByteBufCodecs.VAR_LONG)
					.build()
	);

	private ModComponents() {
	}

	public static void initialize() {
	}
}
