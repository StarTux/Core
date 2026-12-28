package com.cavetale.core.event.world;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/**
 * Called on the mining server when it runs for the first time after
 * its worlds were replaced with new ones. All plugins are enabled by
 * then. Use this to discard whatever was saved about the old worlds.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public final class MineResetEvent extends Event {
    /** The names of all worlds which were replaced. */
    private final List<String> worldNames;

    /**
     * Required by Event.
     */
    @Getter
    private static HandlerList handlerList = new HandlerList();

    /**
     * Required by Event.
     */
    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }
}
