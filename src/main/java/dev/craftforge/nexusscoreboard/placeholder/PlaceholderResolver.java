package dev.craftforge.nexusscoreboard.placeholder;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class PlaceholderResolver {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final boolean placeholderApiPresent;

    public PlaceholderResolver(final boolean placeholderApiPresent) {
        this.placeholderApiPresent = placeholderApiPresent;
    }

    public String resolve(final Player player, final String raw) {
        String result = applyInternalPlaceholders(player, raw);
        if (placeholderApiPresent) {
            result = PlaceholderAPI.setPlaceholders(player, result);
        }
        return result;
    }

    private String applyInternalPlaceholders(final Player player, final String input) {
        final double tps = Math.min(20.0, Bukkit.getServer().getTPS()[0]);
        final String tpsFormatted = String.format("%.1f", tps);
        final String date = LocalDate.now().format(DATE_FORMATTER);
        final String time = LocalTime.now().format(TIME_FORMATTER);

        return input
                .replace("%player%", player.getName())
                .replace("%displayname%", player.getDisplayName())
                .replace("%world%", player.getWorld().getName())
                .replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("%max_players%", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("%ping%", String.valueOf(player.getPing()))
                .replace("%tps%", tpsFormatted)
                .replace("%date%", date)
                .replace("%time%", time);
    }
}
