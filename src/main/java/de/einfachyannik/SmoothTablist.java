package de.einfachyannik;

import de.einfachyannik.config.SmoothTablistConfig;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SmoothTablist implements ModInitializer {
	public static final String MOD_ID = "smooth-tablist";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("“An error doesn't become a mistake until you refuse to correct it.” - John Lua");
		SmoothTablistConfig.HANDLER.load();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
