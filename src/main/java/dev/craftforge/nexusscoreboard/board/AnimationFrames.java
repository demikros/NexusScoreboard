package dev.craftforge.nexusscoreboard.board;

import java.util.List;

public final class AnimationFrames {

    private final List<String> frames;
    private final int speed;

    public AnimationFrames(final List<String> frames, final int speed) {
        this.frames = List.copyOf(frames);
        this.speed = Math.max(1, speed);
    }

    public String currentFrame(final long globalTick) {
        if (frames.isEmpty()) {
            return "";
        }
        final int index = (int) ((globalTick / speed) % frames.size());
        return frames.get(index);
    }

    public List<String> frames() {
        return frames;
    }

    public int speed() {
        return speed;
    }
}
