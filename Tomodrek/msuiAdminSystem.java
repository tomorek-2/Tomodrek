package Tomodrek;

import arc.Core;
import arc.Events;
import arc.util.Log;
import mindustry.Vars;
import mindustry.game.Team;
import mindustry.game.EventType.GameOverEvent;
import mindustry.gen.Call;
import mindustry.gen.Groups;
import mindustry.gen.Player;
import mindustry.ui.Menus;
import mindustry.ui.builder.MenuBuilder;
import mindustry.ui.builder.MenuResult;
import mindustry.world.Block;
import mindustry.world.meta.BuildVisibility;
import mindustry.net.Administration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class msuiAdminSystem {

    private final Momodrek001 plugin;
    private int menuId = -1;

    private final Map<String, List<String>> playerLists =
        new HashMap<String, List<String>>();

    private final Map<String, String> selectedTargets =
        new HashMap<String, String>();
    private final Map<String, String> selectedConfigKeys = new HashMap<>();
    private final Map<String, String> selectedConfigFiles =
            new HashMap<>();
    public msuiAdminSystem(Momodrek001 plugin) {
        this.plugin = plugin;
    }

    public void init() {
        menuId = Menus.registerMenuBuilder(this::handleResult);
    }

    public void show(Player player) {
        if (!authorized(player)) return;

        LoadJSONConfig.loadConfig();
        showMain(player);
    }

    private boolean authorized(Player player) {
        return player != null
            && player.con != null
            && LoadJSONConfig.isModer(player.uuid(), player);
    }

    private boolean russian(Player player) {
        return player.locale() != null && player.locale().equals("ru");
    }

    private void open(Player player, String title, String body) {
        open(player, title, body, false);
    }

    private void open(Player player, String title, String body, boolean fillScreen) {
        if (!authorized(player) || menuId < 0) return;

        MenuBuilder.of(body)
            .id(menuId)
            .title(title)
            .hideOnClick(true)
            .fillScreen(fillScreen)
            .show(player);
    }

    private StringBuilder beginMenu(String heading, String subtitle) {
        StringBuilder body = new StringBuilder(1024);
        String texture = "blast-mixer";
        body.append("defaults{\n")
            .append("pad: 6\n")
            .append("}\n")
            .append("table{\n")
            .append("background: button\n")
            .append("image{\n")
            .append("region: \"").append(texture).append("\"\n")
            .append("size: 256\n")
            .append("}\n")
            .append("margin: 8\n")
            .append("defaults{\n")
            .append("pad: 5\n")
            .append("}\n")
            .append("label{\n")
            .append("text: \"[accent]")
            .append(safeDslText(heading))
            .append("\"\n")
            .append("style: outlineLabel\n")
            .append("labelAlign: center\n")
            .append("fillX: true\n")
            .append("height: 38\n")
            .append("}\nrow\n");

        if (subtitle != null && !subtitle.isEmpty()) {
            body.append("label{\n")
                .append("text: \"[lightgray]")
                .append(safeDslText(subtitle))
                .append("\"\n")
                .append("style: monoLabel\n")
                .append("labelAlign: center\n")
                .append("fillX: true\n")
                .append("}\nrow\n");
        }

        return body;
    }

    private void appendLabel(StringBuilder body, String text) {
        body.append("label{\n")
            .append("text: \"")
            .append(safeDslText(text))
            .append("\"\n")
            .append("fillX: true\n")
            .append("}\nrow\n");
    }

    private void appendButton(StringBuilder body, String text, String action) {
        appendButton(body, text, action, 50, "flatBordert");
    }

    private void appendButton(StringBuilder body, String text, String action, int height, String style) {
        body.append("button{\n")
            .append("text: \"")
            .append(safeDslText(text))
            .append("\"\n")
            .append("style: ")
            .append(style)
            .append("\n")
            .append("fillX: true\n")
            .append("height: ")
            .append(height)
            .append("\n")
            .append("clicked: ")
            .append(action)
            .append("\n")
            .append("}\nrow\n");
    }

    private String finishMenu(StringBuilder body) {
        body.append("}\n");
        return body.toString();
    }

    private void showMain(Player player) {
        boolean ru = russian(player);

        StringBuilder body = beginMenu(
            "MOMODREK001",
            ru ? "Панель Администратирования" : "ADMINISTRATION PANEL"
        );

        appendButton(body,
            ru ? "Игроки и модерация" : "Players and moderation",
            "players",
            58,
            "flatBordert"
        );

        appendButton(body,
            ru ? "Действия сервера" : "Server actions",
            "other",
            58,
            "flatBordert"
        );

        appendButton(body,
            ru ? "Статистика" : "Statistics",
            "stats",
            58,
            "flatBordert"
        );
        appendButton(
                body,
                ru ? "Конфигурация" : "Configuration",
                "config_editor",
                48,
                "flatBordert"
        );

        open(
            player,
            ru ? "Панель администратора" : "Administration",
            finishMenu(body)
        );
    }
    private void showConfigEditor(Player player) {
        boolean ru = russian(player);

        StringBuilder body = beginMenu(
                ru ? "РЕДАКТОР КОНФИГУРАЦИИ" : "CONFIGURATION EDITOR",
                ru ? "Выберите файл для редактирования" : "Select configuration file"
        );

        body.append("pane{\n")
                .append("height: 180\n")
                .append("fillX: true\n")
                .append("defaults{\n")
                .append("pad: 5\n")
                .append("}\n");

        appendButton(
                body,
                "admins.json",
                "edit_admins",
                55,
                "flatBordert"
        );

        appendButton(
                body,
                "ConfigObject.json",
                "edit_config",
                55,
                "flatBordert"
        );

        body.append("}\nrow\n");

        appendButton(
                body,
                ru ? "← Назад" : "← Back",
                "back",
                48,
                "grayt"
        );

        open(
                player,
                ru ? "Конфигурация" : "Configuration",
                finishMenu(body)
        );
    }
    private void showConfigEntryEditor(Player player, String config, String key) {
        boolean ru = russian(player);

        StringBuilder body = beginMenu(
                ru ? "ИЗМЕНЕНИЕ ПАРАМЕТРА" : "EDIT CONFIGURATION",
                (ru ? "Ключ: " : "Key: ") + key
        );

        String currentValue = LoadJSONConfig.GetConfigEntry(config, key);

        body.append("pane{\n")
                .append("height: 180\n")
                .append("fillX: true\n")
                .append("defaults{\n")
                .append("pad: 5\n")
                .append("}\n");

        appendLabel(body, "[accent]" + (ru ? "Новое значение" : "New value"));

        body.append("field{\n")
                .append("id: config_value\n")
                .append("text: \"").append(safeDslText(currentValue)).append("\"\n")
                .append("growX: true\n")
                .append("}\n");

        body.append("}\nrow\n");

        appendButton(
                body,
                ru ? "Сохранить" : "Save",
                config.equals("admins") ? "save_admins" : "save_config",
                52,
                "flatBordert"
        );

        appendButton(body, ru ? "← Назад" : "← Back", "back_config", 48, "grayt");

        open(
                player,
                ru ? "Редактор параметров" : "Parameter editor",
                finishMenu(body)
        );
    }
    private void showPlayers(Player player) {
        boolean ru = russian(player);
        List<String> uuids = new ArrayList<String>();

        StringBuilder body = beginMenu(
            ru ? "ИГРОКИ ОНЛАЙН" : "ONLINE PLAYERS",
            ru ? "Выбери игрока для модерации" : "Select a player to moderate"
        );

        body.append("pane{\n")
            .append("height: 430\n")
            .append("fillX: true\n")
            .append("defaults{\n")
            .append("pad: 3\n")
            .append("}\n");

        int index = 0;

        for (Player target : Groups.player) {
            if (target == null || target.uuid() == null) continue;

            uuids.add(target.uuid());

            String text = target.name
                + "  [lightgray]"
                + target.uuid();

            appendButton(body, text, "select_" + index, 46, "grayt");
            index++;
        }

        if (uuids.isEmpty()) {
            body.append("label{\n")
                .append("text: \"")
                .append(ru ? "[lightgray]Нет игроков онлайн" : "[lightgray]No players online")
                .append("\"\n")
                .append("labelAlign: center\n")
                .append("fillX: true\n")
                .append("}\nrow\n");
        }

        body.append("}\nrow\n");
        appendButton(body, ru ? "← Назад" : "← Back", "back", 48, "grayt");

        playerLists.put(player.uuid(), uuids);

        open(
            player,
            ru ? "Модерация игроков" : "Player moderation",
            finishMenu(body),
            true
        );
    }

    private void changePrefix(String uuid, String prefix) {
        if(prefix.isEmpty()) return;
        Player player = null;
        for (Player playerInFor : Groups.player) {
            if (playerInFor != null && playerInFor.uuid().equals(uuid)) {
                player = playerInFor;
            }
        }
        if(player == null) return;
        Log.info("Name before: @", player.name);
        Log.info("Stored prefix: @", LoadJSONConfig.DataStorePrefix.get(uuid));
        player.name = player.name.substring((LoadJSONConfig.DataStorePrefix.containsKey(uuid) ? (LoadJSONConfig.DataStorePrefix.get(uuid).isEmpty() ? 0 : LoadJSONConfig.DataStorePrefix.get(uuid).length() + 2) : 0));
        LoadJSONConfig.AddPrefixPlayer(uuid, prefix);
        player.name = "[" + prefix + "] [white]" + player.name;
        Log.info("Name after: @", player.name);
    }
    private void changePrefixPlayer(Player moderator) {
        if (!authorized(moderator)) return;

        String uuid = selectedTargets.get(moderator.uuid());

        if (uuid == null || findOnline(uuid) == null) {
            moderator.sendMessage("[scarlet]Игрок не найден.");
            showPlayers(moderator);
            return;
        }

        boolean ru = russian(moderator);

        StringBuilder body = beginMenu(
                ru ? "ИЗМЕНИТЬ ПРЕФИКС" : "CHANGE PREFIX",
                ru ? "Введите новый префикс игрока" : "Enter the player's new prefix"
        );

        body.append("field{\n")
                .append("id: prefix\n")
                .append("growX: true\n")
                .append("}\nrow\n");

        appendButton(
                body,
                ru ? "Сохранить префикс" : "Save prefix",
                "set_prefix",
                50,
                "flatBordert"
        );

        appendButton(
                body,
                ru ? "← Назад" : "← Back",
                "back_prefix",
                48,
                "grayt"
        );

        open(
                moderator,
                ru ? "Префикс игрока" : "Player prefix",
                finishMenu(body)
        );
    }
    private void showTargetActions(Player player, String uuid) {
        Player target = findOnline(uuid);

        if (target == null) {
            player.sendMessage(
                russian(player)
                    ? "[scarlet]Игрок уже не в сети."
                    : "[scarlet]Player is no longer online."
            );
            showPlayers(player);
            return;
        }

        selectedTargets.put(player.uuid(), uuid);

        boolean ru = russian(player);
        String targetName = target.name == null ? "" : target.name;

        StringBuilder body = beginMenu(
            ru ? "МОДЕРАЦИЯ ИГРОКА" : "PLAYER MODERATION",
            targetName
        );

        appendLabel(body, "[lightgray]UUID: " + uuid);

        body.append("pane{\n")
            .append("height: 440\n")
            .append("fillX: true\n")
            .append("defaults{\n")
            .append("pad: 3\n")
            .append("}\n");

        appendButton(body, ru ? "Отключить игрока" : "Kick player", "kick", 48, "flatBordert");
        appendButton(body, ru ? "Бан на 1 день" : "Ban for 1 day", "day", 48, "flatBordert");
        appendButton(body, ru ? "Бан на 1 неделю" : "Ban for 1 week", "week", 48, "flatBordert");
        appendButton(body, ru ? "Бан на 1 месяц" : "Ban for 1 month", "month", 48, "flatBordert");
        appendButton(body, ru ? "Постоянный бан по UUID" : "Permanent UUID ban", "permanent", 48, "flatBordert");
        appendButton(body, ru ? "Снять бан по UUID" : "Unban UUID", "unban", 48, "grayt");
        appendButton(body, ru ? "Перенаправить на локальный сервер" : "Redirect to local server", "redirect", 48, "grayt");
        appendButton(body, ru ? "Переключить статус администратора" : "Toggle administrator", "admin", 48, "grayt");
        appendButton(body, ru ? "Теневой бан" : "Shadow ban", "shadow", 48, "flatBordert");
        appendButton(body, ru ? "Сменить префикс игрока" : "Change player's prefix", "changePrefix", 48, "flatBordert");
        body.append("}\nrow\n");
        appendButton(body, ru ? "← К списку игроков" : "← Player list", "back_players", 48, "grayt");

        open(
            player,
            (ru ? "Наказание: " : "Moderate: ") + targetName,
            finishMenu(body),
            true
        );
    }

    private void showOther(Player player) {
        boolean ru = russian(player);

        StringBuilder body = beginMenu(
            ru ? "ДЕЙСТВИЯ СЕРВЕРА" : "SERVER ACTIONS",
            ru ? "Управление текущей игровой сессией" : "Manage the current game session"
        );

        appendButton(body,
            ru ? "Завершить текущую игру" : "End current game",
            "gameover",
            54,
            "flatBordert"
        );

        appendButton(body,
            ru ? "Сохранить данные" : "Save data",
            "save",
            54,
            "flatBordert"
        );

        appendButton(body,
            ru ? "Показать все блоки в меню строительства" : "Show all blocks in build menu",
            "blocks",
            54,
            "flatBordert"
        );

        appendButton(body, ru ? "← Назад" : "← Back", "back", 48, "grayt");

        open(
            player,
            ru ? "Действия сервера" : "Server actions",
            finishMenu(body)
        );
    }

    private void showStats(Player player) {
        boolean ru = russian(player);
        long memoryMb = Runtime.getRuntime().totalMemory() / 1024L / 1024L;

        StringBuilder body = beginMenu(
            ru ? "СТАТИСТИКА" : "STATISTICS",
            ru ? "Счётчики активности плагина" : "Plugin activity counters"
        );

        appendLabel(body, (ru ? "[white]Игроков зашло: " : "[white]Players joined: ") + plugin.online001);
        appendLabel(body, (ru ? "[white]Игроков вышло: " : "[white]Players left: ") + plugin.online002);
        appendLabel(body, (ru ? "[white]Блоков построено: " : "[white]Blocks built: ") + plugin.online003);
        appendLabel(body, (ru ? "[white]Юнитов захвачено: " : "[white]Units controlled: ") + plugin.online004);
        appendLabel(body, (ru ? "[white]Сообщений в чате: " : "[white]Chat messages: ") + plugin.online005);
        appendLabel(body, "[lightgray]RAM: " + memoryMb + " MB");

        appendButton(body, ru ? "← Назад" : "← Back", "back", 48, "grayt");

        open(
            player,
            ru ? "Статистика" : "Statistics",
            finishMenu(body)
        );
    }

    private void handleResult(Player player, MenuResult result) {
        if (!authorized(player) || result == null || result.wasCancelled()) {
            return;
        }

        LoadJSONConfig.loadConfig();

        String action = result.result;
        if (action == null) return;

        switch (action) {
            case "players":
                showPlayers(player);
                break;

            case "other":
                showOther(player);
                break;

            case "stats":
                showStats(player);
                break;

            case "back":
                showMain(player);
                break;

            case "back_players":
                showPlayers(player);
                break;

            case "gameover":
                Events.fire(new GameOverEvent(Team.derelict));
                player.sendMessage(
                    russian(player)
                        ? "[green]Событие завершения игры отправлено."
                        : "[green]Game-over event fired."
                );
                showOther(player);
                break;

            case "save":
                Core.settings.manualSave();
                Vars.netServer.admins.save();
                LoadJSONConfig.SaveShadowBansList();

                Log.warn(
                    "Admin saved server data: "
                    + player.uuid()
                    + " @ "
                    + player.ip()
                );

                player.sendMessage(
                    russian(player)
                        ? "[green]Данные сохранены."
                        : "[green]Data saved."
                );
                showOther(player);
                break;

            case "blocks":
                for (Block block : Vars.content.blocks()) {
                    block.buildVisibility = BuildVisibility.shown;
                }

                player.sendMessage(
                    russian(player)
                        ? "[green]Все блоки показаны."
                        : "[green]All blocks are now visible."
                );
                showOther(player);
                break;

            case "kick":
            case "day":
            case "week":
            case "month":
            case "permanent":
            case "unban":
            case "redirect":
            case "admin":
            case "shadow":
                executePlayerAction(player, action);
                break;
            case "changePrefix":
                changePrefixPlayer(player);
                break;

            case "set_prefix": {
                String uuid = selectedTargets.get(player.uuid());

                if (uuid == null || findOnline(uuid) == null) {
                    player.sendMessage("[scarlet]Игрок больше не в сети.");
                    showPlayers(player);
                    break;
                }

                String prefix = result.getString("prefix", "").trim();

                if (prefix.length() > 64) {
                    player.sendMessage("[scarlet]Префикс слишком длинный. Максимум 64 символа.");
                    changePrefixPlayer(player);
                    break;
                }

                changePrefix(uuid, prefix);

                player.sendMessage(
                        prefix.isEmpty()
                                ? "[green]Префикс снят."
                                : "[green]Префикс изменён: " + prefix
                );

                showTargetActions(player, uuid);
                break;
            }

            case "back_prefix": {
                String uuid = selectedTargets.get(player.uuid());

                if (uuid != null) {
                    showTargetActions(player, uuid);
                } else {
                    showPlayers(player);
                }
                break;
            }
            case "config_editor":
                showConfigEditor(player);
                break;
            case "edit_admins":
                showConfigKeys(player, "admins");
                break;

            case "edit_config":
                showConfigKeys(player, "config");
                break;
            case "back_config": {
                String config = selectedConfigFiles.get(player.uuid());

                if (config != null) {
                    showConfigKeys(player, config);
                } else {
                    showConfigEditor(player);
                }

                break;
            }

            case "save_admins":
            case "save_config": {
                String value = result.getString("config_value", "");

                boolean admins = result.is("save_admins");

                String config = admins ? "admins" : "config";
                String key = selectedConfigKeys.get(player.uuid());

                if (key == null) {
                    player.sendMessage("[scarlet]Параметр не выбран.");
                    showConfigEditor(player);
                    break;
                }

                LoadJSONConfig.SaveConfigEntry(config, key, value);

                player.sendMessage("[green]Значение сохранено.");

                showConfigEntryEditor(player, config, key);
                break;
            }

            default:
                if (action.startsWith("select_config_")) {
                    String config = selectedConfigFiles.get(player.uuid());

                    if (config == null) {
                        showConfigEditor(player);
                        break;
                    }

                    String key = action.substring("select_config_".length());

                    selectedConfigKeys.put(player.uuid(), key);

                    showConfigEntryEditor(player, config, key);

                } else if (action.startsWith("select_")) {
                    selectPlayer(player, action.substring("select_".length()));
                }

                break;
        }
    }
    private void showConfigKeys(Player player, String config) {
        boolean ru = russian(player);

        selectedConfigFiles.put(player.uuid(), config);

        String[] keys = config.equals("admins")
                ? new String[]{"rootAdmins", "admins", "moders", "reserve", "ip"}
                : LoadJSONConfig.GetConfigKeys();

        StringBuilder body = beginMenu(
                ru ? "ВЫБОР ПАРАМЕТРА" : "SELECT PARAMETER",
                ru ? "Выберите параметр для изменения" : "Select parameter to edit"
        );

        body.append("pane{\n")
                .append("height: 350\n")
                .append("fillX: true\n")
                .append("defaults{\n")
                .append("pad: 4\n")
                .append("}\n");

        for (String key : keys) {
            appendButton(
                    body,
                    key,
                    "select_config_" + key,
                    45,
                    "flatBordert"
            );
        }
        Log.info("[MSUI DEBUG] showConfigKeys called");
        Log.info("[MSUI DEBUG] Config: @", config);
        Log.info("[MSUI DEBUG] Keys count: @", keys.length);

        body.append("}\nrow\n");

        appendButton(
                body,
                ru ? "← Назад" : "← Back",
                "config_editor",
                48,
                "grayt"
        );

        open(player, ru ? "Параметры" : "Parameters", finishMenu(body));
    }
    private void selectPlayer(Player moderator, String rawIndex) {
        try {
            int index = Integer.parseInt(rawIndex);
            List<String> list = playerLists.get(moderator.uuid());

            if (list == null || index < 0 || index >= list.size()) {
                return;
            }

            showTargetActions(moderator, list.get(index));
        } catch (NumberFormatException exception) {
            Log.warn("Invalid MSUI player index from " + moderator.uuid());
        }
    }

    private void executePlayerAction(Player moderator, String action) {
        String uuid = selectedTargets.get(moderator.uuid());
        if (uuid == null) return;

        Administration.PlayerInfo info = Vars.netServer.admins.getInfo(uuid);
        Player target = findOnline(uuid);
        boolean ru = russian(moderator);

        if (info == null) {
            moderator.sendMessage(
                ru
                    ? "[scarlet]Нет сохранённой информации об этом UUID."
                    : "[scarlet]No server record for this UUID."
            );
            showPlayers(moderator);
            return;
        }

        switch (action) {
            case "kick":
                if (target == null) {
                    moderator.sendMessage(ru ? "Игрок уже не в сети." : "Player is offline.");
                    break;
                }

                target.con.kick(
                    ru ? "Отключены модератором." : "Kicked by a moderator.",
                    0
                );
                break;

            case "day":
                timedBan(moderator, target, info, 24L * 60L * 60L * 1000L, ru ? "1 день" : "1 day");
                break;

            case "week":
                timedBan(moderator, target, info, 7L * 24L * 60L * 60L * 1000L, ru ? "1 неделю" : "1 week");
                break;

            case "month":
                timedBan(moderator, target, info, 30L * 24L * 60L * 60L * 1000L, ru ? "1 месяц" : "1 month");
                break;

            case "permanent":
                if (!LoadJSONConfig.isAdmin(moderator.uuid(), moderator)) {
                    moderator.sendMessage(
                        ru
                            ? "[scarlet]Нужны права администратора."
                            : "[scarlet]Administrator permission required."
                    );
                    break;
                }

                Vars.netServer.admins.banPlayerID(info.id);
                if (target != null) {
                    target.con.kick(
                        ru ? "Постоянный бан." : "Permanently banned.",
                        0
                    );
                }
                break;

            case "unban":
                if (!LoadJSONConfig.isAdmin(moderator.uuid(), moderator)) {
                    moderator.sendMessage(
                        ru
                            ? "[scarlet]Нужны права администратора."
                            : "[scarlet]Administrator permission required."
                    );
                    break;
                }

                Vars.netServer.admins.unbanPlayerID(info.id);
                break;

            case "redirect":
                if (target == null) {
                    moderator.sendMessage(ru ? "Игрок не в сети." : "Player is offline.");
                    break;
                }

                Call.connect(target.con, "127.0.0.1", 6567);
                break;

            case "admin":
                if (!LoadJSONConfig.isAdmin(moderator.uuid(), moderator)) {
                    moderator.sendMessage(
                        ru
                            ? "[scarlet]Нужны права администратора."
                            : "[scarlet]Administrator permission required."
                    );
                    break;
                }

                if (target == null) {
                    moderator.sendMessage(ru ? "Игрок не в сети." : "Player is offline.");
                    break;
                }

                if (target.admin()) {
                    Vars.netServer.admins.unAdminPlayer(info.id);
                    target.admin = false;
                } else {
                    Vars.netServer.admins.adminPlayer(info.id, target.con.usid);
                    target.admin = true;
                }
                break;

            case "shadow":
                LoadJSONConfig.AddMutedPlayer(uuid);
                break;

            default:
                return;
        }

        showTargetActions(moderator, uuid);
    }

    private void timedBan(
        Player moderator,
        Player target,
        Administration.PlayerInfo info,
        long duration,
        String label
    ) {
        if (target == null) {
            moderator.sendMessage(
                russian(moderator)
                    ? "[scarlet]Для временного бана игрок должен быть онлайн."
                    : "[scarlet]Player must be online for a timed ban."
            );
            return;
        }

        Vars.netServer.admins.handleKicked(info.id, info.lastIP, duration);
        target.con.kick(
            (russian(moderator) ? "Наказание на " : "Banned for ") + label,
            duration
        );
    }

    private Player findOnline(String uuid) {
        return Groups.player.find(
            player -> player.uuid() != null && player.uuid().equals(uuid)
        );
    }

    private String safeDslText(String value) {
        if (value == null) return "";

        return value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", " ")
            .replace("\r", " ")
            .replace("{", "(")
            .replace("}", ")")
            .replace(String.valueOf((char) 59), " ");
    }
}
