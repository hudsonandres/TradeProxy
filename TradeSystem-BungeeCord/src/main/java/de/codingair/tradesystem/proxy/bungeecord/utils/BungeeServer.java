package de.codingair.tradesystem.proxy.bungeecord.utils;

import de.codingair.tradesystem.proxy.core.utils.Player;
import de.codingair.tradesystem.proxy.core.utils.Server;
import net.md_5.bungee.api.config.ServerInfo;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.stream.Stream;

public class BungeeServer implements Server<String> {
    private final ServerInfo server;

    public BungeeServer(@NotNull ServerInfo server) {
        this.server = server;
    }

    @Override
    public String getName() {
        return server.getName();
    }

    @Override
    public int getOnlineCount() {
        return this.server.getPlayers().size();
    }

    @Override
    public Stream<Player> getOnlinePlayers() {
        return this.server.getPlayers().stream().map(BungeePlayer::new);
    }

    public ServerInfo getServer() {
        return server;
    }

    @Override
    public void sendData(String channel, byte[] data) {
        if (getOnlineCount() == 0) return;

        try {
            this.server.sendData(channel, data);
        } catch (IllegalStateException ex) {
            if(ex.getMessage().equals("Not connected to server!")) return;
            ex.printStackTrace();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BungeeServer that = (BungeeServer) o;
        return server.equals(that.server);
    }

    @Override
    public int hashCode() {
        return Objects.hash(server);
    }

    @Override
    public String toString() {
        return "VelocityServer{" +
                "server=" + server +
                '}';
    }
}
