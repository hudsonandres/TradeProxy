package de.codingair.tradesystem.proxy.velocity.utils;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import de.codingair.packetmanagement.utils.Direction;
import de.codingair.tradesystem.proxy.core.utils.ProxyDataHandler;
import de.codingair.tradesystem.proxy.velocity.TradeSystem;

public class VelocityHandler extends ProxyDataHandler<ChannelIdentifier> {
    private final ChannelIdentifier identifierProxy;
    private final ChannelIdentifier identifierBackend;

    public VelocityHandler(TradeSystem plugin) {
        super(plugin);

        identifierProxy = MinecraftChannelIdentifier.create("tradesystem", "proxy");
        identifierBackend = MinecraftChannelIdentifier.create("tradesystem", "backend");
    }

    @Override
    public ChannelIdentifier getBackendChannel() {
        return identifierBackend;
    }

    @Override
    public ChannelIdentifier getProxyChannel() {
        return identifierProxy;
    }

    public void onEnable() {
        TradeSystem.proxy().getEventManager().register(TradeSystem.getInstance(), this);
        TradeSystem.proxy().getChannelRegistrar().register(identifierProxy, identifierBackend);
    }

    public void onDisable() {
        TradeSystem.proxy().getEventManager().unregisterListener(TradeSystem.getInstance(), this);
        TradeSystem.proxy().getChannelRegistrar().unregister(identifierProxy, identifierBackend);
    }

    @Subscribe
    public void onPluginMessage(PluginMessageEvent e) {
        if (e.getIdentifier().equals(getProxyChannel())) {
            // only allow packets coming from a server
            if (e.getSource() instanceof ServerConnection)
                receive(e.getData(), new VelocityServer(((ServerConnection) e.getSource()).getServer()), Direction.DOWN);

            //cancel here to avoid sending these packets to clients
            e.setResult(PluginMessageEvent.ForwardResult.handled());
        } else if (e.getIdentifier().equals(getBackendChannel())) {
            //disallow hack clients from sending own packets through this channel
            e.setResult(PluginMessageEvent.ForwardResult.handled());
        }
    }
}
