package de.codingair.tradesystem.proxy.bungeecord;

import de.codingair.codingapi.bungeecord.files.ConfigFile;
import de.codingair.codingapi.bungeecord.files.FileManager;
import de.codingair.codingapi.tools.io.JSON.JSON;
import de.codingair.codingapi.tools.io.lib.JSONArray;
import de.codingair.packetmanagement.utils.Proxy;
import de.codingair.tradesystem.proxy.bungeecord.commands.CProxyTradeSystem;
import de.codingair.tradesystem.proxy.bungeecord.listeners.PlayerHandler;
import de.codingair.tradesystem.proxy.bungeecord.utils.BungeeHandler;
import de.codingair.tradesystem.proxy.bungeecord.utils.BungeePlayer;
import de.codingair.tradesystem.proxy.bungeecord.utils.BungeeServer;
import de.codingair.tradesystem.proxy.core.utils.*;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.config.Configuration;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public class TradeSystem extends Plugin implements TradePlugin, Proxy {
    private static TradeSystem instance;
    private final Set<TradeGroup> groups = new HashSet<>();
    private final FileManager fileManager = new FileManager(this);
    private final BungeeHandler bungeeHandler;

    public TradeSystem() {
        this.bungeeHandler = new BungeeHandler(this);
    }

    public static TradeSystem getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;

        printConsoleInfo("Initializing TradeProxy v" + getDescription().getVersion(), () -> {
            TradeProxy.setPlugin(this);
            this.fileManager.loadFile("Config", "/", "proxy/");

            this.bungeeHandler.onEnable();
            registerListeners();
            registerCommands();
            loadGroups();
        });
    }

    @Override
    public void onDisable() {
        printConsoleInfo("Disabling TradeProxy v" + getDescription().getVersion(), this.bungeeHandler::onDisable);
    }

    private void registerListeners() {
        getProxy().getPluginManager().registerListener(this, new PlayerHandler());
    }

    private void registerCommands() {
        getProxy().getPluginManager().registerCommand(this, new CProxyTradeSystem());
    }

    public void loadGroups() {
        this.groups.clear();

        ConfigFile config = this.fileManager.getFile("Config");
        try {
            //reload data
            config.load();
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        Configuration c = config.getConfig();

        List<?> list = c.getList("TradeSystem.Trade_Groups");
        Set<ServerInfo> grouped = new HashSet<>();

        for (Object o : list) {
            if (o instanceof Map) {
                JSON json = new JSON((Map<?, ?>) o);
                JSONArray servers = json.getList("Servers");

                TradeGroup group = new TradeGroup();
                for (Object server : servers) {
                    String name = (String) server;

                    ServerInfo info = getProxy().getServerInfo(name);
                    if (info != null) {
                        group.getServers().add(new BungeeServer(info));
                        grouped.add(info);
                    }
                }
                this.groups.add(group);
            }
        }

        if (c.getBoolean("TradeSystem.Merge_unlisted", true)) {
            TradeGroup group = new TradeGroup();
            getProxy().getServers().values().stream().filter(r -> !grouped.contains(r)).forEach(s -> group.getServers().add(new BungeeServer(s)));
            this.groups.add(group);
        }
    }

    @Override
    public Server<?> getServerByPlayer(String player) {
        ProxiedPlayer p = getProxy().getPlayer(player);
        if (p == null) return null;
        return new BungeeServer(p.getServer().getInfo());
    }

    @Override
    @SuppressWarnings ("unchecked")
    public BungeeHandler getDataHandler() {
        return this.bungeeHandler;
    }

    @Override
    public TradeGroup getGroup(Player player) {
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
        ProxiedPlayer player = getProxy().getPlayer(inviter);
        if (player == null) return null;
        return getGroup(new BungeePlayer(player));
    }

    @Override
    public Stream<TradeGroup> getGroups() {
        return this.groups.stream();
    }

    @Override
    public Stream<Server<?>> getAllServers() {
        return getProxy().getServers().values().stream().map(BungeeServer::new);
    }

    @NotNull
    public String getVersion() {
        return this.getDescription().getVersion();
    }
}
