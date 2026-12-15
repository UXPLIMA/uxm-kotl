package com.uxplima.kotl.bootstrap;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import com.uxplima.kotl.adapter.EditingArenas;
import com.uxplima.kotl.adapter.ValueNames;
import com.uxplima.kotl.adapter.inbound.ArenaChat;
import com.uxplima.kotl.adapter.inbound.ArenaMoments;
import com.uxplima.kotl.adapter.inbound.command.AdminCommand;
import com.uxplima.kotl.adapter.inbound.command.ArenaSuggestions;
import com.uxplima.kotl.adapter.inbound.command.BoardSuggestions;
import com.uxplima.kotl.adapter.inbound.command.KotlCommand;
import com.uxplima.kotl.adapter.inbound.command.LanguageSuggestions;
import com.uxplima.kotl.adapter.inbound.command.PieceSuggestions;
import com.uxplima.kotl.adapter.inbound.command.WorldSuggestions;
import com.uxplima.kotl.adapter.inbound.gui.ArenaEditorMenu;
import com.uxplima.kotl.adapter.inbound.gui.ArenaListMenu;
import com.uxplima.kotl.adapter.inbound.gui.ArenaMenus;
import com.uxplima.kotl.adapter.inbound.gui.LeaderboardMenu;
import com.uxplima.kotl.adapter.inbound.gui.StatsMenu;
import com.uxplima.kotl.adapter.inbound.gui.Windows;
import com.uxplima.kotl.adapter.inbound.listener.ArenaDeathKeepsEverything;
import com.uxplima.kotl.adapter.inbound.listener.ArenaMoveListener;
import com.uxplima.kotl.adapter.inbound.listener.ArenaSessionListener;
import com.uxplima.kotl.adapter.inbound.listener.LanguageListener;
import com.uxplima.kotl.adapter.inbound.listener.MarkListener;
import com.uxplima.kotl.adapter.outbound.ArenaParticles;
import com.uxplima.kotl.adapter.outbound.BukkitArenaGateway;
import com.uxplima.kotl.adapter.outbound.ConfiguredRewards;
import com.uxplima.kotl.adapter.outbound.FileArenaCatalog;
import com.uxplima.kotl.adapter.outbound.KnockbackStick;
import com.uxplima.kotl.adapter.outbound.KnockbackStickView;
import com.uxplima.kotl.adapter.outbound.KotlBoardText;
import com.uxplima.kotl.adapter.outbound.KotlPlaceholders;
import com.uxplima.kotl.adapter.outbound.PluginHealth;
import com.uxplima.kotl.adapter.outbound.PluginSettings;
import com.uxplima.kotl.adapter.outbound.SelectionOutline;
import com.uxplima.kotl.adapter.outbound.SqlPlayerStatsRepository;
import com.uxplima.kotl.adapter.outbound.WalletCoins;
import com.uxplima.kotl.adapter.outbound.economy.KotlWallet;
import com.uxplima.kotl.adapter.outbound.economy.ServerCurrencies;
import com.uxplima.kotl.application.ArenaMarks;
import com.uxplima.kotl.application.ArenaSessions;
import com.uxplima.kotl.application.ClaimCrown;
import com.uxplima.kotl.application.EditArena;
import com.uxplima.kotl.application.EndReign;
import com.uxplima.kotl.application.JoinArena;
import com.uxplima.kotl.application.LeaveArena;
import com.uxplima.kotl.application.ReadStats;
import com.uxplima.kotl.application.RecordKill;
import com.uxplima.kotl.application.ReignBoards;
import com.uxplima.kotl.application.StatsLedger;
import com.uxplima.kotl.application.message.Keys;
import com.uxplima.kotl.domain.ArenaId;
import com.uxplima.kotl.domain.BoardKind;
import com.uxplima.kotl.domain.MoneyGrant;
import com.uxplima.uxmlib.bedrock.BedrockDetector;
import com.uxplima.uxmlib.bedrock.BedrockScreen;
import com.uxplima.uxmlib.board.BoardAnswers;
import com.uxplima.uxmlib.board.BoardPeriod;
import com.uxplima.uxmlib.board.BoardPresence;
import com.uxplima.uxmlib.board.BoardRecorder;
import com.uxplima.uxmlib.board.Leaderboard;
import com.uxplima.uxmlib.board.SqlBoardStore;
import com.uxplima.uxmlib.board.Standings;
import com.uxplima.uxmlib.command.annotation.AnnotatedCommands;
import com.uxplima.uxmlib.command.annotation.CommandLine;
import com.uxplima.uxmlib.command.annotation.CommandMessages;
import com.uxplima.uxmlib.command.annotation.ConfiguredCommands;
import com.uxplima.uxmlib.command.annotation.ParamResolvers;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.common.Log;
import com.uxplima.uxmlib.config.ClasspathFiles;
import com.uxplima.uxmlib.content.ContentHooks;
import com.uxplima.uxmlib.content.Operands;
import com.uxplima.uxmlib.gui.CatalogueWords;
import com.uxplima.uxmlib.gui.Guis;
import com.uxplima.uxmlib.gui.input.PlayerInput;
import com.uxplima.uxmlib.gui.style.MenuSoundsFile;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderExpansions;
import com.uxplima.uxmlib.hook.placeholder.PlaceholderRegistry;
import com.uxplima.uxmlib.item.HeldItemGuard;
import com.uxplima.uxmlib.menu.MenuBasics;
import com.uxplima.uxmlib.menu.Menus;
import com.uxplima.uxmlib.menu.binding.MenuBindings;
import com.uxplima.uxmlib.menu.binding.MenuPlaceholders;
import com.uxplima.uxmlib.menu.render.ItemRenderer;
import com.uxplima.uxmlib.menu.render.MenuRenderer;
import com.uxplima.uxmlib.menu.runtime.MenuListener;
import com.uxplima.uxmlib.packet.item.ItemViews;
import com.uxplima.uxmlib.scheduler.PaperScheduler;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.storage.migration.MigrationResources;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sql.StorageCopy;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.storage.sync.DataSynchronizer;
import com.uxplima.uxmlib.storage.sync.DataSynchronizers;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.language.FilePlayerLanguages;
import com.uxplima.uxmlib.text.language.LanguageChoices;
import com.uxplima.uxmlib.text.language.LanguageFileUpdates;
import com.uxplima.uxmlib.text.language.LanguageResolver;
import com.uxplima.uxmlib.text.language.LanguageServices;
import com.uxplima.uxmlib.text.language.Languages;
import com.uxplima.uxmlib.text.message.LocaleSource;
import com.uxplima.uxmlib.text.message.MessageCatalog;
import com.uxplima.uxmlib.text.message.MessageKey;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import com.uxplima.uxmlib.text.style.Theme;
import com.uxplima.uxmlib.text.style.ThemeFiles;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurateException;

