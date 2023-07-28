package de.codingair.tradesystem.proxy.core.handlers;

import de.codingair.packetmanagement.handlers.PacketHandler;
import de.codingair.packetmanagement.utils.Direction;
import de.codingair.packetmanagement.utils.Proxy;
import de.codingair.tradesystem.proxy.core.listeners.PlayerListener;
import de.codingair.tradesystem.proxy.core.utils.Server;
import de.codingair.tradesystem.proxy.packets.SynchronizePlayersPacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SynchronizePlayersPacketHandler implements PacketHandler<SynchronizePlayersPacket> {
    @Override
    public void process(@NotNull SynchronizePlayersPacket packet, @NotNull Proxy proxy, @Nullable Object connection, @NotNull Direction direction) {
        assert connection != null;
        PlayerListener.checkSynchronisation(null, null, (Server<?>) connection);
    }
}
