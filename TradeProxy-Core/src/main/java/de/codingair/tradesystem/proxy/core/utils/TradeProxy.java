package de.codingair.tradesystem.proxy.core.utils;

import de.codingair.packetmanagement.variants.bytestream.StreamDataHandler;

public class TradeProxy {
    private static TradePlugin plugin;

    public static void setPlugin(TradePlugin plugin) {
        TradeProxy.plugin = plugin;
    }

    public static TradePlugin getPlugin() {
        return plugin;
    }

    public static <D extends StreamDataHandler<Server<?>>> D getDataHandler() {
        return getPlugin().getDataHandler();
    }
}