final class PluginModule {

    private static final String THEME_FOLDER = "uxmTheme";

    private boolean placeholdersPublished;

    private static final String MESSAGES = "messages";

    private static final String MIGRATIONS = "db/migration";
    private static final String ARENAS = "arenas";

    private static final String MENUS = "menus";

    private record Window(String id, int rows) {}

    private static final List<Window> WINDOWS = List.of(
            new Window(StatsMenu.MENU, 3),
            new Window(LeaderboardMenu.MENU, 6),
            new Window(ArenaListMenu.MENU, 3),
            new Window(ArenaEditorMenu.MENU, 4));

    private final JavaPlugin plugin;
    private final PluginSettings settings;

    private @Nullable Database database;
    private com.uxplima.uxmlib.storage.sql.@org.jspecify.annotations.Nullable StorageSettings storageOpened;

    private @Nullable DataSynchronizer sync;

    private @Nullable Runnable unpublish;

    private @Nullable Styler styler;

    private KotlWallet buildWallet() {
        return new KotlWallet(ServerCurrencies.of(
                plugin.getName(), settings.current().economy().treasuryWait(), System.getLogger(plugin.getName())));
    }

    private void reportUnpayableRewards(KotlWallet wallet) {
        report(wallet, "rewards.claim", settings.current().rewards().claim());
        report(wallet, "rewards.kill", settings.current().rewards().kill());
    }

