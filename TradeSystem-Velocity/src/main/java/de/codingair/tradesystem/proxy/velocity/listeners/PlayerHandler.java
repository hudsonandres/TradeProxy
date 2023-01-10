package de.codingair.tradesystem.proxy.velocity.listeners;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.player.ServerConnectedEvent;
import de.codingair.tradesystem.proxy.core.listeners.PlayerListener;
import de.codingair.tradesystem.proxy.core.utils.Player;
import de.codingair.tradesystem.proxy.core.utils.Server;
import de.codingair.tradesystem.proxy.velocity.TradeSystem;
import de.codingair.tradesystem.proxy.velocity.utils.VelocityPlayer;
import de.codingair.tradesystem.proxy.velocity.utils.VelocityServer;

import java.util.concurrent.TimeUnit;

public class PlayerHandler extends PlayerListener {

    @Subscribe
    public void onConnect(ServerConnectedEvent e) {
        //player is not connected yet -> wait 100ms
        TradeSystem.proxy().getScheduler().buildTask(TradeSystem.getInstance(), () -> {
            Player player = new VelocityPlayer(e.getPlayer());
            Server<?> server = new VelocityServer(e.getServer());

            if (e.getPreviousServer().isPresent()) {
                super.onSwitch(player, new VelocityServer(e.getPreviousServer().get()), server);
            } else {
                super.onJoin(player, server);

                TradeSystem.proxy().getScheduler().buildTask(
                        TradeSystem.getInstance(),
                        () -> super.onConnected(player, server)
                ).delay(1, TimeUnit.SECONDS).schedule();
            }
        }).delay(100, TimeUnit.MILLISECONDS).schedule();
    }

    @Subscribe
    public void onQuit(DisconnectEvent e) {
        if (e.getPlayer().getCurrentServer().isPresent())
            super.onQuit(new VelocityPlayer(e.getPlayer()), new VelocityServer(e.getPlayer().getCurrentServer().get().getServer()));
    }

}
