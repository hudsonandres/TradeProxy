package de.codingair.tradesystem.proxy.core.handlers;

import de.codingair.packetmanagement.handlers.PacketHandler;
import de.codingair.packetmanagement.packets.Packet;
import de.codingair.packetmanagement.utils.Direction;
import de.codingair.packetmanagement.utils.Proxy;
import de.codingair.tradesystem.proxy.core.utils.TradeProxy;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ForwardingPacketHandler <P extends Packet> implements PacketHandler<P> {
    @Override
    public void process(@NotNull P packet, @NotNull Proxy proxy, @Nullable Object connection, @NotNull Direction direction) {
        TradeProxy.getPlugin().getAllServers().forEach(s -> TradeProxy.getDataHandler().send(packet, s, Direction.DOWN));
    }
}
