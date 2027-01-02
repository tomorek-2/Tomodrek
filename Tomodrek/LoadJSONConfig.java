package Tomodrek;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import arc.Core;
import arc.files.Fi;
import arc.util.Log;
import arc.util.serialization.Json;
import arc.util.serialization.JsonReader;
import arc.util.serialization.JsonValue;
import mindustry.gen.Player;

public class LoadJSONConfig {
    public static HashSet<String> DataStoreMuted = new HashSet();
    public static HashMap<String, String> DataStorePrefix = new HashMap<>();
    public static HashMap<String, String> getStringList = new HashMap();
    public static HashMap<String, Integer> getIntList = new HashMap();
    public static String[] shadowBanList001;
    public static String[] prefixList001;
    static Fi DataStore = Core.files.local("config/config/DataStore.json");
    static Fi fileAdminChecker = Core.files.local("config/config/admins.json");
    static Fi fileConfigObject = Core.files.local("config/config/ConfigObject.json");
    private static String[] rootAdmins = {"", ""};
    private static String[] admins = {"", ""};
    private static String[] moders = {"75ZDpZN1EzIAAAAA1jY3ZQ==", ""};
    private static String[] reserve = {"uuid-reserve-1", "uuid-reserve-2"};
    //  private static String[] ip = new String[]{"127.0.0.1", "94"};
    public static HashSet<String> ip = new HashSet();

    LoadJSONConfig() {
    }

