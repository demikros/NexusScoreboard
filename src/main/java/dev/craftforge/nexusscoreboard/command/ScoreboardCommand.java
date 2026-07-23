package dev.craftforge.nexusscoreboard.command;

import dev.craftforge.nexusscoreboard.NexusScoreboard;
import dev.craftforge.nexusscoreboard.board.BoardManager;
import dev.craftforge.nexusscoreboard.util.Text;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public final class ScoreboardCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS_USER = List.of("toggle");
    private static final List<String> SUBCOMMANDS_ADMIN = List.of("toggle", "reload");

    private final NexusScoreboard plugin;
    private final BoardManager boardManager;

    public ScoreboardCommand(final NexusScoreboard plugin, final BoardManager boardManager) {
        this.plugin = plugin;
        this.boardManager = boardManager;
    }

    @Override
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
        if (!(sender instanceof final Player player)) {
            sender.sendMessage(Text.deserialize("<red>This command can only be used by players.</red>"));
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(resolveMessage("unknown-subcommand"));
            return true;
        }

        return switch (args[0].toLowerCase()) {
            case "toggle" -> handleToggle(player);
            case "reload" -> handleReload(player);
            default -> {
                player.sendMessage(resolveMessage("unknown-subcommand"));
                yield true;
            }
        };
    }

    private boolean handleToggle(final Player player) {
        if (!player.hasPermission("nexusscoreboard.use")) {
            player.sendMessage(resolveMessage("no-permission"));
            return true;
        }
        boardManager.toggle(player);
        if (boardManager.isEnabled(player)) {
            player.sendMessage(resolveMessage("scoreboard-enabled"));
        } else {
            player.sendMessage(resolveMessage("scoreboard-disabled"));
        }
        return true;
    }

    private boolean handleReload(final Player player) {
        if (!player.hasPermission("nexusscoreboard.admin")) {
            player.sendMessage(resolveMessage("no-permission"));
            return true;
        }
        plugin.performReload();
        player.sendMessage(resolveMessage("reload-success"));
        return true;
    }

    private Component resolveMessage(final String key) {
        final String raw = plugin.getConfig().getString("messages." + key, "<red>Message not found.</red>");
        return Text.deserialize(raw);
    }

    @Override
    public List<String> onTabComplete(final CommandSender sender, final Command command, final String alias, final String[] args) {
        if (args.length == 1) {
            final String partial = args[0].toLowerCase();
            final List<String> available = sender.hasPermission("nexusscoreboard.admin")
                    ? SUBCOMMANDS_ADMIN
                    : SUBCOMMANDS_USER;
            return available.stream()
                    .filter(sub -> sub.startsWith(partial))
                    .toList();
        }
        return List.of();
    }
}
