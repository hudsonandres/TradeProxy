package de.codingair.tradesystem.proxy.core.handlers;

import de.codingair.packetmanagement.handlers.ResponsiblePacketHandler;
import de.codingair.packetmanagement.utils.Direction;
import de.codingair.packetmanagement.utils.Proxy;
import de.codingair.tradesystem.proxy.packets.TradeInvitePacket;
import de.codingair.tradesystem.proxy.core.utils.Server;
import de.codingair.tradesystem.proxy.core.utils.TradeGroup;
import de.codingair.tradesystem.proxy.core.utils.TradeProxy;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class TradeInvitePacketHandler implements ResponsiblePacketHandler<TradeInvitePacket, TradeInvitePacket.ResultPacket> {
    @Override
    public @NotNull CompletableFuture<TradeInvitePacket.ResultPacket> response(@NotNull TradeInvitePacket packet, @NotNull Proxy proxy, @Nullable Object connection, @NotNull Direction direction) {
        System.out.println("TradeInvitePacketHandler");

        String player = packet.getRecipient();
        Server<?> s = TradeProxy.getPlugin().getServerByPlayer(player);

        if (s == null) {
            //not online?
            return CompletableFuture.completedFuture(new TradeInvitePacket.ResultPacket(TradeInvitePacket.Result.NOT_ONLINE));
        } else {
            //check groups
            TradeGroup inviteGroup = TradeProxy.getPlugin().getGroup(packet.getInviter());
            TradeGroup receiveGroup = TradeProxy.getPlugin().getGroup(s);

            if (!Objects.equals(inviteGroup, receiveGroup)) {
                return CompletableFuture.completedFuture(new TradeInvitePacket.ResultPacket(TradeInvitePacket.Result.OTHER_GROUP));
            }

            //forward
            System.out.println("forwarding");
            return TradeProxy.getDataHandler().send(packet, s, Direction.DOWN);
        }
    }
}