    public static void loadConfig() {
        try {
            if (!DataStore.exists()) {
                Log.warn("Файл конфигурации не найден по пути: " + DataStore.path(), new Object[0]);
                return;
            }
            String contentA = fileAdminChecker.readString();
            JsonValue jsonA = new JsonReader().parse(contentA);
            rootAdmins = jsonA.get("rootAdmins").asStringArray();
            admins = jsonA.get("admins").asStringArray();
            moders = jsonA.get("moders").asStringArray();
            reserve = jsonA.get("reserve").asStringArray();
            Collections.addAll(ip, jsonA.get("ip").asStringArray());

            String contentS = DataStore.readString();
            JsonValue jsonS = (new JsonReader()).parse(contentS);
            shadowBanList001 = jsonS.get("shadowBan").asStringArray();
            prefixList001 = jsonS.get("prefix").asStringArray();
            if (shadowBanList001 == null) {
                return;
            }
            DataStoreMuted.clear();
            for (String uuid : shadowBanList001) {
                if (uuid != null) {
                    DataStoreMuted.add(uuid);
                }
            }
            DataStorePrefix.clear();

            if (prefixList001 != null) {
                for (String entry : prefixList001) {
                    if (entry == null) continue;

                    int separator = entry.indexOf(':');

                    if (separator <= 0) {
                        Log.warn("Некорректная запись префикса: " + entry);
                        continue;
                    }

                    String uuid = entry.substring(0, separator);
                    String prefix = entry.substring(separator + 1);

                    DataStorePrefix.put(uuid, prefix);
                }
            }
            String content003 = fileConfigObject.readString();
            JsonValue json003 = new JsonReader().parse(content003);

            for (JsonValue child = json003.child(); child != null; child = child.next()) {
                if (child.isString()) getStringList.put(child.name, child.asString());
                if (child.isNumber()) getIntList.put(child.name, child.asInt());
            }


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static boolean contains(String[] array, String value, Player player) {

        for (String item : array) {
            if (item.equals(value)) {
                if (ip.contains(player.ip())) return true;
            }
        }
        return false;
    }

    public static boolean PlayerShadowBanned(String uuid) {
        return DataStoreMuted.contains(uuid);
    }

    public static void AddMutedPlayer(String uuid) {
        if (uuid != null) {
            DataStoreMuted.add(uuid);
        }
    }

    public static void AddPrefixPlayer(String uuid, String prefix) {
        if (uuid == null || prefix == null) return;

        DataStorePrefix.put(uuid, prefix);
        SaveShadowBansList();
    }

    public static String GetPrefixPlayer(String uuid) {
        if (uuid == null) return "";

        return DataStorePrefix.getOrDefault(uuid, "");
    }

    public static void SaveShadowBansList() {
        if (DataStore.exists()) {
            HashMap<String, Object> wrapper = new HashMap();
            wrapper.put("shadowBan", DataStoreMuted.toArray(new String[0]));
            String[] prefixes = new String[DataStorePrefix.size()];
            int index = 0;

            for (HashMap.Entry<String, String> entry : DataStorePrefix.entrySet()) {
                prefixes[index++] = entry.getKey() + ":" + entry.getValue();
            }

            wrapper.put("prefix", prefixes);
            Json json = new Json();
            DataStore.writeString(json.prettyPrint(wrapper));
        }

    }

    public static int getLevel(String uuid, Player player) {
        if (contains(rootAdmins, uuid, player)) return 0;
        if (contains(admins, uuid, player)) return 1;
        if (contains(moders, uuid, player)) return 2;
        if (contains(reserve, uuid, player)) return 3;
        return 4;
    }

    public static boolean isRoot(String uuid, Player player) {
        return getLevel(uuid, player) == 0;
    }

    public static boolean isAdmin(String uuid, Player player) {
        return getLevel(uuid, player) <= 1;
    }

    public static boolean isModer(String uuid, Player player) {
        return getLevel(uuid, player) <= 2;
    }

    public static boolean isReserve(String uuid, Player player) {
        return getLevel(uuid, player) <= 3;
    }

    static public String getConfig(String ObjectS) {
        String output002 = getStringList.get(ObjectS);
        if (output002 == null) {
            Log.err("В Tomodrek.LoadJSONConfig, в getConfig ошибка:   " + ObjectS + " Вызвал null, output001 будет: 'null'");
            return "null";
        }
        return output002;

    }

    public static int getConfigInt(String ObjectS) {
        //  int output002 = GetIntList.get(ObjectS);

        return getIntList.getOrDefault(ObjectS, 60);
    }

    public static String[] GetConfigKeys() {


        HashSet<String> keys = new HashSet<>();
        keys.addAll(getStringList.keySet());
        keys.addAll(getIntList.keySet());


        return keys.toArray(new String[0]);
    }


    public static String GetConfigEntry(String config, String key) {
        try {
            if (config.equals("admins")) {
                if (!fileAdminChecker.exists()) return "";

                JsonValue root = new JsonReader().parse(fileAdminChecker.readString());
                JsonValue field = root.get(key);

                if (field == null) return "";

                if (field.isArray()) {
                    StringBuilder result = new StringBuilder();

                    for (JsonValue child = field.child(); child != null; child = child.next()) {
                        if (result.length() > 0) result.append(", ");
                        result.append(child.asString());
                    }

                    return result.toString();
                }

                return "";
            }

            if (config.equals("config")) {
                String value = getStringList.get(key);

                if (value != null) return value;

                Integer number = getIntList.get(key);

                return number == null ? "" : number.toString();
            }

        } catch (Exception e) {
            Log.err("Ошибка чтения параметра: " + key);
            e.printStackTrace();
        }

        return "";
    }
    public static void SaveConfigEntry(String config, String key, String value) {
        if (config == null || key == null || value == null) return;
        try {
            if (config.equals("admins")) {
                // Для admins.json оставляем стандартный Json, так как там массивы и он работает нормально
                HashMap<String, Object> data = new HashMap<>();
                String[] values = value.trim().isEmpty() ? new String[0] : value.split("\\s*,\\s*");

                switch (key) {
                    case "rootAdmins": rootAdmins = values; break;
                    case "admins": admins = values; break;
                    case "moders": moders = values; break;
                    case "reserve": reserve = values; break;
                    case "ip":
                        ip.clear();
                        Collections.addAll(ip, values);
                        break;
                    default:
                        Log.warn("Неизвестный ключ в admins.json: " + key);
                        return;
                }

                data.put("rootAdmins", rootAdmins);
                data.put("admins", admins);
                data.put("moders", moders);
                data.put("reserve", reserve);
                data.put("ip", ip.toArray(new String[0]));

                Json json = new Json();
                json.setTypeName(null); // Убираем мусорное поле "class"
                fileAdminChecker.writeString(json.prettyPrint(data));


            } else if (config.equals("config")) {
                // 1. Определяем тип и обновляем мапы
                boolean isNumber = false;
                int numberValue = 0;
                try {
                    numberValue = Integer.parseInt(value.trim());
                    isNumber = true;
                } catch (NumberFormatException ignored) {}

                if (isNumber) {
                    getIntList.put(key, numberValue);
                    getStringList.remove(key);
                } else {
                    getStringList.put(key, value);
                    getIntList.remove(key);
                }

                // 2. СОБИРАЕМ JSON ВРУЧНУЮ (Полностью обходит баги Arc Json)
                StringBuilder sb = new StringBuilder();
                sb.append("{\n");

                int totalEntries = getStringList.size() + getIntList.size();
                int currentEntry = 0;

                // Записываем строки
                for (String k : getStringList.keySet()) {
                    sb.append("\t\"").append(escapeJson(k)).append("\": \"")
                            .append(escapeJson(getStringList.get(k))).append("\"");
                    if (++currentEntry < totalEntries) sb.append(",");
                    sb.append("\n");
                }

                // Записываем числа
                for (String k : getIntList.keySet()) {
                    sb.append("\t\"").append(escapeJson(k)).append("\": ")
                            .append(getIntList.get(k));
                    if (++currentEntry < totalEntries) sb.append(",");
                    sb.append("\n");
                }

                sb.append("}");

                // 3. Сохраняем
                fileConfigObject.writeString(sb.toString());
                Log.info("Конфигурация сохранена (идеально плоская): @ -> @", key, value);

            } else {
                Log.warn("Неизвестный файл конфигурации: " + config);
            }
        } catch (Exception e) {
            Log.err("Ошибка сохранения конфигурации: " + config + ", ключ: " + key);
            e.printStackTrace();
        }
    }

    // Вспомогательный метод для экранирования кавычек и переносов строк в JSON
    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