    private void report(KotlWallet wallet, String setting, PluginSettings.Payout payout) {
        for (MoneyGrant grant : payout.money()) {
            wallet.problemWith(grant.backend())
                    .ifPresent(problem -> plugin.getSLF4JLogger().warn("{} {}", setting, problem));
        }
    }

    private static final java.text.DecimalFormat MONEY =
            new java.text.DecimalFormat("#,##0.00", java.text.DecimalFormatSymbols.getInstance(java.util.Locale.ROOT));

    private @Nullable Messages messages;

    private @Nullable FilePlayerLanguages store;

    private @Nullable LanguageResolver resolver;

    private @Nullable Languages languages;

    private com.uxplima.uxmlib.scheduler.@Nullable TaskHandle saveTask;

    private com.uxplima.uxmlib.scheduler.@Nullable TaskHandle boardTask;

    private static final java.time.Duration SAVE_PERIOD = java.time.Duration.ofMinutes(5L);

    private static final java.time.Duration LANGUAGE_WATCH = java.time.Duration.ofSeconds(1L);

    private @Nullable ItemViews itemViews;

    private @Nullable Menus menus;
    private @Nullable MenuListener menuClicks;
    private @Nullable Windows windows;
    private @Nullable ArenaParticles particles;
    private @Nullable SelectionOutline outline;
    private @Nullable ArenaSessions sessions;
    private @Nullable BukkitArenaGateway gateway;

    PluginModule(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        Path dataFolder = plugin.getDataFolder().toPath();
        extractDefaults(dataFolder);
        this.settings = new PluginSettings(dataFolder.resolve("config.conf"));
    }

