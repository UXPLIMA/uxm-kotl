package com.uxplima.kotl.adapter.outbound;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.kotl.adapter.outbound.economy.KotlWallet;
import com.uxplima.kotl.domain.MoneyGrant;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class WalletCoins implements ConfiguredRewards.Coins {

    private static final long HOP_TIMEOUT_SECONDS = 5;

    private final Server server;
    private final Scheduler scheduler;
    private final KotlWallet wallet;
    private final Logger logger;

    public WalletCoins(Server server, Scheduler scheduler, KotlWallet wallet, Logger logger) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.wallet = Objects.requireNonNull(wallet, "wallet");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @Override
    public boolean pay(UUID player, MoneyGrant grant) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(grant, "grant");
        @Nullable Player online = server.getPlayer(player);
        if (online == null) {
            return false;
        }
        if (server.isOwnedByCurrentRegion(online)) {
            return deposit(online, grant);
        }
        CompletableFuture<Boolean> answer = new CompletableFuture<>();
        scheduler.entity(online, () -> answer.complete(deposit(online, grant)));
        return waitFor(answer, player);
    }

    private boolean deposit(Player online, MoneyGrant grant) {
        try {
            return wallet.deposit(online, grant.backend(), grant.amount().doubleValue());
        } catch (RuntimeException economyFailed) {
            logger.warn("The {} economy threw while paying {}", grant.backend(), online.getName(), economyFailed);
            return false;
        }
    }

    private boolean waitFor(CompletableFuture<Boolean> answer, UUID player) {
        try {
            return answer.get(HOP_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return false;
        } catch (ExecutionException | TimeoutException failed) {
            logger.warn("A reward could not be paid to {} in time, so nothing was paid.", player, failed);
            return false;
        }
    }
}
