package dev.craftforge.nexusscoreboard.board;

import net.kyori.adventure.text.Component;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.ArrayList;
import java.util.List;

public final class PlayerBoard {

    private static final int MAX_LINES = 15;

    private final Scoreboard scoreboard;
    private final Objective objective;
    private final List<String> entryKeys;
    private final List<Team> lineTeams;
    private final List<Component> lastRenderedLines;
    private Component lastRenderedTitle;
    private boolean enabled;

    public PlayerBoard(
            final Scoreboard scoreboard,
            final Objective objective,
            final List<String> entryKeys,
            final List<Team> lineTeams,
            final boolean enabled
    ) {
        this.scoreboard = scoreboard;
        this.objective = objective;
        this.entryKeys = List.copyOf(entryKeys);
        this.lineTeams = new ArrayList<>(lineTeams);
        this.lastRenderedLines = new ArrayList<>();
        this.lastRenderedTitle = Component.empty();
        this.enabled = enabled;
    }

    public void render(final Component title, final List<Component> lines) {
        if (!enabled) {
            return;
        }

        if (!title.equals(lastRenderedTitle)) {
            objective.displayName(title);
            lastRenderedTitle = title;
        }

        final int lineCount = Math.min(lines.size(), Math.min(entryKeys.size(), MAX_LINES));

        for (int i = 0; i < lineCount; i++) {
            final Component line = lines.get(i);
            if (i >= lastRenderedLines.size()) {
                lastRenderedLines.add(null);
            }
            if (!line.equals(lastRenderedLines.get(i))) {
                lineTeams.get(i).prefix(line);
                lastRenderedLines.set(i, line);
            }
        }
    }

    public void clearRenderedState() {
        lastRenderedLines.clear();
        lastRenderedTitle = Component.empty();
    }

    public Scoreboard scoreboard() {
        return scoreboard;
    }

    public Objective objective() {
        return objective;
    }

    public List<String> entryKeys() {
        return entryKeys;
    }

    public List<Team> lineTeams() {
        return lineTeams;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(final boolean enabled) {
        this.enabled = enabled;
    }
}
