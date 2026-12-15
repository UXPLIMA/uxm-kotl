package com.uxplima.kotl.adapter.inbound.command;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;

import com.uxplima.kotl.adapter.inbound.ArenaChat;
import com.uxplima.kotl.adapter.inbound.ArenaMoments;
import com.uxplima.kotl.adapter.inbound.gui.LeaderboardMenu;
import com.uxplima.kotl.adapter.inbound.gui.StatsMenu;
import com.uxplima.kotl.adapter.outbound.PluginSettings;
import com.uxplima.kotl.application.JoinArena;
import com.uxplima.kotl.application.LeaveArena;
import com.uxplima.kotl.application.ReadStats;
import com.uxplima.kotl.application.message.Keys;
import com.uxplima.kotl.application.port.ArenaCatalog;
import com.uxplima.kotl.domain.Arena;
import com.uxplima.kotl.domain.BoardKind;
import com.uxplima.kotl.domain.PlayerStats;
import com.uxplima.uxmlib.board.BoardPeriod;
import com.uxplima.uxmlib.board.Leaderboard;
import com.uxplima.uxmlib.command.Sender;
import com.uxplima.uxmlib.command.annotation.PlayerNames;
import com.uxplima.uxmlib.command.annotation.SuggestUsing;
import com.uxplima.uxmlib.command.annotation.annotations.Arg;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.command.annotation.annotations.Permission;
import com.uxplima.uxmlib.command.annotation.annotations.PlayerOnly;
import com.uxplima.uxmlib.command.annotation.annotations.Subcommand;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageNames;
import com.uxplima.uxmlib.text.language.LanguageSettings;
import com.uxplima.uxmlib.text.message.Messages;

@FromConfig(value = KotlCommand.KEY, fallbackName = "kotl", description = "Play King of the Ladder")
@Permission("uxmkotl.play")
public final class KotlCommand {

    public static final String KEY = "kotl";

    private final JoinArena joinArena;
    private final LeaveArena leaveArena;
    private final ReadStats readStats;
    private final Leaderboard leaderboard;
    private final ArenaCatalog catalog;
    private final PluginSettings settings;
    private final Messages messages;
    private final ArenaChat chat;
    private final ArenaMoments moments;
    private final StatsMenu statsMenu;
    private final LeaderboardMenu leaderboardMenu;
    private final LanguageChoices languageChoices;
    private final Supplier<LanguageSettings> languageSettings;

    public KotlCommand(
            JoinArena joinArena,
            LeaveArena leaveArena,
            ReadStats readStats,
            Leaderboard leaderboard,
            ArenaCatalog catalog,
            PluginSettings settings,
            Messages messages,
            ArenaChat chat,
            ArenaMoments moments,
            StatsMenu statsMenu,
            LeaderboardMenu leaderboardMenu,
            LanguageChoices languageChoices,
            Supplier<LanguageSettings> languageSettings) {
        this.joinArena = Objects.requireNonNull(joinArena, "joinArena");
        this.leaveArena = Objects.requireNonNull(leaveArena, "leaveArena");
        this.readStats = Objects.requireNonNull(readStats, "readStats");
        this.leaderboard = Objects.requireNonNull(leaderboard, "leaderboard");
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.chat = Objects.requireNonNull(chat, "chat");
        this.moments = Objects.requireNonNull(moments, "moments");
        this.statsMenu = Objects.requireNonNull(statsMenu, "statsMenu");
        this.leaderboardMenu = Objects.requireNonNull(leaderboardMenu, "leaderboardMenu");
        this.languageChoices = Objects.requireNonNull(languageChoices, "languageChoices");
        this.languageSettings = Objects.requireNonNull(languageSettings, "languageSettings");
    }

    @Subcommand("")
    public void list(Sender sender) {
        List<Arena> arenas = catalog.all().stream().filter(Arena::enabled).toList();
        if (arenas.isEmpty()) {
            messages.send(sender.bukkit(), Keys.ARENA_LIST_EMPTY);
            return;
        }
        String names = arenas.stream().map(arena -> arena.id().value()).collect(Collectors.joining(", "));
        messages.send(sender.bukkit(), Keys.ARENA_LIST, Text.placeholder("arenas", names));
    }

