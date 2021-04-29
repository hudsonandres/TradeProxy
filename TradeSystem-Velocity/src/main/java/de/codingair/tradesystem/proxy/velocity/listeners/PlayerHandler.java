package de.codingair.tradesystem.proxy.velocity.listeners;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.player.ServerConnectedEvent;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import de.codingair.tradesystem.proxy.velocity.utils.VelocityPlayer;
import de.codingair.tradesystem.proxy.velocity.utils.VelocityServer;
import de.codingair.tradesystem.proxy.core.listeners.PlayerListener;

public class PlayerHandler extends PlayerListener {

    @Subscribe
    public void onJoin(ServerConnectedEvent e) {
        if (e.getPreviousServer().isPresent()) {
            super.onSwitch(new VelocityPlayer(e.getPlayer()), new VelocityServer(e.getPreviousServer().get()), new VelocityServer(e.getServer()));
        } else {
            super.onJoin(new VelocityPlayer(e.getPlayer()), new VelocityServer(e.getServer()));
        }
    }

    @Subscribe
    public void onJoin(ServerPostConnectEvent e) {
        if (e.getPlayer().getCurrentServer().isPresent()) {
            super.onConnected(new VelocityPlayer(e.getPlayer()), new VelocityServer(e.getPlayer().getCurrentServer().get().getServer()));
        }
    }

    @Subscribe
    public void onJoin(DisconnectEvent e) {
        if (e.getPlayer().getCurrentServer().isPresent())
            super.onQuit(new VelocityPlayer(e.getPlayer()), new VelocityServer(e.getPlayer().getCurrentServer().get().getServer()));
    }

}
