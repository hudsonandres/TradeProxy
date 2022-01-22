package de.codingair.tradesystem.proxy.core.utils;

import de.codingair.codingapi.tools.time.Timer;
import de.codingair.packetmanagement.DataHandler;
import de.codingair.packetmanagement.variants.bytestream.StreamDataHandler;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Stream;

public interface TradePlugin {
    Server<?> getServerByPlayer(String player);

    <D extends StreamDataHandler<Server<?>>> D getDataHandler();

    void loadGroups();

    TradeGroup getGroup(Player player);

    @NotNull
    TradeGroup getGroup(Server<?> server);

    TradeGroup getGroup(String inviter);

    Stream<TradeGroup> getGroups();

    Stream<Server<?>> getAllServers();

    default void log(String message) {
        System.out.println(message);
    }

    default void printConsoleInfo(String info, Runnable runnable) {
        Timer timer = new Timer();
        timer.start();

        log(" ");
        log(info);

        runnable.run();

        log("> Finished (took " + timer.result() + ")");
        log(" ");
    }
}
