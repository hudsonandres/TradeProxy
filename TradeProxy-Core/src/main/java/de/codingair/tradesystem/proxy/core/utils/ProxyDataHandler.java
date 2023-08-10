package de.codingair.tradesystem.proxy.core.utils;

import de.codingair.packetmanagement.utils.Direction;
import de.codingair.packetmanagement.utils.Proxy;
import de.codingair.packetmanagement.variants.bytestream.StreamDataHandler;
import de.codingair.tradesystem.proxy.core.handlers.*;
import de.codingair.tradesystem.proxy.packets.*;

public abstract class ProxyDataHandler<C> extends StreamDataHandler<Server<C>> {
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
        registerHandler(PlayerInventoryPacket.class, new PlayerInventoryPacketHandler());
        registerHandler(TradeCheckFinishPacket.class, new TradeCheckFinishPacketHandler());
        registerHandler(SynchronizePlayersPacket.class, new SynchronizePlayersPacketHandler());
        registerHandler(TradeIconUpdatePacket.class, new TradeIconUpdatePacketHandler());
        registerHandler(PlayerStatePacket.class, new PlayerStatePacketHandler());
        registerHandler(PublishSkinPacket.class, new ForwardingPacketHandler<>());
        registerHandler(TradeInitializedPacket.class, new TradeInitializedPacketHandler());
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
