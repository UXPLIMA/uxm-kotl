package com.uxplima.kotl.application.message;

import com.uxplima.kotl.domain.ArenaDefinition;
import com.uxplima.uxmlib.text.message.MessageKey;

public enum Keys implements MessageKey {
    LANGUAGE_CURRENT("language.current", "<tag:'KOTL'> <body>You read this in <value><language><body>."),
    LANGUAGE_CHOICES("language.choices", "<tag:'KOTL'> <body>You may read it in <value><languages><body>."),
    LANGUAGE_CHANGED("language.changed", "<tag:'KOTL'> <body>You now read this in <value><language><body>."),
    LANGUAGE_ALREADY("language.already", "<tag:'KOTL'> <body>You already read this in <value><language><body>."),
    LANGUAGE_RESET("language.reset", "<tag:'KOTL'> <body>You no longer have a language of your own."),
    LANGUAGE_SEPARATOR("language.separator", "<dim>, "),
    LANGUAGE_UNKNOWN(
            "language.unknown",
            "<etag:'ERROR'> <body>This server has no <value><input><body>. It has <value><languages><body>."),
    LANGUAGE_FORCED(
            "language.forced",
            "<etag:'ERROR'> <body>This server reads one language, and it is <value><language><body>."),
    LANGUAGE_SET_PLAYER("language.set-player", "<tag:'KOTL'> <value><player><body> now reads <value><language><body>."),
    LANGUAGE_SET_PLAYER_AWAY(
            "language.set-player-away",
            "<tag:'KOTL'> <value><player><body> is away and reads <value><language><body> from their next join."),
    LANGUAGE_RESET_PLAYER(
            "language.reset-player", "<tag:'KOTL'> <value><player><body> no longer has a language of their own."),
    LANGUAGE_RESET_PLAYER_AWAY(
            "language.reset-player-away",
            "<tag:'KOTL'> <value><player><body> is away, and their language is cleared at their next join."),
    LANGUAGE_FORCED_ANYWAY(
            "language.forced-anyway",
            "<tag:'KOTL'> <body>It is kept, and everyone reads <value><language><body> while that is forced."),
    LANGUAGE_UNKNOWN_PLAYER(
            "language.unknown-player", "<etag:'ERROR'> <body>Nobody called <value><input><body> has played here."),

    VERSION("admin.version", "<tag:'KOTL'> <body>uxmKotl <value><version>"),
    RELOADED("admin.reloaded", "<tag:'KOTL'> <body>The configuration is loaded again, in <value><ms><body> ms."),
    RELOAD_FAILED("admin.reload-failed", "<etag:'ERROR'> <body>The reload failed. The console holds the reason."),

    PLAYER_ONLY("error.player-only", "<etag:'ERROR'> <body>Only a player can run this command."),
    UNKNOWN_ARENA(
            "error.unknown-arena", "<etag:'ERROR'> <body>There is no arena called <value><caps><arena></caps><body>."),
    INVALID_ID(
            "error.invalid-id",
            "<etag:'ERROR'> <body>An arena name uses lower case letters, digits and a hyphen only."),
    NOT_PLAYING("error.not-playing", "<etag:'ERROR'> <body>You are not in an arena."),
    ALREADY_PLAYING(
            "error.already-playing", "<etag:'ERROR'> <body>You are already in <value><caps><arena></caps><body>."),
    ARENA_DISABLED(
            "error.arena-disabled",
            "<etag:'ERROR'> <body><value><caps><arena></caps><body> is switched off right now."),
    ARENA_EXISTS("error.arena-exists", "<etag:'ERROR'> <body><value><caps><arena></caps><body> already exists."),
    ARENA_IN_USE(
            "error.arena-in-use",
            "<etag:'ERROR'> <body><value><caps><arena></caps><body> still holds <value><players><body> player(s). Switch it"
                    + " off and wait for them to leave."),
    INVALID_POSITION(
            "error.invalid-position",
            "<etag:'ERROR'> <body><value><written><body> is not three whole numbers, and it is not"
                    + " <value>here<body>."),
    WORLD_MISSING("error.world-missing", "<etag:'ERROR'> <body>The world <value><world><body> is not loaded."),

