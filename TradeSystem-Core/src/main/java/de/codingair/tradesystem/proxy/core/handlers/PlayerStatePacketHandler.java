package de.codingair.tradesystem.proxy.core.handlers;

import de.codingair.packetmanagement.handlers.PacketHandler;
import de.codingair.packetmanagement.utils.Direction;
import de.codingair.packetmanagement.utils.Proxy;
import de.codingair.tradesystem.proxy.core.listeners.PlayerListener;
import de.codingair.tradesystem.proxy.packets.PlayerStatePacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayerStatePacketHandler implements PacketHandler<PlayerStatePacket> {
    @Override
    public void process(@NotNull PlayerStatePacket packet, @NotNull Proxy proxy, @Nullable Object o, @NotNull Direction direction) {
        System.out.println("got PlayerStatePacket: " + packet.getPlayer() + " -> " + packet.isOnline());
        PlayerListener.setState(packet.getPlayer(), packet.isOnline());
    }
}
