package com.fabien_gigante;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.jetbrains.annotations.Nullable;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.DyeColor;

public class DecoratedShulkerBoxesModClient implements ClientModInitializer {
	public static final String MOD_ID = "decorated-shulker-boxes";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final int DEFAULT_COLOR = 0x976797;
	public static @Nullable DyeColor lastUsedShulkerBoxColor = null;

	public static int getColor(AbstractContainerMenu menu) {
		DyeColor dye = null;
		if (menu.getType() == MenuType.SHULKER_BOX) // Mod not present on server, use fallback
			dye = lastUsedShulkerBoxColor;
		else if (menu instanceof Dyeable dyed) dye = dyed.getColor();
		return ARGB.opaque(dye == null ? DEFAULT_COLOR : CommonColors.TEXTURE_TINT_COLORS.pick(dye));
	}

	public static boolean isDarkColor(int color) {
		return ARGB.blue(ARGB.greyscale(color)) < 160;
	}

	// Client-side mod entry point
	@Override
	public void onInitializeClient() {
		LOGGER.info("Decorated Shulker Boxes - Mod starting (client)...");
		for (MenuType<ShulkerBoxMenu> type : DecoratedShulkerBoxesMod.MENU_TYPES.values()) {
			Identifier id = BuiltInRegistries.MENU.getKey(type);
			// The registry rejects the same screen constructor instance under several keys: create a fresh one per menu
			if (id != null && !BuiltInClientRegistries.MENU_SCREEN.containsKey(id))
				Registry.register(BuiltInClientRegistries.MENU_SCREEN, id, new MenuScreens.ScreenConstructor<ShulkerBoxMenu, ShulkerBoxScreen>() {
					@Override
					public ShulkerBoxScreen create(ShulkerBoxMenu menu, Inventory inventory, Component title) {
						return new ShulkerBoxScreen(menu, inventory, title);
					}
				});
		}
	}
}
