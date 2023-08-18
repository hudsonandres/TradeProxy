package de.codingair.tradesystem.proxy.core.handlers;

import de.codingair.packetmanagement.handlers.ResponsiblePacketHandler;
import de.codingair.packetmanagement.utils.Direction;
import de.codingair.packetmanagement.utils.Proxy;
import de.codingair.tradesystem.proxy.core.utils.Server;
import de.codingair.tradesystem.proxy.core.utils.TradeGroup;
import de.codingair.tradesystem.proxy.core.utils.TradeProxy;
import de.codingair.tradesystem.proxy.packets.TradeInvitePacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class TradeInvitePacketHandler implements ResponsiblePacketHandler<TradeInvitePacket, TradeInvitePacket.ResultPacket> {
    @Override
    public @NotNull CompletableFuture<TradeInvitePacket.ResultPacket> response(@NotNull TradeInvitePacket packet, @NotNull Proxy proxy, @Nullable Object connection, @NotNull Direction direction) {
        // apply server name for spigot use
        Server<?> inviterServer = TradeProxy.getPlugin().getServerByPlayer(packet.getInviter());
        packet.setInviterServer(inviterServer.getName());

        String player = packet.getRecipient();
        Server<?> s = TradeProxy.getPlugin().getServerByPlayer(player);

        if (s == null) {
            //not online?
            return CompletableFuture.completedFuture(new TradeInvitePacket.ResultPacket(TradeInvitePacket.Result.NOT_ONLINE, null, null));
        } else {
            //check groups
            TradeGroup inviteGroup = TradeProxy.getPlugin().getGroup(packet.getInviter());
            TradeGroup receiveGroup = TradeProxy.getPlugin().getGroup(s);

            if (!Objects.equals(inviteGroup, receiveGroup)) {
                return CompletableFuture.completedFuture(new TradeInvitePacket.ResultPacket(TradeInvitePacket.Result.OTHER_GROUP, null, null).setServer(s.getName()));
            }

            //forward
            CompletableFuture<TradeInvitePacket.ResultPacket> future = new CompletableFuture<>();
            TradeProxy.getDataHandler().send(packet, s, Direction.DOWN).whenComplete((suc, t) -> {
                if (t != null) {
                    future.completeExceptionally(t);
                } else {
                    System.out.println("got result: " + suc.getResult() + " (@" + s.getName() + ")");
                    try {
                        future.complete(new TradeInvitePacket.ResultPacket(suc.getResult(), suc.getRecipientId(), suc.getWorld()).setServer(s.getName()));
                    } catch (Throwable th) {
                        th.printStackTrace();
                    }
                }
            });
            return future;
        }
    }
}
