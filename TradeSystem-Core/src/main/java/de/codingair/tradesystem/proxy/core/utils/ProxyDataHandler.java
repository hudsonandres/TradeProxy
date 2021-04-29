package de.codingair.tradesystem.proxy.core.utils;

import de.codingair.packetmanagement.DataHandler;
import de.codingair.packetmanagement.utils.Direction;
import de.codingair.packetmanagement.utils.Proxy;
import de.codingair.tradesystem.proxy.core.handlers.*;
import de.codingair.tradesystem.proxy.packets.*;

public abstract class ProxyDataHandler<C> extends DataHandler<Server<C>> {
    public ProxyDataHandler(Proxy proxy) {
        super("tradesystem", proxy);
    }

    @Override
    protected void registering() {
        for (PacketType value : PacketType.values()) {
            registerPacket(value.getPacketClass());
        }

        registerHandler(TradeInvitePacket.class, new TradeInvitePacketHandler());
        registerHandler(InviteResponsePacket.class, new InviteResponsePacketHandler());
        registerHandler(TradeItemUpdatePacket.class, new TradeItemUpdatePacketHandler());
        registerHandler(TradeStateUpdatePacket.class, new TradeStateUpdatePacketHandler());
        registerHandler(TradeMoneyUpdatePacket.class, new TradeMoneyUpdatePacketHandler());
        registerHandler(PlayerInventoryPacket.class, new PlayerInventoryPacketHandler());
        registerHandler(TradeCheckEconomyPacket.class, new TradeCheckEconomyPacketHandler());
        registerHandler(SynchronizePlayersPacket.class, new SynchronizePlayersPacketHandler());
    }

    @Override
    protected boolean isConnected(Direction direction) {
        return direction == Direction.DOWN;
    }

    @Override
    protected void send(byte[] data, Server<C> server, Direction direction) {
        server.sendData(getBackendChannel(), data);
    }

    public abstract C getBackendChannel();

    public abstract C getProxyChannel();
}
