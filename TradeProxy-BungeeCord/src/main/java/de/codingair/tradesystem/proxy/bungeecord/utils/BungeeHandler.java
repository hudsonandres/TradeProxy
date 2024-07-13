package de.codingair.tradesystem.proxy.bungeecord.utils;

import de.codingair.packetmanagement.utils.Direction;
import de.codingair.tradesystem.proxy.bungeecord.TradeSystem;
import de.codingair.tradesystem.proxy.core.utils.ProxyDataHandler;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

public class BungeeHandler extends ProxyDataHandler<String> implements Listener {
    public BungeeHandler(TradeSystem plugin) {
        super(plugin);
    }

    @Override
    public String getBackendChannel() {
        return channelBackend;
    }

    @Override
    public String getProxyChannel() {
        return channelProxy;
    }

    public void onEnable() {
        ProxyServer.getInstance().getPluginManager().registerListener(TradeSystem.getInstance(), this);
        ProxyServer.getInstance().registerChannel(getBackendChannel());
        ProxyServer.getInstance().registerChannel(getProxyChannel());
    }

    public void onDisable() {
        ProxyServer.getInstance().getPluginManager().unregisterListener(this);
        ProxyServer.getInstance().unregisterChannel(getBackendChannel());
        ProxyServer.getInstance().unregisterChannel(getProxyChannel());
    }

    @EventHandler
    public void onPluginMessage(PluginMessageEvent e) {
        if (e.getTag().equals(getChannelProxy())) {
            // only allow packets coming from a server
            if (e.getSender() instanceof Server)
                receive(e.getData(), new BungeeServer(((ProxiedPlayer) e.getReceiver()).getServer().getInfo()), Direction.DOWN);

            //cancel here to avoid sending these packets to clients
            e.setCancelled(true);
        } else if (e.getTag().equals(getChannelBackend())) {
            //disallow hack clients from sending own packets through this channel
            e.setCancelled(true);
        }
    }
}