    ARENA_JOINED(
            "arena.joined",
            "<tag:'KOTL'> <body>You joined <value><caps><arena></caps><body>. Take the plate at the top."),
    ARENA_LEFT("arena.left", "<tag:'KOTL'> <body>You left <value><caps><arena></caps><body>."),
    ARENA_CREATED(
            "arena.created",
            "<tag:'KOTL'> <body><value><caps><arena></caps><body> is created, empty and switched off. Set its pieces, then"
                    + " run <value>enable <arena><body>."),
    ARENA_UPDATED(
            "arena.updated",
            "<tag:'KOTL'> <body><value><caps><arena></caps><body> is saved. Still to set: <value><missing>"),
    ARENA_SAVED("arena.saved", "<tag:'KOTL'> <body><value><caps><arena></caps><body> is saved."),
    ARENA_READY(
            "arena.ready",
            "<tag:'KOTL'> <body><value><caps><arena></caps><body> has every piece. Run <value>enable <arena><body> to open"
                    + " it."),
    ARENA_INCOMPLETE("arena.incomplete", "<etag:'ERROR'> <body>Still to set: <value><missing>"),
    ARENA_SHUT_INCOMPLETE(
            "arena.shut-incomplete",
            "<etag:'ERROR'> <body><value><caps><arena></caps><body> is saved, and it is switched off now. Still to set:"
                    + " <value><missing>"),
    ARENA_SHUT_FAULT(
            "arena.shut-fault",
            "<etag:'ERROR'> <body><value><caps><arena></caps><body> is saved, and it is switched off now."),
    ARENA_FAULT_PLATE_OUTSIDE_BOUNDARY(
            "arena.fault.plate-outside-boundary",
            "<etag:'ERROR'> <body>The plate must be inside the boundary of its own arena."),
    ARENA_WORLD_NEEDED(
            "arena.world-needed",
            "<etag:'ERROR'> <body>The console stands nowhere. Name the world: <value>create <name> <world>"),
    ARENA_HERE_NEEDS_A_PLAYER(
            "arena.here-needs-a-player",
            "<etag:'ERROR'> <body><value>here<body> reads where you stand, so only a player can use it. Give"
                    + " numbers instead."),
    ARENA_NO_SUCH_PIECE(
            "arena.no-such-piece",
            "<etag:'ERROR'> <body>An arena has no piece called <value><piece><body>. The pieces are:"
                    + " <value>corner1, corner2, plate, spawn, exit, world, name, join-on-enter,"
                    + " clear-inventory, clear-effects, mode<body>."),
    ARENA_NOT_A_SWITCH(
            "arena.not-a-switch",
            "<etag:'ERROR'> <body><value><written><body> is not a switch. Write <value>true<body> or"
                    + " <value>false<body>."),
    ARENA_NO_SUCH_MODE(
            "arena.no-such-mode",
            "<etag:'ERROR'> <body><value><written><body> is not a game mode. The modes are:"
                    + " <value>survival, creative, adventure, spectator<body>."),
    ARENA_SHOW_HEADER("arena.show.header", "<tag:'KOTL'> <body><value><caps><arena></caps>"),
    ARENA_SHOW_LINE("arena.show.line", "<subtext>  <piece> <body><value><setting>"),
    ARENA_SHOW_UNSET("arena.show.unset", "<subtext>  <piece> <warn>not set"),
    ARENA_MARK_PROMPT(
            "arena.mark.prompt",
            "<tag:'KOTL'> <body>Click the block for <value><piece><body>. Type <value>cancel<body> to stop."),
    ARENA_MARK_DONE("arena.mark.done", "<tag:'KOTL'> <body><value><piece><body> is set."),
    ARENA_MARK_CANCELLED("arena.mark.cancelled", "<tag:'KOTL'> <body>Nothing was marked."),
    ARENA_NAME_PROMPT("arena.name.prompt", "<tag:'KOTL'> <body>Type a name for the new arena."),
    ARENA_DELETED("arena.deleted", "<tag:'KOTL'> <body><value><caps><arena></caps><body> is deleted."),
    ARENA_TELEPORTED("arena.teleported", "<tag:'KOTL'> <body>You are at <value><caps><arena></caps><body>."),
    ARENA_ENABLED("arena.enabled", "<tag:'KOTL'> <body><value><caps><arena></caps><body> is switched on."),
    ARENA_TURNED_OFF("arena.turned-off", "<tag:'KOTL'> <warn><value><caps><arena></caps><body> is switched off."),
    ARENA_LIST("arena.list", "<tag:'KOTL'> <body>Arenas: <value><arenas>"),
    ARENA_LIST_HEADER("arena.list-header", "<tag:'KOTL'> <body>Arenas: <value><count>"),
    ARENA_LIST_ON("arena.list-on", "<crumb>   \u2022 <value><caps><arena></caps> <good>on"),
    ARENA_LIST_OFF("arena.list-off", "<crumb>   \u2022 <value><caps><arena></caps> <warn>off"),
    ARENA_LIST_EMPTY("arena.list-empty", "<tag:'KOTL'> <body>No arena has been created yet."),

