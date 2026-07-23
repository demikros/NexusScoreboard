package dev.craftforge.nexusscoreboard.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

public final class Text {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private Text() {}

    public static Component deserialize(final String miniMessageString) {
        return MINI_MESSAGE.deserialize(miniMessageString);
    }

    public static String serialize(final Component component) {
        return MINI_MESSAGE.serialize(component);
    }
}
