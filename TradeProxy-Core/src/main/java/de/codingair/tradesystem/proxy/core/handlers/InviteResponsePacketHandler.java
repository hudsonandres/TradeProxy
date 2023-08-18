package de.codingair.tradesystem.proxy.core.handlers;

import de.codingair.packetmanagement.handlers.ResponsiblePacketHandler;
import de.codingair.packetmanagement.utils.Direction;
import de.codingair.packetmanagement.utils.Proxy;
import de.codingair.tradesystem.proxy.packets.InviteResponsePacket;
import de.codingair.tradesystem.proxy.core.utils.Server;
import de.codingair.tradesystem.proxy.core.utils.TradeGroup;
import de.codingair.tradesystem.proxy.core.utils.TradeProxy;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class InviteResponsePacketHandler implements ResponsiblePacketHandler<InviteResponsePacket, InviteResponsePacket.ResultPacket> {
    @Override
    public void process(@NotNull InviteResponsePacket packet, @NotNull Proxy proxy, @Nullable Object connection, @NotNull Direction direction) {
        //ignore future
        response(packet, proxy, connection, direction);
    }

    @Override
    public @NotNull CompletableFuture<InviteResponsePacket.ResultPacket> response(@NotNull InviteResponsePacket packet, @NotNull Proxy proxy, @Nullable Object o, @NotNull Direction direction) {
        String player = packet.getInviter();
        Server<?> s = TradeProxy.getPlugin().getServerByPlayer(player);

        // apply server name for spigot use
        Server<?> respondingServer = TradeProxy.getPlugin().getServerByPlayer(packet.getResponding());
        packet.setRespondingServer(respondingServer.getName());

        if (s == null) {
            //not online?
            return CompletableFuture.completedFuture(new InviteResponsePacket.ResultPacket(InviteResponsePacket.Result.NOT_ONLINE, null));
        } else {
            //check groups
            TradeGroup inviteGroup = TradeProxy.getPlugin().getGroup(packet.getInviter());
            TradeGroup receiveGroup = TradeProxy.getPlugin().getGroup(s);

            if (!Objects.equals(inviteGroup, receiveGroup)) {
                return CompletableFuture.completedFuture(new InviteResponsePacket.ResultPacket(InviteResponsePacket.Result.OTHER_GROUP, null));
            }

            //forward
            return TradeProxy.getDataHandler().send(packet, s, Direction.DOWN).thenApply(resultPacket -> {
                // apply server name for spigot use
                resultPacket.setServer(s.getName());
                return resultPacket;
            });
        }
    }
}