    void wire() {
        Operands.readingSkills(ContentHooks.skillLevels(plugin.getServer()));
        Path dataFolder = plugin.getDataFolder().toPath();
        Server server = plugin.getServer();
        Scheduler scheduler = new PaperScheduler(plugin);
        this.languages = readLanguages();
        reportLanguageProblems();

        FilePlayerLanguages chosen =
                FilePlayerLanguages.loadedFrom(plugin.getDataFolder().toPath().resolve("languages.conf"));
        this.store = chosen;

        LanguageResolver languageResolver =
                new LanguageResolver(() -> settings.current().language(), chosen, LanguageServices::registered);
        this.resolver = languageResolver;
        LanguageChoices languageChoices = new LanguageChoices(
                this::foundLocales, languageResolver, settings.current().language());

        Messages messages = buildMessages(languageResolver);
        this.messages = messages;
        settings.afterReload(this::reloadMessages);
        Guis.install(plugin, scheduler);

        Database openDatabase = openDatabase();
        this.database = openDatabase;
        DataSynchronizer sync = DataSynchronizers.forStore(
                settings.current().storage(),
                openDatabase,
                scheduler,
                settings.current().syncEvery());
        this.sync = sync;
        SqlPlayerStatsRepository repository = new SqlPlayerStatsRepository(
                openDatabase, settings.current().storage().table("stats"), scheduler, plugin.getSLF4JLogger(), sync);
        repository.loadAll();
        java.time.Clock boardClock = java.time.Clock.systemUTC();
        SqlBoardStore boardRepository = new SqlBoardStore(
                openDatabase,
                settings.current().storage().table("board"),
                settings.current().storage().table("name"),
                plugin.getLogger());
        Leaderboard board = new Leaderboard(
                boardRepository,
                java.util.Arrays.stream(BoardKind.values())
                        .map(BoardKind::board)
                        .toList(),
                this::nameOf,
                () -> settings.current().leaderboard(),
                boardClock);
        Standings standings = new Standings(boardRepository, board);
        BoardRecorder recorder = new BoardRecorder(boardRepository, board, standings, scheduler::async, boardClock);
        BoardPresence presence = new BoardPresence(standings, boardRepository);
        plugin.getServer().getPluginManager().registerEvents(presence, plugin);
        presence.loadOnline(plugin.getServer().getOnlinePlayers(), scheduler::async);
        ReignBoards reignBoards = new ReignBoards(recorder::add, player -> {
            boardRepository.erase(player);
            if (standings.loaded(player)) {
                standings.load(player);
            }
            board.refresh();
        });

        FileArenaCatalog catalog = new FileArenaCatalog(dataFolder.resolve(ARENAS), plugin.getSLF4JLogger());
        ArenaSessions liveSessions = new ArenaSessions();
        this.sessions = liveSessions;

        InstantSource clock = InstantSource.system();
        StatsLedger ledger = new StatsLedger(repository, reignBoards);
        KnockbackStick stick = new KnockbackStick(settings, messages);
        plugin.getServer().getPluginManager().registerEvents(new HeldItemGuard(stick::isStick), plugin);
        BukkitArenaGateway arenaGateway = new BukkitArenaGateway(server, scheduler, stick);
        this.gateway = arenaGateway;

        KotlWallet wallet = buildWallet();
        reportUnpayableRewards(wallet);
        ArenaMoments moments = new ArenaMoments(server, scheduler, liveSessions, messages, wallet, styler());
        ConfiguredRewards rewards = new ConfiguredRewards(
                settings,
                new WalletCoins(server, scheduler, wallet, plugin.getSLF4JLogger()),
                command -> server.dispatchCommand(server.getConsoleSender(), command),
                scheduler,
                (player, grant) -> {
                    Player paid = server.getPlayer(player);
                    if (paid == null) {
                        return;
                    }
                    scheduler.entity(
                            paid,
                            () -> moments.fire(
                                    paid,
                                    settings.current().effects().paid(),
                                    Text.placeholder("amount", MONEY.format(grant.amount()) + " " + grant.backend())));
                },
                plugin.getSLF4JLogger());

        EndReign endReign = new EndReign(liveSessions, ledger, clock);
        ReadStats readStats = new ReadStats(repository);
        ArenaChat chat = new ArenaChat(server, liveSessions, messages);

        ArenaParticles arenaParticles =
                new ArenaParticles(server, scheduler, catalog, liveSessions, settings, plugin.getSLF4JLogger());
        this.particles = arenaParticles;
        arenaParticles.install();
        catalog.onChange(() -> scheduler.global(arenaParticles::install));

        EditingArenas editing = new EditingArenas();
        SelectionOutline selectionOutline = new SelectionOutline(server, scheduler, editing, catalog, settings);
        editing.watch(selectionOutline::follow);
        this.outline = selectionOutline;

        registerListeners(liveSessions, catalog, arenaGateway, endReign, ledger, rewards, chat, moments);
        registerCommands(
                dataFolder,
                scheduler,
                catalog,
                liveSessions,
                arenaGateway,
                endReign,
                readStats,
                board,
                messages,
                chat,
                moments,
                arenaParticles,
                editing,
                languageChoices,
                ledger);
        plugin.getServer().getPluginManager().registerEvents(new LanguageListener(languageResolver), plugin);
        this.saveTask = scheduler.asyncTimer(SAVE_PERIOD, SAVE_PERIOD, handle -> saveChoices());
        ItemViews views = new ItemViews(plugin, scheduler, new KnockbackStickView(stick, this::languageOf, viewer -> {
            Player online = plugin.getServer().getPlayer(viewer);
            return online == null ? null : online.getName();
        }));
        views.followLanguage(holder -> messages.localeOf(holder).toLanguageTag(), LANGUAGE_WATCH);
        views.install();
        this.itemViews = views;
        this.boardTask = scheduler.asyncTimer(
                java.time.Duration.ZERO, settings.current().leaderboard().refresh(), handle -> board.refresh());
        KotlBoardText boardText = new KotlBoardText((key, reader, values) -> wordFor(
                messages, key, reader == null ? null : plugin.getServer().getOfflinePlayer(reader), values));
        registerPlaceholders(
                liveSessions,
                readStats,
                clock,
                new BoardAnswers(
                        board,
                        standings,
                        boardText,
                        () -> settings.current().leaderboard().emptyHead()),
                boardText);
    }

