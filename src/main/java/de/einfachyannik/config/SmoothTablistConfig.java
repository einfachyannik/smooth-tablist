package de.einfachyannik.config;

import de.einfachyannik.SmoothTablist;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.autogen.AutoGen;
import dev.isxander.yacl3.config.v2.api.autogen.Boolean;
import dev.isxander.yacl3.config.v2.api.autogen.EnumCycler;
import dev.isxander.yacl3.config.v2.api.autogen.IntSlider;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;

import java.nio.file.Path;

public class SmoothTablistConfig {

    public static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("config");

    public static final ConfigClassHandler<SmoothTablistConfig> HANDLER = ConfigClassHandler.<SmoothTablistConfig>createBuilder(SmoothTablistConfig.class)
            .id(SmoothTablist.id("config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(CONFIG_PATH)
                    .build()
            )
            .build();

    @SerialEntry
    @AutoGen(category = "settings", group = "general")
    @Boolean(colored = true)
    public boolean enableSmoothTablist = true;

    @SerialEntry()
    @AutoGen(category = "settings", group = "animation")
    @EnumCycler
    public Easing easing = Easing.CUBIC;


    @SerialEntry()
    @AutoGen(category = "settings", group = "animation")
    @IntSlider(min = 50, max = 1000, step = 10, format = "%d ms")
    public int inMillis = 300;

    @SerialEntry()
    @AutoGen(category = "settings", group = "animation")
    @IntSlider(min = 50, max = 1000, step = 10, format = "%d ms")
    public int outMillis = 300;

    public static Screen createScreen(Screen parent) {
        return HANDLER.generateGui().generateScreen(parent);
    }
}
