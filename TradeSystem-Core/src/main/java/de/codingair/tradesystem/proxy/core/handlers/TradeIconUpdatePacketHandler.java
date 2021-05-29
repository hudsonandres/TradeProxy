package de.codingair.tradesystem.proxy.core.handlers;

import de.codingair.packetmanagement.handlers.PacketHandler;
import de.codingair.packetmanagement.utils.Direction;
import de.codingair.packetmanagement.utils.Proxy;
import de.codingair.tradesystem.proxy.core.utils.Server;
import de.codingair.tradesystem.proxy.core.utils.TradeProxy;
import de.codingair.tradesystem.proxy.packets.TradeIconUpdatePacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TradeIconUpdatePacketHandler implements PacketHandler<TradeIconUpdatePacket> {
    @Override
    public void process(@NotNull TradeIconUpdatePacket packet, @NotNull Proxy proxy, @Nullable Object o, @NotNull Direction direction) {
        Server<?> server = TradeProxy.getPlugin().getServerByPlayer(packet.getRecipient());
        if (server == null) return;

        TradeProxy.getDataHandler().send(packet, server, Direction.DOWN);
    }
}
