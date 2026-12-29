package com.github.thejrossdev.alaya_core.data.providers;

import com.github.thejrossdev.alaya_core.Alaya_core;
import com.github.thejrossdev.alaya_core.common.constant.TranslateKeys;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.data.LanguageProvider;


public class LanguageProviderEn extends LanguageProvider {
    public LanguageProviderEn(PackOutput gen) { super(gen, Alaya_core.MODID, "en_us"); }

    @Override
    protected void addTranslations() {
        // Jade
        add(TranslateKeys.JADE, "Leveling system");
        add(TranslateKeys.JADE_LEVEL_MAX, "§2Max Level Reached");
        add(TranslateKeys.JADE_LEVEL_MOB, "§cLevel: §c%d");
        add(TranslateKeys.JADE_LEVEL_PLAYER, "§6Level: §e%d");
        add(TranslateKeys.JADE_CONFIG_PLAYER_LEVEL, "Player Level");
        add(TranslateKeys.JADE_CONFIG_MOB_LEVEL, "Mob Level");

        // Respawn Sounds
        add(TranslateKeys.RESPAWN_REZERO, "Rezero Respawn");
        add(TranslateKeys.LEVEL_UP_SOUND, "Level Up");

        // Leveling
        add(TranslateKeys.LEVELING_XP_GRAINED, "%s XP §7| §eLevel %s: %s/%s XP");
        add(TranslateKeys.LEVELING_LEVELS_EMPTY, "No level data available.");
        add(TranslateKeys.LEVELING_LEVELS_HEADER, "Level requirements:");
        add(TranslateKeys.LEVELING_LEVELS_ENTRY, "Level %d: %d XP");
        add(TranslateKeys.LEVELING_INFO_LEVEL, "Your level: %d");
        add(TranslateKeys.LEVELING_INFO_XP, "XP: %d / %d");
        add(TranslateKeys.LEVELING_SET_LEVEL, "Player level has been set to %d.");
        add(TranslateKeys.LEVELING_SET_XP, "Player XP has been set to %d.");
        add(TranslateKeys.LEVELING_LEVEL_UP, "§aLevel up! You are now level §e%d§a.");

        // Command
        add(TranslateKeys.COMMAND_PLAYER_ONLY, "This command can only be used by a player.");
        add(TranslateKeys.COMMAND_NO_PERM, "You must be in creative mode or have operator permissions to use this command.");

        // Tooltips
        add(TranslateKeys.TOOLTIP_KEY_ALT, "§7Press §eALT §7for details");
        add(TranslateKeys.TOOLTIP_KEY_CTRL, "§7Press §eCTRL §7for statistics");
        add(TranslateKeys.TOOLTIP_KEY_SHIFT, "§7Press §eSHIFT §7for tips");
        add(TranslateKeys.TOOLTIP_KEY_ALT_CTRL, "§7Press §eALT+CTRL §7for hidden data");

        // Status screen
        add(TranslateKeys.TABS_INVENTORY, "Inventory");
        add(TranslateKeys.TABS_LEVELING, "Leveling Stats");
        add(TranslateKeys.TABS_WIDGETS, "Widgets");

        // Widget gallery
        add(TranslateKeys.WIDGETS_PLAYER, "Player");
        add(TranslateKeys.WIDGETS_ENTITY, "Entity");
        add(TranslateKeys.WIDGETS_SHOW_PLAYER, "Show player");
        add(TranslateKeys.WIDGETS_FOLLOW_CURSOR, "Follow cursor");
        add(TranslateKeys.WIDGETS_NAME, "Name");
        add(TranslateKeys.WIDGETS_NAME_HINT, "Type a name");
        add(TranslateKeys.WIDGETS_COUNT, "Count");
        add(TranslateKeys.WIDGETS_MATERIAL, "Material");
        add(TranslateKeys.WIDGETS_PICK_MATERIAL, "Pick one");
        add(TranslateKeys.WIDGETS_STATE, "State");
        add(TranslateKeys.STATUS_LEVEL, "Level: %s");
        add(TranslateKeys.STATUS_XP, "%s / %s XP");
        add(TranslateKeys.STATUS_MAX_LEVEL, "Max Level");
        add(TranslateKeys.STATUS_LEVEL_SHORT, "Lv %s");
        add(TranslateKeys.STATUS_LEVEL_LABEL, "Level");
        add(TranslateKeys.STATUS_XP_LABEL, "Experience");
        add(TranslateKeys.STATUS_XP_VALUE, "%s / %s");
        add(TranslateKeys.STATUS_PROGRESS_LABEL, "Progress to next level");
        add(TranslateKeys.KEY_CATEGORY, "Alaya Core");
        add(TranslateKeys.KEY_OPEN_STATUS, "Open Status Screen");

        // Witch curse
        add(TranslateKeys.CURSE_APPLIED, "§5A witch has cursed you. The curse will not fade.");
        add(TranslateKeys.CURSE_LIFTED_BY_KILL, "§aThe witch is dead and her curse is broken.");
        add(TranslateKeys.CURSE_LIFTED_BY_POTION, "§aThe curse has been lifted.");
        add(TranslateKeys.CURSE_ALREADY_CURSED, "§7You are already cursed.");
        add(TranslateKeys.CURSE_COMMAND_APPLIED, "§5Curse applied to %s.");        add(TranslateKeys.CURSE_COMMAND_CLEARED, "§aCurse lifted from %s.");
        add(TranslateKeys.CURSE_COMMAND_TARGET_MISSING, "§cPlayer not found.");

        // Effects and potions
        add("effect.alaya_core.witch_curse", "Witch's Curse");
        add("effect.alaya_core.curse_break", "Curse Breaking");
        add("item.minecraft.potion.effect.curse_break", "Potion of Curse Breaking");
        add("item.minecraft.splash_potion.effect.curse_break", "Splash Potion of Curse Breaking");
        add("item.minecraft.lingering_potion.effect.curse_break", "Lingering Potion of Curse Breaking");
        add("item.minecraft.tipped_arrow.effect.curse_break", "Arrow of Curse Breaking");
    }

    public void specialText(Item key, String type, String translation) {
        add(key.getDescriptionId() + "." + type, translation);
    }
}
