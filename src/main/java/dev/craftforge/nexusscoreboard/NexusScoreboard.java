package dev.craftforge.nexusscoreboard;

import dev.craftforge.nexusscoreboard.board.AnimationFrames;
import dev.craftforge.nexusscoreboard.board.BoardManager;
import dev.craftforge.nexusscoreboard.command.ScoreboardCommand;
import dev.craftforge.nexusscoreboard.listener.BoardListener;
import dev.craftforge.nexusscoreboard.placeholder.PlaceholderResolver;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;

public final class NexusScoreboard extends JavaPlugin {

    private BoardManager boardManager;
    private BukkitTask renderTask;
    private boolean placeholderApiPresent;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        placeholderApiPresent = Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null;
        initializePlugin();
    }

    @Override
    public void onDisable() {
        cancelRenderTask();
        if (boardManager != null) {
            boardManager.detachAll();
        }
    }

    public void performReload() {
        cancelRenderTask();
        if (boardManager != null) {
            boardManager.detachAll();
        }
        reloadConfig();
        initializePlugin();
    }

    private void initializePlugin() {
        final List<String> titleFrames = getConfig().getStringList("title");
        final int titleAnimationSpeed = getConfig().getInt("title-animation-speed", 2);
        final List<String> lines = getConfig().getStringList("lines");
        final boolean defaultEnabled = getConfig().getBoolean("default-enabled", true);
        final int updateIntervalTicks = getConfig().getInt("update-interval-ticks", 10);

        final PlaceholderResolver resolver = new PlaceholderResolver(placeholderApiPresent);
        final AnimationFrames animationFrames = new AnimationFrames(titleFrames, titleAnimationSpeed);

        boardManager = new BoardManager(resolver, animationFrames, lines, defaultEnabled);

        final BoardListener boardListener = new BoardListener(boardManager);
        Bukkit.getPluginManager().registerEvents(boardListener, this);

        final ScoreboardCommand scoreboardCommand = new ScoreboardCommand(this, boardManager);
        final var nsbCommand = getCommand("nsb");
        if (nsbCommand != null) {
            nsbCommand.setExecutor(scoreboardCommand);
            nsbCommand.setTabCompleter(scoreboardCommand);
        }

        for (final var player : Bukkit.getOnlinePlayers()) {
            boardManager.attach(player);
        }

        renderTask = Bukkit.getScheduler().runTaskTimer(this, boardManager::tickAll, 0L, updateIntervalTicks);
    }

    private void cancelRenderTask() {
        if (renderTask != null && !renderTask.isCancelled()) {
            renderTask.cancel();
            renderTask = null;
        }
    }
}
