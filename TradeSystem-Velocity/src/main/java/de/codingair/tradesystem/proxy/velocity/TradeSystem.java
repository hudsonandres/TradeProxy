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
import de.codingair.codingapi.tools.time.Timer;
import de.codingair.tradesystem.proxy.core.utils.Server;
import de.codingair.tradesystem.proxy.core.utils.TradeGroup;
import de.codingair.tradesystem.proxy.core.utils.TradePlugin;
import de.codingair.tradesystem.proxy.core.utils.TradeProxy;
import de.codingair.tradesystem.proxy.velocity.api.VelocityPlugin;
import de.codingair.tradesystem.proxy.velocity.api.files.ConfigFile;
import de.codingair.tradesystem.proxy.velocity.api.files.Configuration;
import de.codingair.tradesystem.proxy.velocity.api.files.FileManager;
import de.codingair.tradesystem.proxy.velocity.listeners.PlayerHandler;
import de.codingair.tradesystem.proxy.velocity.utils.VelocityHandler;
import de.codingair.tradesystem.proxy.velocity.utils.VelocityPlayer;
import de.codingair.tradesystem.proxy.velocity.utils.VelocityServer;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Logger;

public class TradeSystem extends VelocityPlugin implements TradePlugin {
    private static TradeSystem instance;
    private final ProxyServer proxy;
    private final Logger logger;
    private final VelocityHandler handler;
    private final Set<TradeGroup> groups = new HashSet<>();
    private final FileManager fileManager = new FileManager(this);

    @Inject
    public TradeSystem(ProxyServer proxy, Logger logger) {
        instance = this;
        loadPluginJson();

        this.proxy = proxy;
        this.logger = logger;
        this.handler = new VelocityHandler(this);
    }

    public static void log(String message) {
        System.out.println(message);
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
            loadGroups();
        });
    }

    @Subscribe
    public void onDisable(ProxyShutdownEvent e) {
        printConsoleInfo("Disabling TradeSystem v" + getVersion(), this.handler::onDisable);
    }

    private void printConsoleInfo(String info, Runnable runnable) {
        Timer timer = new Timer();
        timer.start();

        log(" ");
        log(info);

        runnable.run();

        log("> Finished (took " + timer.result() + ")");
        log(" ");
    }

    private void registerListeners() {
        proxy.getEventManager().register(this, new PlayerHandler());
    }

    private void loadGroups() {
        this.groups.clear();

        ConfigFile config = this.fileManager.getFile("Config", "/", "proxy/");
        Configuration c = config.getSimpleConfig();

        List<?> list = c.getList("TradeSystem.Trade_Groups");
        Set<RegisteredServer> grouped = new HashSet<>();

        for (Object o : list) {
            if (o instanceof JSON) {
                JSON json = (JSON) o;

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

        TradeGroup group = new TradeGroup();
        proxy.getAllServers().stream().filter(r -> !grouped.contains(r)).forEach(r -> group.getServers().add(new VelocityServer(r)));
        this.groups.add(group);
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

        throw new IllegalStateException("There is no group for server " + server.getName() + ".");
    }

    @Override
    public TradeGroup getGroup(String inviter) {
        Optional<Player> opt = proxy.getPlayer(inviter);
        return opt.map(player -> getGroup(new VelocityPlayer(player))).orElse(null);
    }
}