    @FromConfig(value = "join", fallbackName = "join", description = "Enter an arena")
    @PlayerOnly
    public void join(Sender sender, @Arg("arena") @SuggestUsing(ArenaSuggestions.KEY) String arena) {
        Player player = sender.player().orElseThrow();
        switch (joinArena.run(player.getUniqueId(), player.getName(), arena)) {
            case JoinArena.Outcome.Joined joined ->
                moments.fire(
                        player,
                        joined.arena().id(),
                        settings.current().effects().joined(),
                        Text.placeholder("arena", joined.arena().displayName()));
            case JoinArena.Outcome.UnknownArena unknown ->
                messages.send(player, Keys.UNKNOWN_ARENA, Text.placeholder("arena", unknown.requested()));
            case JoinArena.Outcome.Disabled disabled ->
                messages.send(
                        player,
                        Keys.ARENA_DISABLED,
                        Text.placeholder("arena", disabled.arena().displayName()));
            case JoinArena.Outcome.AlreadyPlaying playing ->
                messages.send(
                        player,
                        Keys.ALREADY_PLAYING,
                        Text.placeholder("arena", playing.arena().value()));
        }
    }

    @FromConfig(value = "leave", fallbackName = "leave", description = "Leave the arena you are in")
    @PlayerOnly
    public void leave(Sender sender) {
        Player player = sender.player().orElseThrow();
        switch (leaveArena.run(player.getUniqueId(), LeaveArena.Exit.TO_EXIT)) {
            case LeaveArena.Outcome.Left left -> {
                left.reign()
                        .ifPresent(ended -> moments.fire(
                                player,
                                left.arena().id(),
                                settings.current().effects().dethroned(),
                                Text.placeholder("time", chat.time(ended.held()))));
                moments.fire(
                        player,
                        left.arena().id(),
                        settings.current().effects().left(),
                        Text.placeholder("arena", left.arena().displayName()));
            }
            case LeaveArena.Outcome.NotPlaying ignored -> messages.send(player, Keys.NOT_PLAYING);
        }
    }

    @FromConfig(value = "stats", fallbackName = "stats", description = "Your own record")
    public void stats(Sender sender) {
        Player player = sender.player().orElse(null);
        if (player == null) {
            messages.send(sender.bukkit(), Keys.PLAYER_ONLY);
            return;
        }
        statsMenu.open(player);
        writeSummary(player, readStats.of(player.getUniqueId(), player.getName()));
    }

    @FromConfig(value = "top", fallbackName = "top", description = "The best players")
    public void top(
            Sender sender,
            @Arg(value = "board", optional = true, def = "") @SuggestUsing(BoardSuggestions.BOARD) String board,
            @Arg(value = "period", optional = true, def = "") @SuggestUsing(BoardSuggestions.PERIOD) String period) {
        Player player = sender.player().orElse(null);
        if (player != null && board.isBlank()) {
            leaderboardMenu.open(player);
            return;
        }
        String boardWord = board.isBlank() ? BoardKind.HELD.word() : board.toLowerCase(Locale.ROOT);
        String periodWord = period.isBlank() ? BoardPeriod.ALLTIME.word() : period.toLowerCase(Locale.ROOT);
        Optional<BoardKind> kind = BoardKind.byWord(boardWord);
        Optional<BoardPeriod> when = BoardPeriod.byWord(periodWord);
        if (kind.isEmpty() || when.isEmpty()) {
            messages.send(
                    sender.bukkit(),
                    Keys.TOP_UNKNOWN,
                    Text.placeholder("board", boardWord),
                    Text.placeholder("period", periodWord));
            return;
        }
        writeTop(sender.bukkit(), kind.get(), when.get());
    }

    private void writeSummary(Player player, PlayerStats stats) {
        messages.send(
                player,
                Keys.STATS_SUMMARY,
                Text.placeholder("total", chat.time(stats.totalHeld())),
                Text.placeholder("longest", chat.time(stats.longestReign())),
                Text.placeholder("claims", String.valueOf(stats.claims())),
                Text.placeholder("kills", String.valueOf(stats.kills())));
    }

    private void writeTop(CommandSender sender, BoardKind board, BoardPeriod period) {
        List<Leaderboard.Row> rows = IntStream.rangeClosed(
                        1, settings.current().leaderboard().size())
                .mapToObj(place -> leaderboard.at(board.board(), period, place))
                .flatMap(Optional::stream)
                .toList();
        if (rows.isEmpty()) {
            messages.send(sender, Keys.TOP_EMPTY);
            return;
        }
        messages.send(
                sender,
                Keys.TOP_HEADER,
                Text.component("board", messages.render(sender, boardName(board))),
                Text.component("period", messages.render(sender, periodName(period))));
        for (int place = 0; place < rows.size(); place++) {
            Leaderboard.Row row = rows.get(place);
            messages.send(
                    sender,
                    Keys.TOP_LINE,
                    Text.placeholder("rank", String.valueOf(place + 1)),
                    Text.placeholder("player", row.name()),
                    Text.placeholder(
                            "score",
                            board.isTime()
                                    ? chat.time(java.time.Duration.ofMillis(row.score()))
                                    : String.valueOf(row.score())));
        }
    }

