package de.codingair.tradesystem.proxy.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import de.codingair.codingapi.tools.io.JSON.JSON;
import de.codingair.codingapi.tools.io.lib.JSONArray;
import de.codingair.tradesystem.proxy.core.utils.Server;
import de.codingair.tradesystem.proxy.core.utils.TradeGroup;
import de.codingair.tradesystem.proxy.core.utils.TradePlugin;
import de.codingair.tradesystem.proxy.core.utils.TradeProxy;
import de.codingair.tradesystem.proxy.velocity.api.VelocityPlugin;
import de.codingair.tradesystem.proxy.velocity.api.files.ConfigFile;
import de.codingair.tradesystem.proxy.velocity.api.files.Configuration;
import de.codingair.tradesystem.proxy.velocity.api.files.FileManager;
import de.codingair.tradesystem.proxy.velocity.commands.CProxyTradeSystem;
import de.codingair.tradesystem.proxy.velocity.listeners.PlayerHandler;
import de.codingair.tradesystem.proxy.velocity.utils.VelocityHandler;
import de.codingair.tradesystem.proxy.velocity.utils.VelocityPlayer;
import de.codingair.tradesystem.proxy.velocity.utils.VelocityServer;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.*;
import java.util.stream.Stream;

public class TradeSystem extends VelocityPlugin implements TradePlugin {
    private static TradeSystem instance;
    private final ProxyServer proxy;
    private final VelocityHandler handler;
    private final Set<TradeGroup> groups = new HashSet<>();
    private final FileManager fileManager = new FileManager(this);
    private ConfigFile config;

    @Inject
    public TradeSystem(ProxyServer proxy) {
        instance = this;
        loadPluginJson();

        this.proxy = proxy;
        this.handler = new VelocityHandler(this);
    }

    public static ProxyServer proxy() {
        return getInstance().proxy;
    }

    public static TradeSystem getInstance() {
        return instance;
    }

    @Subscribe
    public void onEnable(ProxyInitializeEvent e) {
        printConsoleInfo("Initializing TradeSystem v" + getVersion(), () -> {
            TradeProxy.setPlugin(this);
            this.handler.onEnable();
            registerListeners();
            registerCommands();

            this.config = this.fileManager.getFile("Config", "/", "proxy/", false);
            loadGroups();
        });
    }

    @Subscribe
    public void onDisable(ProxyShutdownEvent e) {
        printConsoleInfo("Disabling TradeSystem v" + getVersion(), this.handler::onDisable);
    }

    private void registerListeners() {
        proxy.getEventManager().register(this, new PlayerHandler());
    }

    private void registerCommands() {
        proxy.getCommandManager().register(proxy.getCommandManager()
                        .metaBuilder("tradesystemproxy")
                        .aliases("tsp")
                        .build(),
                new CProxyTradeSystem());
    }

    public void loadGroups() {
        this.groups.clear();

        try {
            //reload data
            this.config.load();
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        Configuration c = this.config.getSimpleConfig();

        List<?> list = c.getList("TradeSystem.Trade_Groups");
        Set<RegisteredServer> grouped = new HashSet<>();

        for (Object o : list) {
            if (o instanceof Map) {
                JSON json = new JSON((Map<?, ?>) o);
                JSONArray servers = json.getList("Servers");

                TradeGroup group = new TradeGroup();
                for (Object server : servers) {
                    String name = (String) server;
                    Optional<RegisteredServer> opt = proxy.getServer(name);
                    opt.ifPresent(registeredServer -> {
                        group.getServers().add(new VelocityServer(registeredServer));
                        grouped.add(registeredServer);
                    });
                }
                this.groups.add(group);
            }
        }

        if (c.getBoolean("TradeSystem.Merge_unlisted", true)) {
            TradeGroup group = new TradeGroup();
            proxy.getAllServers().stream().filter(r -> !grouped.contains(r)).forEach(r -> group.getServers().add(new VelocityServer(r)));
            this.groups.add(group);
        }
    }

    @Override
    public Server<ChannelIdentifier> getServerByPlayer(String player) {
        Optional<Player> opt = this.proxy.getPlayer(player);
        if (!opt.isPresent()) return null;

        Player p = opt.get();
        Optional<ServerConnection> conOpt = p.getCurrentServer();
        return conOpt.map(serverConnection -> new VelocityServer(serverConnection.getServer())).orElse(null);

    }

    @Override
    @SuppressWarnings ("unchecked")
    public VelocityHandler getDataHandler() {
        return this.handler;
    }

    @Override
    public TradeGroup getGroup(de.codingair.tradesystem.proxy.core.utils.Player player) {
        Server<?> server = player.getServer();
        if (server == null) return null;
        return getGroup(server);
    }

    @Override
    public @NotNull TradeGroup getGroup(Server<?> server) {
        for (TradeGroup group : this.groups) {
            if (group.isInGroup(server)) return group;
        }

        return TradeGroup.singleton(server);
    }

    @Override
    public TradeGroup getGroup(String inviter) {
        Optional<Player> opt = proxy.getPlayer(inviter);
        return opt.map(player -> getGroup(new VelocityPlayer(player))).orElse(null);
    }

    @Override
    public Stream<TradeGroup> getGroups() {
        return this.groups.stream();
    }

    @Override
    public Stream<Server<?>> getAllServers() {
        return proxy.getAllServers().stream().map(VelocityServer::new);
    }
}
