package de.codingair.tradesystem.proxy.velocity.utils;

import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import de.codingair.tradesystem.proxy.core.utils.Player;
import org.jetbrains.annotations.NotNull;
import de.codingair.tradesystem.proxy.core.utils.Server;

import java.util.Objects;
import java.util.stream.Stream;

public class VelocityServer implements Server<ChannelIdentifier> {
    private final RegisteredServer server;

    public VelocityServer(@NotNull RegisteredServer server) {
        this.server = server;
    }

    @Override
    public String getName() {
        return server.getServerInfo().getName();
    }

    @Override
    public int getOnlineCount() {
        return this.server.getPlayersConnected().size();
    }

    @Override
    public Stream<Player> getOnlinePlayers() {
        return this.server.getPlayersConnected().stream().map(VelocityPlayer::new);
    }

    public RegisteredServer getServer() {
        return server;
    }

    @Override
    public void sendData(ChannelIdentifier channel, byte[] data) {
        if (getOnlineCount() == 0) return;

        try {
            this.server.sendPluginMessage(channel, data);
        } catch (IllegalStateException ex) {
            if(ex.getMessage().equals("Not connected to server!")) return;
            ex.printStackTrace();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VelocityServer that = (VelocityServer) o;
        return server.equals(that.server);
    }

    @Override
    public int hashCode() {
        return Objects.hash(server);
    }

    @Override
    public String toString() {
        return "VelocityServer{" +
                "server=" + server.getServerInfo().getName() +
                '}';
    }
}