    private static Keys boardName(BoardKind board) {
        return switch (board) {
            case HELD -> Keys.BOARD_HELD;
            case LONGEST -> Keys.BOARD_LONGEST;
            case CLAIMS -> Keys.BOARD_CLAIMS;
            case KILLS -> Keys.BOARD_KILLS;
        };
    }

    private static Keys periodName(BoardPeriod period) {
        return switch (period) {
            case ALLTIME -> Keys.PERIOD_ALLTIME;
            case MONTHLY -> Keys.PERIOD_MONTHLY;
            case WEEKLY -> Keys.PERIOD_WEEKLY;
            case DAILY -> Keys.PERIOD_DAILY;
        };
    }

    @FromConfig(
            value = "lang",
            fallbackName = "lang",
            description = "Say what language this player reads, and what else this server has")
    @Permission("uxmkotl.language")
    @PlayerOnly
    public void language(Sender sender) {
        Player player = languagePlayer(sender);
        messages.send(
                player,
                Keys.LANGUAGE_CURRENT,
                Text.placeholder("language", LanguageNames.of(messages.localeOf(player))));
        messages.send(player, Keys.LANGUAGE_CHOICES, Text.component("languages", availableLanguages(player)));
    }

    @FromConfig(
            value = "lang-set",
            fallbackName = "lang set",
            description = "Read this plugin in one language, whatever the client is set to")
    @Permission("uxmkotl.language")
    @PlayerOnly
    public void setLanguage(Sender sender, @Arg("language") @SuggestUsing(LanguageSuggestions.KEY) String language) {
        Player player = languagePlayer(sender);
        if (refusedBecauseForced(player)) {
            return;
        }
        Optional<Locale> wanted = languageChoices.parse(language);
        if (wanted.isEmpty()) {
            messages.send(
                    player,
                    Keys.LANGUAGE_UNKNOWN,
                    Text.placeholder("input", language),
                    Text.component("languages", availableLanguages(player)));
            return;
        }
        Locale locale = wanted.get();
        if (locale.equals(messages.localeOf(player))) {
            messages.send(player, Keys.LANGUAGE_ALREADY, Text.placeholder("language", LanguageNames.of(locale)));
            return;
        }
        languageChoices.choose(player.getUniqueId(), locale);
        messages.send(player, Keys.LANGUAGE_CHANGED, Text.placeholder("language", LanguageNames.of(locale)));
    }

    @FromConfig(
            value = "lang-reset",
            fallbackName = "lang reset",
            description = "Follow the client again, as a player who never chose anything does")
    @Permission("uxmkotl.language")
    @PlayerOnly
    public void resetLanguage(Sender sender) {
        Player player = languagePlayer(sender);
        if (refusedBecauseForced(player)) {
            return;
        }
        languageChoices.reset(player.getUniqueId());
        messages.send(player, Keys.LANGUAGE_RESET);
    }

    @FromConfig(
            value = "lang-set-player",
            fallbackName = "lang set-player",
            description = "Set the language another player reads")
    @Permission("uxmkotl.admin.language")
    public void setLanguageOf(
            Sender sender,
            @Arg("player") @SuggestUsing(PlayerNames.KEY) String name,
            @Arg("language") @SuggestUsing(LanguageSuggestions.KEY) String language) {
        anotherPlayer().set(sender.bukkit(), name, language);
    }

    @FromConfig(
            value = "lang-reset-player",
            fallbackName = "lang reset-player",
            description = "Clear the language another player chose")
    @Permission("uxmkotl.admin.language")
    public void resetLanguageOf(Sender sender, @Arg("player") @SuggestUsing(PlayerNames.KEY) String name) {
        anotherPlayer().reset(sender.bukkit(), name);
    }

    private LanguageOfAnotherPlayer anotherPlayer() {
        return new LanguageOfAnotherPlayer(
                messages, languageChoices, () -> languageSettings.get().forcedLocale());
    }

    private Component availableLanguages(Player player) {
        Component separator = messages.render(player, Keys.LANGUAGE_SEPARATOR);
        return Component.join(
                JoinConfiguration.separator(separator),
                languageChoices.available().stream()
                        .map(locale -> Component.text(LanguageNames.of(locale)))
                        .toList());
    }

    private boolean refusedBecauseForced(Player player) {
        Optional<Locale> forced = languageSettings.get().forcedLocale();
        if (forced.isEmpty()) {
            return false;
        }
        messages.send(player, Keys.LANGUAGE_FORCED, Text.placeholder("language", LanguageNames.of(forced.get())));
        return true;
    }

    private Player languagePlayer(Sender sender) {
        if (sender.bukkit() instanceof Player player) {
            return player;
        }
        throw new IllegalStateException(
                "a player-only command reached a " + sender.bukkit().getClass());
    }
}