    CROWN_CLAIMED("crown.claimed", "<tag:'KOTL'> <body>You are the king of <value><caps><arena></caps><body>."),
    CROWN_ANNOUNCE(
            "crown.announce",
            "<tag:'KOTL'> <body><value><king><body> took the crown of <value><caps><arena></caps><body>."),
    CROWN_LOST("crown.lost", "<tag:'KOTL'> <body>You lost the crown after <value><time><body>."),
    CROWN_BLOCKED("crown.blocked", "<etag:'ERROR'> <body>The crown is protected for another <value><time><body>."),

    KILL_CREDITED("kill.credited", "<tag:'KOTL'> <body>You knocked <value><player><body> off."),
    KILL_DIED("kill.died", "<tag:'KOTL'> <body>You fell. Climb again."),

    REWARD_PAID("reward.paid", "<tag:'MONEY'> <body>You earned <money><caps><amount></caps><body>."),

    STICK_NAME("stick.name", "<h:'Knockback Stick':4>"),
    STICK_LORE("stick.lore", "<subtext>Knock the king off the plate"),

    PLACEHOLDER_NOBODY("placeholder.nobody", "Nobody"),
    PLACEHOLDER_NONE("placeholder.none", "-"),
    PLACEHOLDER_RESETS_DAYS("placeholder.resets.days", "<days>d <hours>h"),
    PLACEHOLDER_RESETS_HOURS("placeholder.resets.hours", "<hours>h <minutes>m"),
    PLACEHOLDER_RESETS_MINUTES("placeholder.resets.minutes", "<minutes>m"),

    STATS_SUMMARY(
            "stats.summary",
            "<subtext>Held <value><total><subtext>, longest <value><longest><subtext>, crowns <value><claims><subtext>, knocks <value><kills>"),
    STATS_RESET("stats.reset", "<tag:'KOTL'> <body><value><player><body> is off the record and every board."),
    STATS_UNKNOWN("stats.unknown", "<etag:'ERROR'> <body>Nobody called <value><player><body> has played."),

    TOP_HEADER("top.header", "<tag:'KOTL'> <body><board><subtext>, <period>"),
    TOP_LINE("top.line", "<crumb><rank><subtext> <value><player><subtext> with <value><score>"),
    TOP_EMPTY("top.empty", "<tag:'KOTL'> <body>Nobody is on this board yet."),
    TOP_UNKNOWN("top.unknown", "<etag:'ERROR'> <body>There is no board <value><board> <period><body>."),
    BOARD_HELD("board.held", "The most time as king"),
    BOARD_LONGEST("board.longest", "The longest reigns"),
    BOARD_CLAIMS("board.claims", "The most crowns taken"),
    BOARD_KILLS("board.kills", "The most knocks"),
    PERIOD_ALLTIME("period.alltime", "all time"),
    PERIOD_MONTHLY("period.monthly", "this month"),
    PERIOD_WEEKLY("period.weekly", "this week"),
    PERIOD_DAILY("period.daily", "today"),

