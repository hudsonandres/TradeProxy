package de.codingair.tradesystem.proxy.bungeecord.utils;

import de.codingair.tradesystem.proxy.core.utils.Player;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class BungeePlayer implements Player {
    private final ProxiedPlayer player;

    public BungeePlayer(@NotNull ProxiedPlayer player) {
        this.player = player;
    }

    @Override
    public @NotNull String getName() {
        return player.getName();
    }

    @Override
    public @NotNull UUID getUniqueId() {
        return player.getUniqueId();
    }

    @Override
    public BungeeServer getServer() {
        return new BungeeServer(player.getServer().getInfo());
    }

    public ProxiedPlayer getPlayer() {
        return player;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BungeePlayer that = (BungeePlayer) o;
        return player.equals(that.player);
    }

    @Override
    public int hashCode() {
        return player.hashCode();
    }
}
