package de.codingair.tradesystem.proxy.bungeecord.listeners;

import de.codingair.tradesystem.proxy.bungeecord.utils.BungeePlayer;
import de.codingair.tradesystem.proxy.bungeecord.utils.BungeeServer;
import de.codingair.tradesystem.proxy.core.listeners.PlayerListener;
import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.api.event.ServerConnectedEvent;
import net.md_5.bungee.api.event.ServerSwitchEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

public class PlayerHandler extends PlayerListener implements Listener {

    @EventHandler
    public void onJoin(ServerSwitchEvent e) {
        if (e.getFrom() != null) {
            super.onSwitch(new BungeePlayer(e.getPlayer()), new BungeeServer(e.getFrom()), new BungeeServer(e.getPlayer().getServer().getInfo()));
        } else {
            super.onJoin(new BungeePlayer(e.getPlayer()), new BungeeServer(e.getPlayer().getServer().getInfo()));
        }
    }

    @EventHandler
    public void onJoin(ServerConnectedEvent e) {
        super.onJoin(new BungeePlayer(e.getPlayer()), new BungeeServer(e.getServer().getInfo()));
    }

    @EventHandler
    public void onJoin(PlayerDisconnectEvent e) {
        //player was kicked whilst connecting
        if (e.getPlayer().getServer() == null) return;

        super.onQuit(new BungeePlayer(e.getPlayer()), new BungeeServer(e.getPlayer().getServer().getInfo()));
    }

}