    private String nameOf(java.util.UUID player) {
        String name = plugin.getServer().getOfflinePlayer(player).getName();
        return name == null ? player.toString() : name;
    }

    private void registerListeners(
            ArenaSessions liveSessions,
            FileArenaCatalog catalog,
            BukkitArenaGateway arenaGateway,
            EndReign endReign,
            StatsLedger ledger,
            ConfiguredRewards rewards,
            ArenaChat chat,
            ArenaMoments moments) {
        InstantSource clock = InstantSource.system();
        LeaveArena leaveArena = new LeaveArena(liveSessions, arenaGateway, endReign);
        ClaimCrown claimCrown = new ClaimCrown(liveSessions, ledger, rewards, clock);
        RecordKill recordKill = new RecordKill(liveSessions, ledger, rewards, endReign);

        plugin.getServer().getPluginManager().registerEvents(arenaGateway, plugin);
        plugin.getServer()
                .getPluginManager()
                .registerEvents(
                        new ArenaMoveListener(
                                liveSessions,
                                catalog,
                                new JoinArena(catalog, liveSessions, arenaGateway),
                                claimCrown,
                                endReign,
                                leaveArena,
                                arenaGateway,
                                settings,
                                chat,
                                moments),
                        plugin);
        plugin.getServer()
                .getPluginManager()
                .registerEvents(
                        new ArenaSessionListener(liveSessions, leaveArena, recordKill, settings, moments), plugin);
        plugin.getServer()
                .getPluginManager()
                .registerEvents(new ArenaDeathKeepsEverything(liveSessions::isPlaying), plugin);
    }

    private void registerCommands(
            Path dataFolder,
            Scheduler scheduler,
            FileArenaCatalog catalog,
            ArenaSessions liveSessions,
            BukkitArenaGateway arenaGateway,
            EndReign endReign,
            ReadStats readStats,
            Leaderboard board,
            Messages messages,
            ArenaChat chat,
            ArenaMoments moments,
            ArenaParticles arenaParticles,
            EditingArenas editing,
            LanguageChoices languageChoices,
            StatsLedger ledger) {
        MenuBindings bindings = new MenuBindings();
        Windows openWindows = buildWindows(scheduler, bindings, messages);

        StatsMenu statsMenu = new StatsMenu(bindings, openWindows, readStats, chat);
        LeaderboardMenu leaderboardMenu = new LeaderboardMenu(bindings, openWindows, readStats, settings);

        EditArena editArena = new EditArena(catalog);
        ArenaMarks marks = new ArenaMarks();
        PlayerInput playerInput = new PlayerInput(plugin);
        playerInput.install();
        ArenaListMenu arenaList =
                new ArenaListMenu(bindings, openWindows, catalog, editArena, liveSessions, playerInput, messages);
        ArenaEditorMenu editor = new ArenaEditorMenu(bindings, openWindows, editArena, marks, arenaList, messages);
        arenaList.editorOpensWith(editor::open);
        readWindows();
        for (String unanswered : bindings.validate(openWindows.specs())) {
            plugin.getSLF4JLogger().warn("A window file names '{}', and nothing answers it.", unanswered);
        }
        ArenaMenus menus = new ArenaMenus() {
            @Override
            public void openList(Player player) {
                editing.clear(player.getUniqueId());
                arenaList.open(player);
            }

            @Override
            public void openEditor(Player player, String arenaId) {
                if (ArenaId.isValid(arenaId)) {
                    editing.editing(player.getUniqueId(), new ArenaId(arenaId));
                }
                editor.open(player, arenaId);
            }
        };
        plugin.getServer()
                .getPluginManager()
                .registerEvents(new MarkListener(marks, editArena, editor, messages), plugin);

        ConfiguredCommands commands = ConfiguredCommands.load(dataFolder.resolve("commands.conf"));
        ParamResolvers resolvers = ParamResolvers.withDefaults()
                .messages(CommandMessages.fromCatalogue(messages))
                .replacer(FromConfig.class, commands.replacer())
                .suggestions(LanguageSuggestions.KEY, new LanguageSuggestions(languageChoices))
                .suggestions(ArenaSuggestions.KEY, new ArenaSuggestions(catalog))
                .suggestions(PieceSuggestions.KEY, new PieceSuggestions())
                .suggestions(
                        BoardSuggestions.BOARD,
                        new BoardSuggestions(() -> java.util.Arrays.stream(BoardKind.values())
                                .map(BoardKind::word)
                                .toList()))
                .suggestions(
                        BoardSuggestions.PERIOD,
                        new BoardSuggestions(() -> settings.current().leaderboard().periods().stream()
                                .sorted()
                                .map(BoardPeriod::word)
                                .toList()))
                .suggestions(WorldSuggestions.KEY, new WorldSuggestions(plugin.getServer()));

        if (commands.isEnabled(KotlCommand.KEY, "kotl")) {
            AnnotatedCommands.register(
                    plugin,
                    new KotlCommand(
                            new JoinArena(catalog, liveSessions, arenaGateway),
                            new LeaveArena(liveSessions, arenaGateway, endReign),
                            readStats,
                            board,
                            catalog,
                            settings,
                            messages,
                            chat,
                            moments,
                            statsMenu,
                            leaderboardMenu,
                            languageChoices,
                            () -> settings.current().language()),
                    resolvers,
                    scheduler);
        }
        if (commands.isEnabled(AdminCommand.KEY, "uxmkotl")) {
            AnnotatedCommands.register(
                    plugin,
                    new AdminCommand(
                            catalog,
                            editArena,
                            menus,
                            liveSessions,
                            () -> reloadEverything(catalog, arenaParticles),
                            messages,
                            plugin.getPluginMeta().getVersion(),
                            scheduler,
                            this::healthChecks,
                            ledger),
                    resolvers,
                    scheduler);
        }
    }

