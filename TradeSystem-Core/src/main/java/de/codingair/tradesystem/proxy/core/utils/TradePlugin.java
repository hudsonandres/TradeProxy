package de.codingair.tradesystem.proxy.core.utils;

import de.codingair.packetmanagement.DataHandler;
import org.jetbrains.annotations.NotNull;

public interface TradePlugin {
    Server<?> getServerByPlayer(String player);

    <D extends DataHandler<Server<?>>> D getDataHandler();

    TradeGroup getGroup(Player player);

    @NotNull
    TradeGroup getGroup(Server<?> server);

    TradeGroup getGroup(String inviter);
}
