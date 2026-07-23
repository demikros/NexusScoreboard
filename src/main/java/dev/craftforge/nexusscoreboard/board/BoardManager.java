package dev.craftforge.nexusscoreboard.board;

import dev.craftforge.nexusscoreboard.placeholder.PlaceholderResolver;
import dev.craftforge.nexusscoreboard.util.Text;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Team;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BoardManager {

    private static final int MAX_LINES = 15;
    private static final String ENTRY_PREFIX = "§";

    private final ConcurrentHashMap<UUID, PlayerBoard> playerBoards = new ConcurrentHashMap<>();
    private final PlaceholderResolver placeholderResolver;
    private final AnimationFrames titleFrames;
    private final List<String> configLines;
    private final boolean defaultEnabled;

    private long globalTick = 0;

    public BoardManager(
            final PlaceholderResolver placeholderResolver,
            final AnimationFrames titleFrames,
            final List<String> configLines,
            final boolean defaultEnabled
    ) {
        this.placeholderResolver = placeholderResolver;
        this.titleFrames = titleFrames;
        this.configLines = List.copyOf(configLines);
        this.defaultEnabled = defaultEnabled;
    }

    public void attach(final Player player) {
        if (playerBoards.containsKey(player.getUniqueId())) {
            return;
        }

        final ScoreboardManager manager = Bukkit.getScoreboardManager();
        final Scoreboard scoreboard = manager.getNewScoreboard();

        final Objective objective = scoreboard.registerNewObjective(
                "nexus_sb",
                Criteria.DUMMY,
                Component.empty(),
                RenderType.INTEGER
        );
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        final int lineCount = Math.min(configLines.size(), MAX_LINES);
        final List<String> entryKeys = new ArrayList<>(lineCount);
        final List<Team> lineTeams = new ArrayList<>(lineCount);

        for (int i = 0; i < lineCount; i++) {
            final String entry = ENTRY_PREFIX + (char) ('a' + i) + "§r";
            entryKeys.add(entry);

            final String teamName = "nsb_line_" + i;
            final Team team = scoreboard.registerNewTeam(teamName);
            team.prefix(Component.empty());
            team.suffix(Component.empty());
            team.addEntry(entry);

            final int score = lineCount - i;
            objective.getScore(entry).setScore(score);

            lineTeams.add(team);
        }

        final PlayerBoard board = new PlayerBoard(scoreboard, objective, entryKeys, lineTeams, defaultEnabled);
        playerBoards.put(player.getUniqueId(), board);

        if (defaultEnabled) {
            player.setScoreboard(scoreboard);
        }
    }

    public void detach(final Player player) {
        final PlayerBoard board = playerBoards.remove(player.getUniqueId());
        if (board == null) {
            return;
        }
        final ScoreboardManager manager = Bukkit.getScoreboardManager();
        player.setScoreboard(manager.getMainScoreboard());
    }

    public void toggle(final Player player) {
        final PlayerBoard board = playerBoards.get(player.getUniqueId());
        if (board == null) {
            return;
        }

        final boolean nowEnabled = !board.isEnabled();
        board.setEnabled(nowEnabled);
        board.clearRenderedState();

        if (nowEnabled) {
            player.setScoreboard(board.scoreboard());
        } else {
            final ScoreboardManager manager = Bukkit.getScoreboardManager();
            player.setScoreboard(manager.getMainScoreboard());
        }
    }

    public boolean isEnabled(final Player player) {
        final PlayerBoard board = playerBoards.get(player.getUniqueId());
        return board != null && board.isEnabled();
    }

    public void tickAll() {
        globalTick++;

        final String titleRaw = titleFrames.currentFrame(globalTick);

        for (final var entry : playerBoards.entrySet()) {
            final Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null || !player.isOnline()) {
                continue;
            }

            final PlayerBoard board = entry.getValue();
            if (!board.isEnabled()) {
                continue;
            }

            final String resolvedTitle = placeholderResolver.resolve(player, titleRaw);
            final Component titleComponent = Text.deserialize(resolvedTitle);

            final int lineCount = Math.min(configLines.size(), MAX_LINES);
            final List<Component> resolvedLines = new ArrayList<>(lineCount);
            for (int i = 0; i < lineCount; i++) {
                final String resolved = placeholderResolver.resolve(player, configLines.get(i));
                resolvedLines.add(Text.deserialize(resolved));
            }

            board.render(titleComponent, resolvedLines);
        }
    }

    public void detachAll() {
        for (final UUID uuid : playerBoards.keySet()) {
            final Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                final ScoreboardManager manager = Bukkit.getScoreboardManager();
                player.setScoreboard(manager.getMainScoreboard());
            }
        }
        playerBoards.clear();
    }
}
