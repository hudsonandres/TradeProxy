package de.codingair.tradesystem.proxy.core.utils;

import java.util.stream.Stream;

public interface Server<C> {
    String getName();

    int getOnlineCount();

    Stream<Player> getOnlinePlayers();

    void sendData(C channel, byte[] data);
}