    MENU_LORE_DESCRIPTION("menu.lore.description", "<h:'Description'>"),
    MENU_LORE_DETAILS("menu.lore.details", "<h:'Details'>"),
    MENU_BUTTON_PREVIOUS("menu.button.previous", "<accent>← Previous page"),
    MENU_BUTTON_NEXT("menu.button.next", "<accent>→ Next page"),
    MENU_VALUE_ON("menu.value.on", "on"),
    MENU_VALUE_OFF("menu.value.off", "off"),
    MENU_VALUE_SURVIVAL("menu.value.survival", "survival"),
    MENU_VALUE_CREATIVE("menu.value.creative", "creative"),
    MENU_VALUE_ADVENTURE("menu.value.adventure", "adventure"),
    MENU_VALUE_SPECTATOR("menu.value.spectator", "spectator"),
    MENU_VALUE_UNSET("menu.value.unset", "not set"),
    MENU_VALUE_INCOMPLETE("menu.value.incomplete", "still to set: <missing>"),
    MENU_MISSING(
            "menu.missing",
            "<etag:'ERROR'> <body>The <value><menu><body> window is not on this server. Put the file back in <value>menus/<body> to get it."),
    MENU_EDITOR_GONE("menu.editor.gone", "<etag:'ERROR'> <body>That arena no longer exists."),
    MENU_EDITOR_TITLE("menu.editor.title", "<accent>Editing <value><caps><arena></caps>"),
    MENU_EDITOR_STATE_ON_TITLE("menu.editor.state.on.title", "The arena"),
    MENU_EDITOR_STATE_ON_CRUMB("menu.editor.state.on.crumb", "Arena editor"),
    MENU_EDITOR_STATE_ON_DESCRIPTION(
            "menu.editor.state.on.description",
            "Whether players may join this arena.\nAn arena that is off is left where it is."),
    MENU_EDITOR_STATE_ON_NOW_LABEL("menu.editor.state.on.now.label", "Now"),
    MENU_EDITOR_STATE_ON_NOW_VALUE("menu.editor.state.on.now.value", "<good>On"),
    MENU_EDITOR_STATE_ON_ACTION("menu.editor.state.on.action", "<cta>Click<subtext> to switch it off"),
    MENU_EDITOR_STATE_OFF_TITLE("menu.editor.state.off.title", "The arena"),
    MENU_EDITOR_STATE_OFF_CRUMB("menu.editor.state.off.crumb", "Arena editor"),
    MENU_EDITOR_STATE_OFF_DESCRIPTION(
            "menu.editor.state.off.description",
            "Whether players may join this arena.\nAn arena that is off is left where it is."),
    MENU_EDITOR_STATE_OFF_NOW_LABEL("menu.editor.state.off.now.label", "Now"),
    MENU_EDITOR_STATE_OFF_NOW_VALUE("menu.editor.state.off.now.value", "<warn>Off"),
    MENU_EDITOR_STATE_OFF_ACTION("menu.editor.state.off.action", "<cta>Click<subtext> to switch it on"),
    MENU_EDITOR_STATE_INCOMPLETE_TITLE("menu.editor.state.incomplete.title", "The arena"),
    MENU_EDITOR_STATE_INCOMPLETE_CRUMB("menu.editor.state.incomplete.crumb", "Arena editor"),
    MENU_EDITOR_STATE_INCOMPLETE_DESCRIPTION(
            "menu.editor.state.incomplete.description",
            "Whether players may join this arena.\nAn arena that is off is left where it is."),
    MENU_EDITOR_STATE_INCOMPLETE_NOW_LABEL("menu.editor.state.incomplete.now.label", "Still to set"),
    MENU_EDITOR_STATE_INCOMPLETE_NOW_VALUE("menu.editor.state.incomplete.now.value", "<warn><missing>"),
    MENU_EDITOR_STATE_INCOMPLETE_ACTION(
            "menu.editor.state.incomplete.action", "<subtext>Set every piece before you switch it on"),
    MENU_EDITOR_ENTER_TITLE("menu.editor.enter.title", "Joining by walking in"),
    MENU_EDITOR_ENTER_CRUMB("menu.editor.enter.crumb", "Arena editor"),
    MENU_EDITOR_ENTER_DESCRIPTION(
            "menu.editor.enter.description",
            "Whether stepping into the boundary joins a player.\nThe join command works either way."),
    MENU_EDITOR_ENTER_NOW_LABEL("menu.editor.enter.now.label", "Now"),
    MENU_EDITOR_ENTER_NOW_VALUE("menu.editor.enter.now.value", "<enter>"),
    MENU_EDITOR_ENTER_ACTION("menu.editor.enter.action", "<cta>Click<subtext> to switch it over"),
    MENU_EDITOR_CORNER_ONE_SET_TITLE("menu.editor.corner-one.set.title", "Corner one"),
    MENU_EDITOR_CORNER_ONE_SET_CRUMB("menu.editor.corner-one.set.crumb", "Arena editor"),
    MENU_EDITOR_CORNER_ONE_SET_DESCRIPTION(
            "menu.editor.corner-one.set.description",
            "One corner of the box a player must stay inside.\nThe order of the two does not matter."),
    MENU_EDITOR_CORNER_ONE_SET_WHERE_LABEL("menu.editor.corner-one.set.where.label", "Now"),
    MENU_EDITOR_CORNER_ONE_SET_WHERE_VALUE("menu.editor.corner-one.set.where.value", "<corner1>"),
    MENU_EDITOR_CORNER_ONE_SET_ACTION(
            "menu.editor.corner-one.set.action",
            "<cta>Click<subtext> to move it to the block you stand on\n<cta>Right click<subtext> to click a block instead"),
    MENU_EDITOR_CORNER_ONE_UNSET_TITLE("menu.editor.corner-one.unset.title", "Corner one"),
    MENU_EDITOR_CORNER_ONE_UNSET_CRUMB("menu.editor.corner-one.unset.crumb", "Arena editor"),
    MENU_EDITOR_CORNER_ONE_UNSET_DESCRIPTION(
            "menu.editor.corner-one.unset.description",
            "One corner of the box a player must stay inside.\nThe order of the two does not matter."),
    MENU_EDITOR_CORNER_ONE_UNSET_WHERE_LABEL("menu.editor.corner-one.unset.where.label", "Now"),
    MENU_EDITOR_CORNER_ONE_UNSET_WHERE_VALUE("menu.editor.corner-one.unset.where.value", "<warn>not set"),
    MENU_EDITOR_CORNER_ONE_UNSET_ACTION(
            "menu.editor.corner-one.unset.action",
            "<cta>Click<subtext> to move it to the block you stand on\n<cta>Right click<subtext> to click a block instead"),
    MENU_EDITOR_CORNER_TWO_SET_TITLE("menu.editor.corner-two.set.title", "Corner two"),
    MENU_EDITOR_CORNER_TWO_SET_CRUMB("menu.editor.corner-two.set.crumb", "Arena editor"),
    MENU_EDITOR_CORNER_TWO_SET_DESCRIPTION("menu.editor.corner-two.set.description", "The opposite corner of the box."),
    MENU_EDITOR_CORNER_TWO_SET_WHERE_LABEL("menu.editor.corner-two.set.where.label", "Now"),
    MENU_EDITOR_CORNER_TWO_SET_WHERE_VALUE("menu.editor.corner-two.set.where.value", "<corner2>"),
    MENU_EDITOR_CORNER_TWO_SET_ACTION(
            "menu.editor.corner-two.set.action",
            "<cta>Click<subtext> to move it to the block you stand on\n<cta>Right click<subtext> to click a block instead"),
    MENU_EDITOR_CORNER_TWO_UNSET_TITLE("menu.editor.corner-two.unset.title", "Corner two"),
    MENU_EDITOR_CORNER_TWO_UNSET_CRUMB("menu.editor.corner-two.unset.crumb", "Arena editor"),
    MENU_EDITOR_CORNER_TWO_UNSET_DESCRIPTION(
            "menu.editor.corner-two.unset.description", "The opposite corner of the box."),
    MENU_EDITOR_CORNER_TWO_UNSET_WHERE_LABEL("menu.editor.corner-two.unset.where.label", "Now"),
    MENU_EDITOR_CORNER_TWO_UNSET_WHERE_VALUE("menu.editor.corner-two.unset.where.value", "<warn>not set"),
    MENU_EDITOR_CORNER_TWO_UNSET_ACTION(
            "menu.editor.corner-two.unset.action",
            "<cta>Click<subtext> to move it to the block you stand on\n<cta>Right click<subtext> to click a block instead"),
    MENU_EDITOR_PLATE_SET_TITLE("menu.editor.plate.set.title", "The plate"),
    MENU_EDITOR_PLATE_SET_CRUMB("menu.editor.plate.set.crumb", "Arena editor"),
    MENU_EDITOR_PLATE_SET_DESCRIPTION(
            "menu.editor.plate.set.description",
            "The block a player has to stand on to be king.\nIt must be inside the boundary."),
    MENU_EDITOR_PLATE_SET_WHERE_LABEL("menu.editor.plate.set.where.label", "Now"),
    MENU_EDITOR_PLATE_SET_WHERE_VALUE("menu.editor.plate.set.where.value", "<plate>"),
    MENU_EDITOR_PLATE_SET_ACTION(
            "menu.editor.plate.set.action",
            "<cta>Click<subtext> to move it to the block you stand on\n<cta>Right click<subtext> to click a block instead"),
    MENU_EDITOR_PLATE_UNSET_TITLE("menu.editor.plate.unset.title", "The plate"),
    MENU_EDITOR_PLATE_UNSET_CRUMB("menu.editor.plate.unset.crumb", "Arena editor"),
    MENU_EDITOR_PLATE_UNSET_DESCRIPTION(
            "menu.editor.plate.unset.description",
            "The block a player has to stand on to be king.\nIt must be inside the boundary."),
    MENU_EDITOR_PLATE_UNSET_WHERE_LABEL("menu.editor.plate.unset.where.label", "Now"),
    MENU_EDITOR_PLATE_UNSET_WHERE_VALUE("menu.editor.plate.unset.where.value", "<warn>not set"),
    MENU_EDITOR_PLATE_UNSET_ACTION(
            "menu.editor.plate.unset.action",
            "<cta>Click<subtext> to move it to the block you stand on\n<cta>Right click<subtext> to click a block instead"),
    MENU_EDITOR_SPAWN_SET_TITLE("menu.editor.spawn.set.title", "The spawn"),
    MENU_EDITOR_SPAWN_SET_CRUMB("menu.editor.spawn.set.crumb", "Arena editor"),
    MENU_EDITOR_SPAWN_SET_DESCRIPTION(
            "menu.editor.spawn.set.description",
            "Where a player who joins is put.\nIt is also where a fall sends them back to."),
    MENU_EDITOR_SPAWN_SET_WHERE_LABEL("menu.editor.spawn.set.where.label", "Now"),
    MENU_EDITOR_SPAWN_SET_WHERE_VALUE("menu.editor.spawn.set.where.value", "<spawn>"),
    MENU_EDITOR_SPAWN_SET_ACTION("menu.editor.spawn.set.action", "<cta>Click<subtext> to move it to where you stand"),
    MENU_EDITOR_SPAWN_UNSET_TITLE("menu.editor.spawn.unset.title", "The spawn"),
    MENU_EDITOR_SPAWN_UNSET_CRUMB("menu.editor.spawn.unset.crumb", "Arena editor"),
    MENU_EDITOR_SPAWN_UNSET_DESCRIPTION(
            "menu.editor.spawn.unset.description",
            "Where a player who joins is put.\nIt is also where a fall sends them back to."),
    MENU_EDITOR_SPAWN_UNSET_WHERE_LABEL("menu.editor.spawn.unset.where.label", "Now"),
    MENU_EDITOR_SPAWN_UNSET_WHERE_VALUE("menu.editor.spawn.unset.where.value", "<warn>not set"),
    MENU_EDITOR_SPAWN_UNSET_ACTION(
            "menu.editor.spawn.unset.action", "<cta>Click<subtext> to move it to where you stand"),
    MENU_EDITOR_EXIT_SET_TITLE("menu.editor.exit.set.title", "The exit"),
    MENU_EDITOR_EXIT_SET_CRUMB("menu.editor.exit.set.crumb", "Arena editor"),
    MENU_EDITOR_EXIT_SET_DESCRIPTION(
            "menu.editor.exit.set.description",
            "Where a player who leaves is put.\nThe lobby spawn is the usual answer."),
    MENU_EDITOR_EXIT_SET_WHERE_LABEL("menu.editor.exit.set.where.label", "Now"),
    MENU_EDITOR_EXIT_SET_WHERE_VALUE("menu.editor.exit.set.where.value", "<exit>"),
    MENU_EDITOR_EXIT_SET_ACTION("menu.editor.exit.set.action", "<cta>Click<subtext> to move it to where you stand"),
    MENU_EDITOR_EXIT_UNSET_TITLE("menu.editor.exit.unset.title", "The exit"),
    MENU_EDITOR_EXIT_UNSET_CRUMB("menu.editor.exit.unset.crumb", "Arena editor"),
    MENU_EDITOR_EXIT_UNSET_DESCRIPTION(
            "menu.editor.exit.unset.description",
            "Where a player who leaves is put.\nThe lobby spawn is the usual answer."),
    MENU_EDITOR_EXIT_UNSET_WHERE_LABEL("menu.editor.exit.unset.where.label", "Now"),
    MENU_EDITOR_EXIT_UNSET_WHERE_VALUE("menu.editor.exit.unset.where.value", "<warn>not set"),
    MENU_EDITOR_EXIT_UNSET_ACTION("menu.editor.exit.unset.action", "<cta>Click<subtext> to move it to where you stand"),
    MENU_EDITOR_INVENTORY_TITLE("menu.editor.inventory.title", "The inventory on entry"),
    MENU_EDITOR_INVENTORY_CRUMB("menu.editor.inventory.crumb", "Arena editor"),
    MENU_EDITOR_INVENTORY_DESCRIPTION(
            "menu.editor.inventory.description",
            "Whether a player's items are put away when they join.\nThey are given back when they leave."),
    MENU_EDITOR_INVENTORY_NOW_LABEL("menu.editor.inventory.now.label", "Now"),
    MENU_EDITOR_INVENTORY_NOW_VALUE("menu.editor.inventory.now.value", "<inventory>"),
    MENU_EDITOR_INVENTORY_ACTION("menu.editor.inventory.action", "<cta>Click<subtext> to switch it over"),
    MENU_EDITOR_EFFECTS_TITLE("menu.editor.effects.title", "The effects on entry"),
    MENU_EDITOR_EFFECTS_CRUMB("menu.editor.effects.crumb", "Arena editor"),
    MENU_EDITOR_EFFECTS_DESCRIPTION(
            "menu.editor.effects.description",
            "Whether a player's potion effects are cleared when they join.\nA speed effect decides a match on its own."),
    MENU_EDITOR_EFFECTS_NOW_LABEL("menu.editor.effects.now.label", "Now"),
    MENU_EDITOR_EFFECTS_NOW_VALUE("menu.editor.effects.now.value", "<effects>"),
    MENU_EDITOR_EFFECTS_ACTION("menu.editor.effects.action", "<cta>Click<subtext> to switch it over"),
    MENU_EDITOR_MODE_TITLE("menu.editor.mode.title", "The game mode"),
    MENU_EDITOR_MODE_CRUMB("menu.editor.mode.crumb", "Arena editor"),
    MENU_EDITOR_MODE_DESCRIPTION(
            "menu.editor.mode.description",
            "The mode a player is put in when they join.\nSurvival is the usual answer."),
    MENU_EDITOR_MODE_NOW_LABEL("menu.editor.mode.now.label", "Now"),
    MENU_EDITOR_MODE_NOW_VALUE("menu.editor.mode.now.value", "<mode>"),
    MENU_EDITOR_MODE_ACTION("menu.editor.mode.action", "<cta>Click<subtext> for the next mode"),
    MENU_EDITOR_BACK_TITLE("menu.editor.back.title", "<accent>« Back"),
    MENU_EDITOR_BACK_ACTION("menu.editor.back.action", "<cta>Click<subtext> for the arena list"),
    MENU_LIST_TITLE("menu.list.title", "<accent>Arenas"),
    MENU_LIST_ARENA_ON_TITLE("menu.list.arena.on.title", "<arena>"),
    MENU_LIST_ARENA_ON_CRUMB("menu.list.arena.on.crumb", "Arena"),
    MENU_LIST_ARENA_ON_STATE_LABEL("menu.list.arena.on.state.label", "State"),
    MENU_LIST_ARENA_ON_STATE_VALUE("menu.list.arena.on.state.value", "<good>On"),
    MENU_LIST_ARENA_ON_ACTION(
            "menu.list.arena.on.action",
            "<cta>Click<subtext> to edit it\n<cta>Shift right click<subtext> to delete it"),
    MENU_LIST_ARENA_OFF_TITLE("menu.list.arena.off.title", "<arena>"),
    MENU_LIST_ARENA_OFF_CRUMB("menu.list.arena.off.crumb", "Arena"),
    MENU_LIST_ARENA_OFF_STATE_LABEL("menu.list.arena.off.state.label", "State"),
    MENU_LIST_ARENA_OFF_STATE_VALUE("menu.list.arena.off.state.value", "<warn>Off"),
    MENU_LIST_ARENA_OFF_ACTION(
            "menu.list.arena.off.action",
            "<cta>Click<subtext> to edit it\n<cta>Shift right click<subtext> to delete it"),
    MENU_LIST_ARENA_INCOMPLETE_TITLE("menu.list.arena.incomplete.title", "<arena>"),
    MENU_LIST_ARENA_INCOMPLETE_CRUMB("menu.list.arena.incomplete.crumb", "Arena"),
    MENU_LIST_ARENA_INCOMPLETE_STATE_LABEL("menu.list.arena.incomplete.state.label", "Still to set"),
    MENU_LIST_ARENA_INCOMPLETE_STATE_VALUE("menu.list.arena.incomplete.state.value", "<warn><missing>"),
    MENU_LIST_ARENA_INCOMPLETE_ACTION(
            "menu.list.arena.incomplete.action",
            "<cta>Click<subtext> to edit it\n<cta>Shift right click<subtext> to delete it"),
    MENU_LIST_CREATE_TITLE("menu.list.create.title", "<good>New arena"),
    MENU_LIST_CREATE_ACTION("menu.list.create.action", "<cta>Click<subtext> to name one"),
    MENU_STATS_TITLE("menu.stats.title", "<accent>Your record"),
    MENU_STATS_RECORD_TITLE("menu.stats.record.title", "<player>"),
    MENU_STATS_RECORD_CRUMB("menu.stats.record.crumb", "King of the ladder"),
    MENU_STATS_RECORD_DESCRIPTION(
            "menu.stats.record.description",
            "What you have done in the arena.\nThe crown counts only while you hold it."),
    MENU_STATS_RECORD_HELD_LABEL("menu.stats.record.held.label", "Time held"),
    MENU_STATS_RECORD_HELD_VALUE("menu.stats.record.held.value", "<held>"),
    MENU_STATS_RECORD_LONGEST_LABEL("menu.stats.record.longest.label", "Longest reign"),
    MENU_STATS_RECORD_LONGEST_VALUE("menu.stats.record.longest.value", "<longest>"),
    MENU_STATS_RECORD_CLAIMS_LABEL("menu.stats.record.claims.label", "Crowns taken"),
    MENU_STATS_RECORD_CLAIMS_VALUE("menu.stats.record.claims.value", "<claims>"),
    MENU_STATS_RECORD_KILLS_LABEL("menu.stats.record.kills.label", "Players knocked off"),
    MENU_STATS_RECORD_KILLS_VALUE("menu.stats.record.kills.value", "<kills>"),
    MENU_TOP_TITLE("menu.top.title", "<accent>King of the ladder"),
    MENU_TOP_PLAYER_TITLE("menu.top.player.title", "<player>"),
    MENU_TOP_PLAYER_CRUMB("menu.top.player.crumb", "Rank <place>"),
    MENU_TOP_PLAYER_DESCRIPTION(
            "menu.top.player.description", "One of the players who held the crown.\nThe order is the total time held."),
    MENU_TOP_PLAYER_HELD_LABEL("menu.top.player.held.label", "Time held"),
    MENU_TOP_PLAYER_HELD_VALUE("menu.top.player.held.value", "<held>"),
    MENU_TOP_PLAYER_LONGEST_LABEL("menu.top.player.longest.label", "Longest reign"),
    MENU_TOP_PLAYER_LONGEST_VALUE("menu.top.player.longest.value", "<longest>"),
    MENU_TOP_NOBODY_TITLE("menu.top.nobody.title", "Nobody yet"),
    MENU_TOP_NOBODY_CRUMB("menu.top.nobody.crumb", "King of the ladder"),
    MENU_TOP_NOBODY_DESCRIPTION(
            "menu.top.nobody.description",
            "No player has held the crown.\nThe first one to take the plate opens this list."),
    MENU_TOP_NOBODY_ACTION("menu.top.nobody.action", "<cta>Take the plate<subtext> and be the first"),

