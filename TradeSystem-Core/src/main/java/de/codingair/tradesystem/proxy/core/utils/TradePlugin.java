package de.codingair.tradesystem.proxy.core.utils;

import de.codingair.packetmanagement.DataHandler;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Stream;

public interface TradePlugin {
    Server<?> getServerByPlayer(String player);

    <D extends DataHandler<Server<?>>> D getDataHandler();

    void loadGroups();

    TradeGroup getGroup(Player player);

    @NotNull
    TradeGroup getGroup(Server<?> server);

    TradeGroup getGroup(String inviter);

    Stream<TradeGroup> getGroups();

    Stream<Server<?>> getAllServers();
}
