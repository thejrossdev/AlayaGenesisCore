package com.github.thejrossdev.alaya_core.data.providers;

import com.github.thejrossdev.alaya_core.Alaya_core;
import com.github.thejrossdev.alaya_core.common.constant.TranslateKeys;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.data.LanguageProvider;


public class LanguageProviderRu extends LanguageProvider {
    public LanguageProviderRu(PackOutput gen) {
        super(gen, Alaya_core.MODID, "ru_ru");
    }

    @Override
    protected void addTranslations() {
        // Jade
        add(TranslateKeys.JADE, "Система уровней");
        add(TranslateKeys.JADE_LEVEL_MAX, "§2Максимальный уровень достигнут");
        add(TranslateKeys.JADE_LEVEL_MOB, "§cУровень §c%d");
        add(TranslateKeys.JADE_LEVEL_PLAYER, "§6Уровень: §e%d");
        add(TranslateKeys.JADE_CONFIG_PLAYER_LEVEL, "Уровень игрока");
        add(TranslateKeys.JADE_CONFIG_MOB_LEVEL, "Уровень моба");

        // Respawn Sounds
        add(TranslateKeys.RESPAWN_REZERO, "Респавн Резеро");
        add(TranslateKeys.LEVEL_UP_SOUND, "Повышение уровня");

        // Leveling
        add(TranslateKeys.LEVELING_XP_GRAINED, "%s ОП §7| §eУровень %s: %s/%s ОП");
        add(TranslateKeys.LEVELING_LEVELS_EMPTY, "Данные по уровням недоступны.");
        add(TranslateKeys.LEVELING_LEVELS_HEADER, "Требуемый опыт по уровням:");
        add(TranslateKeys.LEVELING_LEVELS_ENTRY, "Уровень %d: %d ОП");
        add(TranslateKeys.LEVELING_INFO_LEVEL, "Ваш уровень: %d");
        add(TranslateKeys.LEVELING_INFO_XP, "Опыт: %d / %d");
        add(TranslateKeys.LEVELING_SET_LEVEL, "Ваш уровень установлен на %d.");
        add(TranslateKeys.LEVELING_SET_XP, "Ваш опыт установлен на %d.");
        add(TranslateKeys.LEVELING_LEVEL_UP, "§aПовышение уровня! Теперь вы §e%d§a уровня.");

        // Command
        add(TranslateKeys.COMMAND_PLAYER_ONLY, "Эту команду может использовать только игрок.");
        add(TranslateKeys.COMMAND_NO_PERM, "Необходимо быть в творческом режиме или иметь права оператора.");

        // Tooltips
        add(TranslateKeys.TOOLTIP_KEY_ALT, "§7Нажмите §eALT §7для подробностей");
        add(TranslateKeys.TOOLTIP_KEY_CTRL, "§7Нажмите §eCTRL §7для статистики");
        add(TranslateKeys.TOOLTIP_KEY_SHIFT, "§7Нажмите §eSHIFT §7для советов");
        add(TranslateKeys.TOOLTIP_KEY_ALT_CTRL, "§7Нажмите §eALT+CTRL §7для скрытых данных");

        // Status screen
        add(TranslateKeys.TABS_INVENTORY, "Инвентарь");
        add(TranslateKeys.TABS_LEVELING, "Статистика уровней");
        add(TranslateKeys.TABS_WIDGETS, "Виджеты");

        // Widget gallery
        add(TranslateKeys.WIDGETS_PLAYER, "Игрок");
        add(TranslateKeys.WIDGETS_ENTITY, "Сущность");
        add(TranslateKeys.WIDGETS_SHOW_PLAYER, "Показывать игрока");
        add(TranslateKeys.WIDGETS_FOLLOW_CURSOR, "Следить за курсором");
        add(TranslateKeys.WIDGETS_NAME, "Имя");
        add(TranslateKeys.WIDGETS_NAME_HINT, "Введите имя");
        add(TranslateKeys.WIDGETS_COUNT, "Количество");
        add(TranslateKeys.WIDGETS_MATERIAL, "Материал");
        add(TranslateKeys.WIDGETS_PICK_MATERIAL, "Выберите");
        add(TranslateKeys.WIDGETS_STATE, "Состояние");
        add(TranslateKeys.STATUS_LEVEL, "Уровень: %s");
        add(TranslateKeys.STATUS_XP, "%s / %s ОП");
        add(TranslateKeys.STATUS_MAX_LEVEL, "Максимальный уровень");
        add(TranslateKeys.STATUS_LEVEL_SHORT, "Ур. %s");
        add(TranslateKeys.STATUS_LEVEL_LABEL, "Уровень");
        add(TranslateKeys.STATUS_XP_LABEL, "Опыт");
        add(TranslateKeys.STATUS_XP_VALUE, "%s / %s");
        add(TranslateKeys.STATUS_PROGRESS_LABEL, "До следующего уровня");
        add(TranslateKeys.KEY_CATEGORY, "Alaya Core");
        add(TranslateKeys.KEY_OPEN_STATUS, "Открыть экран статуса");

        // Witch curse
        add(TranslateKeys.CURSE_APPLIED, "§5Ведьма прокляла вас. Проклятие не исчезнет само.");
        add(TranslateKeys.CURSE_LIFTED_BY_KILL, "§aВедьма мертва, и её проклятие снято.");
        add(TranslateKeys.CURSE_LIFTED_BY_POTION, "§aПроклятие снято.");
        add(TranslateKeys.CURSE_ALREADY_CURSED, "§7Вы уже прокляты.");
        add(TranslateKeys.CURSE_COMMAND_APPLIED, "§5Проклятие наложено на %s.");
        add(TranslateKeys.CURSE_COMMAND_CLEARED, "§aПроклятие снято с %s.");
        add(TranslateKeys.CURSE_COMMAND_TARGET_MISSING, "§cИгрок не найден.");

        // Effects and potions
        add("effect.alaya_core.witch_curse", "Проклятие ведьмы");
        add("effect.alaya_core.curse_break", "Снятие проклятия");
        add("item.minecraft.potion.effect.curse_break", "Зелье снятия проклятия");
        add("item.minecraft.splash_potion.effect.curse_break", "Взрывное зелье снятия проклятия");
        add("item.minecraft.lingering_potion.effect.curse_break", "Туманное зелье снятия проклятия");
        add("item.minecraft.tipped_arrow.effect.curse_break", "Стрела снятия проклятия");
    }

    public void specialText(Item key, String type, String translation) {
        add(key.getDescriptionId() + "." + type, translation);
    }
}
