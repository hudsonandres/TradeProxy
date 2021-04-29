package de.codingair.tradesystem.proxy.velocity.commands;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import de.codingair.codingapi.tools.time.Timer;
import de.codingair.packetmanagement.utils.Direction;
import de.codingair.tradesystem.proxy.core.utils.Server;
import de.codingair.tradesystem.proxy.core.utils.TradeProxy;
import de.codingair.tradesystem.proxy.packets.PlayerJoinPacket;
import de.codingair.tradesystem.proxy.packets.SynchronizePlayersPacket;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.List;

public class CProxyTradeSystem implements SimpleCommand {
    @Override
    public void execute(Invocation invocation) {
        String[] args = invocation.arguments();
        CommandSource source = invocation.source();

        if (args.length == 1) {
            if (args[0].equalsIgnoreCase("reload")) {
                Timer timer = new Timer();
                timer.start();

                source.sendMessage(Component.text("§cTrade §8» §c1/3 §7Reloading groups..."));
                TradeProxy.getPlugin().loadGroups();

                source.sendMessage(Component.text("§cTrade §8» §c2/3 §7Clearing cache of servers..."));

                SynchronizePlayersPacket packet = new SynchronizePlayersPacket();
                TradeProxy.getPlugin().getAllServers().forEach(s -> TradeProxy.getDataHandler().send(packet, s, Direction.DOWN));

                source.sendMessage(Component.text("§cTrade §8» §c2/3 §7Synchronizing with servers..."));
                TradeProxy.getPlugin().getGroups().forEach(g -> g.getAllPlayers().forEach(p -> {
                    PlayerJoinPacket joinPacket = new PlayerJoinPacket(p.getName());
                    for (Server<?> s : g.getServers()) {
                        TradeProxy.getDataHandler().send(joinPacket, s, Direction.DOWN);
                    }
                }));

                source.sendMessage(Component.text("§cTrade §8» §a3/3 §7Done §8(" + timer.result() + ")"));
                return;
            }

            if (args[0].equalsIgnoreCase("help")) {
                source.sendMessage(Component.text("§cTrade §8» §7/pts §ereload§7: Reloads all trade groups and synchronizes them with all connected servers"));
                return;
            }
        }

        source.sendMessage(Component.text("§cTrade §8» §7Unknown command. Try §e/pts help"));
    }

    @Override
    public List<String> suggest(Invocation invocation) {
        if (invocation.source().hasPermission("tradesystem.modify"))
            return new ArrayList<String>() {{
                add("reload");
                add("help");
            }};
        else return new ArrayList<>();
    }

    @Override
    public boolean hasPermission(Invocation invocation) {
        return invocation.source().hasPermission("tradesystem.modify");
    }
}
