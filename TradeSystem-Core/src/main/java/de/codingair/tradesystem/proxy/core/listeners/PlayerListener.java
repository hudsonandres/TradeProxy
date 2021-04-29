package de.codingair.tradesystem.proxy.core.listeners;

import de.codingair.packetmanagement.utils.Direction;
import de.codingair.tradesystem.proxy.core.utils.Player;
import de.codingair.tradesystem.proxy.packets.PlayerJoinPacket;
import de.codingair.tradesystem.proxy.packets.PlayerQuitPacket;
import de.codingair.tradesystem.proxy.core.utils.Server;
import de.codingair.tradesystem.proxy.core.utils.TradeGroup;
import de.codingair.tradesystem.proxy.core.utils.TradeProxy;

import java.util.Objects;

public class PlayerListener {

    protected void onJoin(Player player, Server<?> to) {
        TradeGroup group = TradeProxy.getPlugin().getGroup(to);

        PlayerJoinPacket packet = new PlayerJoinPacket(player.getName());
        for (Server<?> server : group.getServers()) {
            TradeProxy.getDataHandler().send(packet, server, Direction.DOWN);
        }
    }

    protected void onSwitch(Player player, Server<?> from, Server<?> to) {
        TradeGroup groupFrom = TradeProxy.getPlugin().getGroup(from);
        TradeGroup groupTo = TradeProxy.getPlugin().getGroup(to);

        PlayerJoinPacket joinPacket = new PlayerJoinPacket(player.getName());
        if (!Objects.equals(groupFrom, groupTo)) {
            PlayerQuitPacket quitPacket = new PlayerQuitPacket(player.getName());
            for (Server<?> server : groupFrom.getServers()) {
                TradeProxy.getDataHandler().send(quitPacket, server, Direction.DOWN);
            }

            for (Server<?> server : groupTo.getServers()) {
                TradeProxy.getDataHandler().send(joinPacket, server, Direction.DOWN);
            }
        }
    }

    protected void onConnected(Player player, Server<?> to) {
        checkSynchronisation(to);
    }

    public static void checkSynchronisation(Server<?> to) {
        if (to.getOnlineCount() == 1) {
            //sync

            TradeGroup group = TradeProxy.getPlugin().getGroup(to);
            for (Server<?> server : group.getServers()) {
                server.getOnlinePlayers().forEach(p -> {
                    PlayerJoinPacket packet = new PlayerJoinPacket(p.getName());
                    TradeProxy.getDataHandler().send(packet, to, Direction.DOWN);
                });
            }
        }
    }

    public void onQuit(Player player, Server<?> from) {
        TradeGroup group = TradeProxy.getPlugin().getGroup(from);

        PlayerQuitPacket packet = new PlayerQuitPacket(player.getName());
        for (Server<?> server : group.getServers()) {
            TradeProxy.getDataHandler().send(packet, server, Direction.DOWN);
        }
    }

}
