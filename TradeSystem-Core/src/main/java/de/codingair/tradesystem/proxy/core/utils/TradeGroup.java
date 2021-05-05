package de.codingair.tradesystem.proxy.core.utils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

public class TradeGroup {
    private final Set<Server<?>> servers;

    public TradeGroup() {
        this(new HashSet<>());
    }

    public TradeGroup(Set<Server<?>> servers) {
        this.servers = servers;
    }

    public static TradeGroup singleton(Server<?> server) {
        return new TradeGroup(new HashSet<Server<?>>() {{
            add(server);
        }});
    }

    public Set<Server<?>> getServers() {
        return servers;
    }

    public Stream<Player> getAllPlayers() {
        return getServers().stream().flatMap((Function<Server<?>, Stream<Player>>) Server::getOnlinePlayers);
    }

    public boolean isInGroup(Server<?> server) {
        return this.servers.contains(server);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TradeGroup group = (TradeGroup) o;
        return servers.equals(group.servers);
    }

    @Override
    public int hashCode() {
        return Objects.hash(servers);
    }

    @Override
    public String toString() {
        return "TradeGroup{" +
                "servers=" + Arrays.toString(servers.toArray()) +
                '}';
    }
}