    private Windows buildWindows(Scheduler scheduler, MenuBindings bindings, Messages messages) {
        MenuRenderer renderer = new MenuRenderer(
                new ItemRenderer(
                        new CatalogueWords(messages, styler()), () -> styler().theme(), bindings.placeholders()),
                bindings.conditions());
        Menus engine = Menus.builder(renderer, scheduler, bindings.lists())
                .openRegistries(bindings.actions(), bindings.conditions())
                .bedrock(BedrockDetector.forServer(plugin.getServer()), BedrockScreen.forServer(plugin.getServer()))
                .build();
        this.menus = engine;
        MenuBasics.register(bindings, engine);
        MenuPlaceholders.registerPaging(bindings.placeholders());
        MenuSoundsFile menuSounds =
                MenuSoundsFile.read(plugin.getDataFolder().toPath().resolve("config.conf"), "menu.sounds");
        settings.afterReload(menuSounds::reload);
        MenuListener clicks = MenuListener.builder(
                        renderer, bindings.actions(), bindings.conditions(), scheduler, plugin)
                .feedback(menuSounds)
                .build();
        clicks.install();
        this.menuClicks = clicks;

        Windows openWindows =
                new Windows(engine, messages, plugin.getDataFolder().toPath(), Log.of(plugin.getLogger()));
        this.windows = openWindows;
        return openWindows;
    }

    private void readWindows() {
        Windows open = windows;
        if (open == null) {
            return;
        }
        for (Window window : WINDOWS) {
            open.read(window.id(), window.rows());
        }
    }

    private void reloadEverything(FileArenaCatalog catalog, ArenaParticles arenaParticles) {
        settings.reload();
        catalog.reload();
        readWindows();
        arenaParticles.install();
    }

    private Optional<Locale> languageOf(UUID viewer) {
        ItemViews views = itemViews;
        return views == null ? Optional.empty() : views.languageOf(viewer).map(Locale::forLanguageTag);
    }

