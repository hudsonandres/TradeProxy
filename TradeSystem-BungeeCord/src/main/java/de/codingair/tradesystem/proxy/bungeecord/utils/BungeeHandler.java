package de.codingair.tradesystem.proxy.bungeecord.utils;

import de.codingair.packetmanagement.utils.Direction;
import de.codingair.tradesystem.proxy.bungeecord.TradeSystem;
import de.codingair.tradesystem.proxy.core.utils.ProxyDataHandler;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

public class BungeeHandler extends ProxyDataHandler<String> implements Listener {
    private final String identifierProxy;
    private final String identifierBackend;

    public BungeeHandler(TradeSystem plugin) {
        super(plugin);

        String namespace = plugin.getDescription().getName().toLowerCase();
        identifierProxy = namespace + ":proxy";
        identifierBackend = namespace + ":backend";
    }

    @Override
    public String getBackendChannel() {
        return identifierBackend;
    }

    @Override
    public String getProxyChannel() {
        return identifierProxy;
    }

    public void onEnable() {
        ProxyServer.getInstance().getPluginManager().registerListener(TradeSystem.getInstance(), this);
        ProxyServer.getInstance().registerChannel(this.identifierBackend);
        ProxyServer.getInstance().registerChannel(this.identifierProxy);
    }

    public void onDisable() {
        ProxyServer.getInstance().getPluginManager().unregisterListener(this);
        ProxyServer.getInstance().unregisterChannel(this.identifierBackend);
        ProxyServer.getInstance().unregisterChannel(this.identifierProxy);
    }

    @EventHandler
    public void onPluginMessage(PluginMessageEvent e) {
        if (e.getTag().equals(getChannelProxy())) {
            receive(e.getData(), new BungeeServer(((ProxiedPlayer) e.getReceiver()).getServer().getInfo()), Direction.DOWN);

            //cancel here to avoid sending these packets to clients
            e.setCancelled(true);
        } else if (e.getTag().equals(getChannelBackend())) {
            //disallow hack clients from sending own packets through this channel
            e.setCancelled(true);
        }
    }
}