    DOCTOR_HEADER("admin.doctor.header", "<h:'How this plugin is'>"),
    DOCTOR_OK("admin.doctor.ok", "<good>ok<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WARN("admin.doctor.warn", "<warn>warn<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_FAIL("admin.doctor.fail", "<bad>fail<body>  <value><check><body>: <subtext><said>"),
    DOCTOR_WELL("admin.doctor.well", "<tag:'KOTL'> <body>Everything answered."),
    DOCTOR_UNWELL(
            "admin.doctor.unwell",
            "<etag:'ERROR'> <body>Something is wrong above. The console carries the whole of it."),
    DOCTOR_CHECK_STORAGE("admin.doctor.check.storage", "storage"),
    DOCTOR_CHECK_WINDOWS("admin.doctor.check.windows", "menus"),
    DOCTOR_CHECK_PLACEHOLDERS("admin.doctor.check.placeholders", "placeholders"),
    DOCTOR_STORAGE_ANSWERED("admin.doctor.storage.answered", "the database answered: <where>"),
    DOCTOR_STORAGE_SILENT(
            "admin.doctor.storage.silent", "the storage did not answer, so kings, reigns and rewards are not saved"),
    DOCTOR_WINDOWS_NONE("admin.doctor.windows.none", "no menu file was read, so no menu can open"),
    DOCTOR_WINDOWS_READ("admin.doctor.windows.read", "<count> read"),
    DOCTOR_PLACEHOLDERS_PUBLISHED("admin.doctor.placeholders.published", "published"),
    DOCTOR_PLACEHOLDERS_ABSENT(
            "admin.doctor.placeholders.absent",
            "PlaceholderAPI is not on this server, so our placeholders show nothing; the rest works");

    public static Keys of(ArenaDefinition.Fault fault) {
        return switch (fault) {
            case PLATE_OUTSIDE_BOUNDARY -> ARENA_FAULT_PLATE_OUTSIDE_BOUNDARY;
        };
    }

    public static final String DOCTOR_CHECKS = "admin.doctor.check";

    private final String path;
    private final String defaultTemplate;

    Keys(String path, String defaultTemplate) {
        this.path = path;
        this.defaultTemplate = defaultTemplate;
    }

    @Override
    public String path() {
        return path;
    }

    @Override
    public String defaultTemplate() {
        return defaultTemplate;
    }
}
