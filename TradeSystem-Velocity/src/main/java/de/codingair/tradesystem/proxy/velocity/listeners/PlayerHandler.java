package de.codingair.tradesystem.proxy.velocity.listeners;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.player.ServerConnectedEvent;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.proxy.ProxyServer;
import de.codingair.tradesystem.proxy.velocity.TradeSystem;
import de.codingair.tradesystem.proxy.velocity.utils.VelocityPlayer;
import de.codingair.tradesystem.proxy.velocity.utils.VelocityServer;
import de.codingair.tradesystem.proxy.core.listeners.PlayerListener;

import java.util.concurrent.TimeUnit;

public class PlayerHandler extends PlayerListener {

    @Subscribe
    public void onConnect(ServerConnectedEvent e) {
        //player is not connected yet -> wait 100ms
        TradeSystem.proxy().getScheduler().buildTask(TradeSystem.getInstance(), () -> {
            if (e.getPreviousServer().isPresent()) {
                super.onSwitch(new VelocityPlayer(e.getPlayer()), new VelocityServer(e.getPreviousServer().get()), new VelocityServer(e.getServer()));
            } else {
                super.onJoin(new VelocityPlayer(e.getPlayer()), new VelocityServer(e.getServer()));
            }
        }).delay(100, TimeUnit.MILLISECONDS).schedule();
    }

    @Subscribe
    public void onQuit(DisconnectEvent e) {
        if (e.getPlayer().getCurrentServer().isPresent())
            super.onQuit(new VelocityPlayer(e.getPlayer()), new VelocityServer(e.getPlayer().getCurrentServer().get().getServer()));
    }

}
