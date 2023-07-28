package de.codingair.tradesystem.proxy.core.handlers;

import de.codingair.packetmanagement.handlers.PacketHandler;
import de.codingair.packetmanagement.utils.Direction;
import de.codingair.packetmanagement.utils.Proxy;
import de.codingair.tradesystem.proxy.core.utils.TradeProxy;
import de.codingair.tradesystem.proxy.packets.TradeStateUpdatePacket;
import de.codingair.tradesystem.proxy.core.utils.Server;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TradeStateUpdatePacketHandler implements PacketHandler<TradeStateUpdatePacket> {
    @Override
    public void process(@NotNull TradeStateUpdatePacket packet, @NotNull Proxy proxy, @Nullable Object connection, @NotNull Direction direction) {
        Server<?> server = TradeProxy.getPlugin().getServerByPlayer(packet.getRecipient());
        TradeProxy.getDataHandler().send(packet, server, Direction.DOWN);
    }
}
