package de.codingair.tradesystem.proxy.velocity.utils;

import com.velocitypowered.api.proxy.ServerConnection;
import org.jetbrains.annotations.NotNull;
import de.codingair.tradesystem.proxy.core.utils.Player;

import java.util.UUID;

public class VelocityPlayer implements Player {
    private final com.velocitypowered.api.proxy.Player player;

    public VelocityPlayer(@NotNull com.velocitypowered.api.proxy.Player player) {
        this.player = player;
    }

    @Override
    public @NotNull String getName() {
        return player.getUsername();
    }

    @Override
    public @NotNull UUID getUniqueId() {
        return player.getUniqueId();
    }

    @Override
    public VelocityServer getServer() {
        ServerConnection server = player.getCurrentServer().orElse(null);
        if (server != null) return new VelocityServer(server.getServer());
        else return null;
    }

    public com.velocitypowered.api.proxy.Player getPlayer() {
        return player;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VelocityPlayer that = (VelocityPlayer) o;
        return player.equals(that.player);
    }

    @Override
    public int hashCode() {
        return player.hashCode();
    }
}
