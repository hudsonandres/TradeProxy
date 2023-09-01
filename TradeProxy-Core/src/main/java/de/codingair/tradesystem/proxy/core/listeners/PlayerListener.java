package de.codingair.tradesystem.proxy.core.listeners;

import de.codingair.packetmanagement.utils.Direction;
import de.codingair.tradesystem.proxy.core.utils.Player;
import de.codingair.tradesystem.proxy.core.utils.Server;
import de.codingair.tradesystem.proxy.core.utils.TradeGroup;
import de.codingair.tradesystem.proxy.core.utils.TradeProxy;
import de.codingair.tradesystem.proxy.packets.PlayerJoinPacket;
import de.codingair.tradesystem.proxy.packets.PlayerQuitPacket;
import de.codingair.tradesystem.proxy.packets.PlayerStatePacket;
import de.codingair.tradesystem.proxy.packets.VersionPacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class PlayerListener {
    private static final Set<UUID> offlinePlayers = new HashSet<>();

    public static void setState(@NotNull UUID player, boolean online) {
        if (online) offlinePlayers.remove(player);
        else offlinePlayers.add(player);
    }

    public static boolean isOnline(@NotNull UUID player) {
        return !offlinePlayers.contains(player);
    }

    /**
     * @param to Target server
     * @return true if the action must still be registered -> send join/quit action
     */
    public static boolean checkSynchronisation(@Nullable Player player, @Nullable Server<?> from, @NotNull Server<?> to) {
        if (to.getOnlineCount() == 1) {
            //sync

            TradeGroup group = TradeProxy.getPlugin().getGroup(to);
            for (Server<?> server : group.getServers()) {
                server.getOnlinePlayers().forEach(p -> {
                    if (server.equals(from) && p.equals(player)) return;

                    PlayerJoinPacket packet = new PlayerJoinPacket(p.getName(), p.getUniqueId());
                    TradeProxy.getDataHandler().send(packet, to, Direction.DOWN);
                });
            }

            TradeProxy.getDataHandler().send(new VersionPacket(TradeProxy.getPlugin().getVersion()), to, Direction.DOWN);
            return true;
        } else return false;
    }

    protected void onConnected(@NotNull Player player, @NotNull Server<?> connected) {
        TradeProxy.getDataHandler().send(new PlayerStatePacket(player.getUniqueId(), player.getName(), isOnline(player.getUniqueId())), connected, Direction.DOWN);
    }

    protected void onJoin(@NotNull Player player, @NotNull Server<?> to) {
        boolean syncing = checkSynchronisation(player, null, to);
        TradeGroup group = TradeProxy.getPlugin().getGroup(to);

        PlayerJoinPacket packet = new PlayerJoinPacket(player.getName(), player.getUniqueId());
        for (Server<?> server : group.getServers()) {
            if (syncing && server.equals(to)) continue;
            TradeProxy.getDataHandler().send(packet, server, Direction.DOWN);
        }
    }

    protected void onSwitch(@NotNull Player player, @NotNull Server<?> from, @NotNull Server<?> to) {
        boolean syncing = checkSynchronisation(player, from, to);
        TradeGroup groupFrom = TradeProxy.getPlugin().getGroup(from);
        TradeGroup groupTo = TradeProxy.getPlugin().getGroup(to);

        if (!Objects.equals(groupFrom, groupTo)) {
            PlayerQuitPacket quitPacket = new PlayerQuitPacket(player.getName());

            for (Server<?> server : groupFrom.getServers()) {
                TradeProxy.getDataHandler().send(quitPacket, server, Direction.DOWN);
            }

            PlayerJoinPacket joinPacket = new PlayerJoinPacket(player.getName(), player.getUniqueId());
            for (Server<?> server : groupTo.getServers()) {
                if (syncing && server.equals(to)) continue;
                TradeProxy.getDataHandler().send(joinPacket, server, Direction.DOWN);
            }
        }
    }

    public void onQuit(@NotNull Player player, @NotNull Server<?> from) {
        TradeGroup group = TradeProxy.getPlugin().getGroup(from);

        PlayerQuitPacket packet = new PlayerQuitPacket(player.getName());
        for (Server<?> server : group.getServers()) {
            TradeProxy.getDataHandler().send(packet, server, Direction.DOWN);
        }
    }

}