    private void registerPlaceholders(
            ArenaSessions liveSessions,
            ReadStats readStats,
            InstantSource clock,
            BoardAnswers boards,
            KotlBoardText boardText) {
        this.unpublish = PlaceholderExpansions.registered(
                        KotlPlaceholders.IDENTIFIER,
                        new PlaceholderRegistry()
                                .fallback(new KotlPlaceholders(liveSessions, readStats, clock, boards, boardText)),
                        "UXPLIMA",
                        plugin.getPluginMeta().getVersion())
                .orElse(null);
        this.placeholdersPublished = unpublish != null;
    }

    private java.util.List<com.uxplima.uxmlib.health.HealthCheck> healthChecks() {
        Database opened = this.database;
        com.uxplima.uxmlib.storage.sql.StorageSettings openedWith = this.storageOpened;
        Windows open = this.windows;
        return java.util.List.of(
                PluginHealth.storage(
                        () -> opened != null && opened.ping(),
                        () -> opened == null || openedWith == null ? "not open" : openedWith.describe(opened)),
                PluginHealth.windows(() -> open == null ? 0 : open.specs().size()),
                PluginHealth.placeholders(() -> placeholdersPublished));
    }

    private static String wordFor(
            Messages messages, Keys key, @Nullable OfflinePlayer viewer, java.util.Map<String, String> values) {
        Player online = viewer == null ? null : viewer.getPlayer();
        Audience reader = online == null ? Audience.empty() : online;
        net.kyori.adventure.text.minimessage.tag.resolver.TagResolver[] filled = values.entrySet().stream()
                .map(entry -> Text.placeholder(entry.getKey(), entry.getValue()))
                .toArray(net.kyori.adventure.text.minimessage.tag.resolver.TagResolver[]::new);
        return PlainTextComponentSerializer.plainText().serialize(messages.render(reader, key, filled));
    }

    private void takeThePlaceholdersDown() {
        if (unpublish != null) {
            unpublish.run();
            unpublish = null;
        }
    }

    void shutdown() {
        Operands.forgetEverything();
        takeThePlaceholdersDown();
        if (saveTask != null) {
            saveTask.cancel();
            saveTask = null;
        }
        if (boardTask != null) {
            boardTask.cancel();
            boardTask = null;
        }
        if (itemViews != null) {
            itemViews.uninstall();
            itemViews = null;
        }
        saveChoices();
        if (menuClicks != null) {
            menuClicks.uninstall();
            menuClicks = null;
        }
        if (menus != null) {
            menus.shutdown();
            menus = null;
        }
        if (particles != null) {
            particles.close();
        }
        if (outline != null) {
            outline.close();
        }
        if (sessions != null && gateway != null) {
            sessions.everyone().forEach(member -> gateway.release(member.player(), member.arena(), true));
        }
        Guis.uninstall();
        if (sync != null) {
            sync.close();
            sync = null;
        }
        if (database != null) {
            database.close();
        }
    }

    private Database openDatabase() {
        StorageSettings storage = settings.current().storage();
        Database opened = storage.open(plugin.getDataFolder().toPath(), plugin.getName());
        this.storageOpened = storage;
        Consumer<Database> migrate = into -> storage.migrate(
                into, MigrationResources.loadRequired(getClass().getClassLoader(), MIGRATIONS), "stats");
        StorageCopy.atStart(storage, plugin.getDataFolder().toPath(), migrate, opened);
        return opened;
    }

    private Styler styler() {
        if (styler == null) {
            styler = new Styler(loadTheme());
        }
        return styler;
    }

    private Theme loadTheme() {
        Path dataFolder = plugin.getDataFolder().toPath();
        try {
            return ThemeFiles.load(ThemeFiles.shared(dataFolder, THEME_FOLDER), ThemeFiles.own(dataFolder));
        } catch (ConfigurateException | IllegalArgumentException unreadableTheme) {
            plugin.getSLF4JLogger().warn("Cannot read theme.conf. The shipped palette is used.", unreadableTheme);
            return Theme.defaults();
        }
    }

    private Messages buildMessages(LocaleSource locales) {
        return new Messages(loadCatalog(), locales);
    }

