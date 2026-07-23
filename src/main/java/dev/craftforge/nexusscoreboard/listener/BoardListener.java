package dev.craftforge.nexusscoreboard.listener;

import dev.craftforge.nexusscoreboard.board.BoardManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class BoardListener implements Listener {

    private final BoardManager boardManager;

    public BoardListener(final BoardManager boardManager) {
        this.boardManager = boardManager;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(final PlayerJoinEvent event) {
        boardManager.attach(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(final PlayerQuitEvent event) {
        boardManager.detach(event.getPlayer());
    }
}
