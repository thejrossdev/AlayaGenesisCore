package com.github.thejrossdev.alaya_core.common.constant;

import com.github.thejrossdev.alaya_core.Alaya_core;

public class TranslateKeys {

    private static String translateModKey(String key) {
        return Alaya_core.MODID + "." + key;
    }

    private static String translateModKey(String pre, String key) {
        return pre + "." + Alaya_core.MODID + "." + key;
    }

    // Jade
    public static final String JADE = ("config.jade.plugin_" + Alaya_core.MODID + ".leveling"),
            JADE_LEVEL_MAX = translateModKey("jade", "max_level"),
            JADE_LEVEL_MOB = translateModKey("jade", "mob_level"),
            JADE_LEVEL_PLAYER = translateModKey("jade", "player_level"),
            JADE_CONFIG_PLAYER_LEVEL = "config.jade.plugin_" + Alaya_core.MODID + ".player_level",
            JADE_CONFIG_MOB_LEVEL = "config.jade.plugin_" + Alaya_core.MODID + ".mob_level",

    // Respawn Sounds
    RESPAWN_REZERO = translateModKey("subtitles", "respawn"),
            LEVEL_UP_SOUND = translateModKey("subtitles", "level_up"),

    // Tooltips
    TOOLTIP_KEY_ALT = translateModKey("tooltip_key_alt"),
            TOOLTIP_KEY_CTRL = translateModKey("tooltip_key_ctrl"),
            TOOLTIP_KEY_SHIFT = translateModKey("tooltip_key_shift"),
            TOOLTIP_KEY_ALT_CTRL = translateModKey("tooltip_key_alt_ctrl"),

    // Command
    COMMAND_PLAYER_ONLY = translateModKey("command.player_only"),
            COMMAND_NO_PERM = translateModKey("command.no_permission"),

    // Status screen tabs
    TABS_INVENTORY = translateModKey("tabs", "inventory"),
            TABS_LEVELING = translateModKey("tabs", "leveling"),
            TABS_WIDGETS = translateModKey("tabs", "widgets"),
            TABS_COMING_SOON = translateModKey("tabs", "coming_soon"),
            TABS_MISSING = translateModKey("tabs", "missing"),

    // Widget gallery
    WIDGETS_PLAYER = translateModKey("widgets", "player"),
            WIDGETS_ENTITY = translateModKey("widgets", "entity"),
            WIDGETS_SHOW_PLAYER = translateModKey("widgets", "show_player"),
            WIDGETS_FOLLOW_CURSOR = translateModKey("widgets", "follow_cursor"),
            WIDGETS_NAME = translateModKey("widgets", "name"),
            WIDGETS_NAME_HINT = translateModKey("widgets", "name_hint"),
            WIDGETS_COUNT = translateModKey("widgets", "count"),
            WIDGETS_MATERIAL = translateModKey("widgets", "material"),
            WIDGETS_PICK_MATERIAL = translateModKey("widgets", "pick_material"),
            WIDGETS_STATE = translateModKey("widgets", "state"),

    // Status screen content
    STATUS_LEVEL = translateModKey("status", "level"),
            STATUS_XP = translateModKey("status", "xp"),
            STATUS_MAX_LEVEL = translateModKey("status", "max_level"),
            STATUS_LEVEL_SHORT = translateModKey("status", "level_short"),
            STATUS_LEVEL_LABEL = translateModKey("status", "level_label"),
            STATUS_XP_LABEL = translateModKey("status", "xp_label"),
            STATUS_XP_VALUE = translateModKey("status", "xp_value"),
            STATUS_PROGRESS_LABEL = translateModKey("status", "progress_label"),

    // Keybinds
    KEY_CATEGORY = "key.categories." + Alaya_core.MODID,
            KEY_OPEN_STATUS = "key." + Alaya_core.MODID + ".open_status",

    // Leveling
    LEVELING_XP_GRAINED = translateModKey("xp_gained"),
            LEVELING_LEVELS_EMPTY = translateModKey("levels_empty"),
            LEVELING_LEVELS_HEADER = translateModKey("levels_header"),
            LEVELING_LEVELS_ENTRY = translateModKey("levels_entry"),
            LEVELING_INFO_LEVEL = translateModKey("info_level"),
            LEVELING_INFO_XP = translateModKey("info_xp"),
            LEVELING_SET_LEVEL = translateModKey("set_level"),
            LEVELING_SET_XP = translateModKey("set_xp"),
            LEVELING_LEVEL_UP = translateModKey("level_up"),

    // Witch curse
    CURSE_APPLIED = translateModKey("curse.applied"),
            CURSE_LIFTED_BY_KILL = translateModKey("curse.lifted_by_kill"),
            CURSE_LIFTED_BY_POTION = translateModKey("curse.lifted_by_potion"),
            CURSE_ALREADY_CURSED = translateModKey("curse.already_cursed"),
            CURSE_COMMAND_APPLIED = translateModKey("curse.command_applied"),
            CURSE_COMMAND_CLEARED = translateModKey("curse.command_cleared"),
            CURSE_COMMAND_TARGET_MISSING = translateModKey("curse.command_target_missing");
}
