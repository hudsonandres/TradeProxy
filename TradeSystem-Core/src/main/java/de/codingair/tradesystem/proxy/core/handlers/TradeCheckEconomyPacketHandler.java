package de.codingair.tradesystem.proxy.core.handlers;

import de.codingair.packetmanagement.handlers.ResponsiblePacketHandler;
import de.codingair.packetmanagement.packets.impl.SuccessPacket;
import de.codingair.packetmanagement.utils.Direction;
import de.codingair.packetmanagement.utils.Proxy;
import de.codingair.tradesystem.proxy.core.utils.Server;
import de.codingair.tradesystem.proxy.core.utils.TradeProxy;
import de.codingair.tradesystem.proxy.packets.TradeCheckEconomyPacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class TradeCheckEconomyPacketHandler implements ResponsiblePacketHandler<TradeCheckEconomyPacket, SuccessPacket> {

    @Override
    public @NotNull CompletableFuture<SuccessPacket> response(@NotNull TradeCheckEconomyPacket packet, @NotNull Proxy proxy, @Nullable Object connection, @NotNull Direction direction) {
        Server<?> server = TradeProxy.getPlugin().getServerByPlayer(packet.getRecipient());
        if (server == null) return CompletableFuture.completedFuture(new SuccessPacket(false));

        return TradeProxy.getDataHandler().send(packet, server, Direction.DOWN);
    }
}
