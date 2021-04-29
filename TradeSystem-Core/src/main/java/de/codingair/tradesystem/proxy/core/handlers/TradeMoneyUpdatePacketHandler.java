package de.codingair.tradesystem.proxy.core.handlers;

import de.codingair.packetmanagement.handlers.PacketHandler;
import de.codingair.packetmanagement.utils.Direction;
import de.codingair.packetmanagement.utils.Proxy;
import de.codingair.tradesystem.proxy.packets.TradeMoneyUpdatePacket;
import de.codingair.tradesystem.proxy.core.utils.TradeProxy;
import de.codingair.tradesystem.proxy.core.utils.Server;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TradeMoneyUpdatePacketHandler implements PacketHandler<TradeMoneyUpdatePacket> {
    @Override
    public void process(@NotNull TradeMoneyUpdatePacket packet, @NotNull Proxy proxy, @Nullable Object connection, @NotNull Direction direction) {
        Server<?> server = TradeProxy.getPlugin().getServerByPlayer(packet.getRecipient());
        TradeProxy.getDataHandler().send(packet, server, Direction.DOWN);
    }
}
