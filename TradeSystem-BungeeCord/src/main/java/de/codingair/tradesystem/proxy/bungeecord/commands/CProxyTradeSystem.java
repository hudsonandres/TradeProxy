package de.codingair.tradesystem.proxy.bungeecord.commands;

import de.codingair.codingapi.tools.time.Timer;
import de.codingair.packetmanagement.utils.Direction;
import de.codingair.tradesystem.proxy.core.utils.Server;
import de.codingair.tradesystem.proxy.core.utils.TradeProxy;
import de.codingair.tradesystem.proxy.packets.PlayerJoinPacket;
import de.codingair.tradesystem.proxy.packets.SynchronizePlayersPacket;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.TabExecutor;

import java.util.ArrayList;

public class CProxyTradeSystem extends Command implements TabExecutor {
    public CProxyTradeSystem() {
        super("tradesystemproxy", "tradesystem.modify", "tsp");
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("reload")) {
                Timer timer = new Timer();
                timer.start();

                sender.sendMessage(TextComponent.fromLegacyText("§cTrade §8» §c1/3 §7Reloading groups..."));
                TradeProxy.getPlugin().loadGroups();

                sender.sendMessage(TextComponent.fromLegacyText("§cTrade §8» §c2/3 §7Clearing cache of servers..."));

                SynchronizePlayersPacket packet = new SynchronizePlayersPacket();
                TradeProxy.getPlugin().getAllServers().forEach(s -> TradeProxy.getDataHandler().send(packet, s, Direction.DOWN));

                sender.sendMessage(TextComponent.fromLegacyText("§cTrade §8» §c2/3 §7Synchronizing with servers..."));
                TradeProxy.getPlugin().getGroups().forEach(g -> g.getAllPlayers().forEach(p -> {
                    PlayerJoinPacket joinPacket = new PlayerJoinPacket(p.getName());
                    for (Server<?> s : g.getServers()) {
                        TradeProxy.getDataHandler().send(joinPacket, s, Direction.DOWN);
                    }
                }));

                sender.sendMessage(TextComponent.fromLegacyText("§cTrade §8» §a3/3 §7Done §8(" + timer.result() + ")"));
                return;
            }

            if (args[0].equalsIgnoreCase("help")) {
                sender.sendMessage(TextComponent.fromLegacyText("§cTrade §8» §7/tsp §ereload§7: Reloads all trade groups and synchronizes them with all connected servers"));
                return;
            }
        }

        sender.sendMessage(TextComponent.fromLegacyText("§cTrade §8» §7Unknown command. Try §e/tsp help"));
    }

    @Override
    public Iterable<String> onTabComplete(CommandSender commandSender, String[] strings) {
        if (commandSender.hasPermission("tradesystem.modify"))
            return new ArrayList<String>() {{
                add("reload");
                add("help");
            }};
        else return new ArrayList<>();
    }
}
