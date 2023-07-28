package de.codingair.tradesystem.proxy.core.utils;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public interface Player {
    @NotNull String getName();

    @NotNull UUID getUniqueId();

    Server<?> getServer();
}
