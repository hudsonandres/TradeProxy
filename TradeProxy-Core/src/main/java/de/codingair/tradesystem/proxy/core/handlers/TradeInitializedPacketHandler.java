package de.codingair.tradesystem.proxy.core.handlers;

import de.codingair.packetmanagement.handlers.PacketHandler;
import de.codingair.packetmanagement.utils.Direction;
import de.codingair.packetmanagement.utils.Proxy;
import de.codingair.tradesystem.proxy.core.utils.Server;
import de.codingair.tradesystem.proxy.core.utils.TradeProxy;
import de.codingair.tradesystem.proxy.packets.TradeInitializedPacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TradeInitializedPacketHandler implements PacketHandler<TradeInitializedPacket> {
    @Override
    public void process(@NotNull TradeInitializedPacket packet, @NotNull Proxy proxy, @Nullable Object connection, @NotNull Direction direction) {
        Server<?> s = TradeProxy.getPlugin().getServerByPlayer(packet.getPlayer());
        if (s == null) return;
        TradeProxy.getDataHandler().send(packet, s, Direction.DOWN);
    }
}