    private Locale defaultLocale() {
        return settings.current().language().defaultLocale();
    }

    private void reloadMessages() {
        if (messages == null) {
            return;
        }
        styler().reload(loadTheme());
        this.languages = readLanguages();
        reportLanguageProblems();
        LanguageResolver current = resolver;
        messages.reload(
                loadCatalog(),
                current == null ? LocaleSource.ofDefault(defaultLocale()) : current,
                Map.of(),
                TagResolver.empty());
    }

    private Languages readLanguages() {
        return Languages.load(
                plugin.getDataFolder().toPath().resolve(MESSAGES),
                defaultLocale(),
                getClass().getClassLoader(),
                MESSAGES);
    }

    private void reportLanguageProblems() {
        Languages read = languages;
        if (read == null) {
            return;
        }
        for (String problem : read.problems()) {
            plugin.getSLF4JLogger().warn(problem);
        }
    }

    private MessageCatalog loadCatalog() {
        Languages read = languages;
        if (read == null) {
            read = readLanguages();
            this.languages = read;
        }
        return styler().style(read.catalog(), everyKey(), read.entries(), defaultLocale(), ValueNames::supplied);
    }

    private java.util.Set<Locale> foundLocales() {
        Languages read = languages;
        return read == null ? java.util.Set.of(defaultLocale()) : read.locales();
    }

    private void saveChoices() {
        FilePlayerLanguages open = store;
        if (open == null || !open.dirty()) {
            return;
        }
        try {
            open.save();
        } catch (RuntimeException unwritable) {
            plugin.getSLF4JLogger().warn("Cannot write the language store.", unwritable);
        }
    }

    private static List<MessageKey> everyKey() {
        List<MessageKey> keys = new ArrayList<>(List.of(Keys.values()));
        keys.addAll(List.of(CommandLine.values()));
        return keys;
    }

    private void mergeShippedConfig(Path dataFolder) {
        Path file = dataFolder.resolve("config.conf");
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            if (PluginSettings.bringUpToDate(file, getClass().getClassLoader())) {
                plugin.getSLF4JLogger()
                        .info("config.conf has the keys this release adds. Nothing you wrote changed, and the"
                                + " file as it was is in backups/.");
            }
        } catch (RuntimeException unreadable) {
            plugin.getSLF4JLogger().warn("config.conf could not be brought up to date: {}", unreadable.getMessage());
        }
    }

    private void extractDefaults(Path dataFolder) {
        saveIfAbsent(dataFolder, "config.conf");
        mergeShippedConfig(dataFolder);
        saveIfAbsent(dataFolder, "commands.conf");
        for (String window : ClasspathFiles.list(getClass().getClassLoader(), MENUS)) {
            saveIfAbsent(dataFolder, MENUS + "/" + window);
        }
        saveSharedTheme(dataFolder);
        reportCorrectedLines(
                LanguageFileUpdates.bringUpToDate(getClass().getClassLoader(), MESSAGES, dataFolder.resolve(MESSAGES)));
    }

    private void saveSharedTheme(Path dataFolder) {
        Path shared = ThemeFiles.shared(dataFolder, THEME_FOLDER);
        if (Files.isRegularFile(shared)) {
            return;
        }
        try (InputStream shipped = plugin.getResource("theme.conf")) {
            if (shipped == null) {
                return;
            }
            Path folder = shared.getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            Files.copy(shipped, shared);
        } catch (IOException unwritable) {
            plugin.getSLF4JLogger()
                    .warn("Cannot write the theme to {}. The shipped palette is used.", shared, unwritable);
        }
    }

    private void saveIfAbsent(Path dataFolder, String resource) {
        if (Files.isRegularFile(dataFolder.resolve(resource))) {
            return;
        }
        plugin.saveResource(resource, false);
    }

    private void reportCorrectedLines(LanguageFileUpdates.Report report) {
        if (!report.updated().isEmpty()) {
            plugin.getSLF4JLogger()
                    .info(
                            "Corrected {} language lines nobody had changed: {}",
                            report.updated().size(),
                            report.updated());
        }
    }
}
