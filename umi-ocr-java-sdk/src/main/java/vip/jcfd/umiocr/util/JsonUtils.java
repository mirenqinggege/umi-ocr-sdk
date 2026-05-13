package vip.jcfd.umiocr.util;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * JSON 工具类
 */
public class JsonUtils {
    
    /**
     * 解析 JSON 字符串为 JSONObject
     */
    public static JSONObject parseObject(String json) {
        return new JSONObject(json);
    }
    
    /**
     * 解析 JSON 字符串为 JSONArray
     */
    public static JSONArray parseArray(String json) {
        return new JSONArray(json);
    }
    
    /**
     * 从 JSONObject 获取字符串，如果不存在则返回 null
     */
    public static String getString(JSONObject obj, String key) {
        return obj.has(key) && !obj.isNull(key) ? obj.getString(key) : null;
    }
    
    /**
     * 从 JSONObject 获取整数，如果不存在则返回默认值
     */
    public static int getInt(JSONObject obj, String key, int defaultValue) {
        return obj.has(key) && !obj.isNull(key) ? obj.getInt(key) : defaultValue;
    }
    
    /**
     * 从 JSONObject 获取布尔值，如果不存在则返回默认值
     */
    public static boolean getBoolean(JSONObject obj, String key, boolean defaultValue) {
        return obj.has(key) && !obj.isNull(key) ? obj.getBoolean(key) : defaultValue;
    }
    
    /**
     * 从 JSONObject 获取 double，如果不存在则返回默认值
     */
    public static double getDouble(JSONObject obj, String key, double defaultValue) {
        return obj.has(key) && !obj.isNull(key) ? obj.getDouble(key) : defaultValue;
    }
    
    /**
     * 从 JSONObject 获取 JSONObject，如果不存在则返回 null
     */
    public static JSONObject getJSONObject(JSONObject obj, String key) {
        return obj.has(key) && !obj.isNull(key) ? obj.getJSONObject(key) : null;
    }
    
    /**
     * 从 JSONObject 获取 JSONArray，如果不存在则返回 null
     */
    public static JSONArray getJSONArray(JSONObject obj, String key) {
        return obj.has(key) && !obj.isNull(key) ? obj.getJSONArray(key) : null;
    }
    
    /**
     * Map 转 JSONObject
     */
    public static JSONObject fromMap(Map<String, Object> map) {
        JSONObject json = new JSONObject();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            json.put(entry.getKey(), entry.getValue());
        }
        return json;
    }
    
    /**
     * JSONObject 转 Map
     */
    public static Map<String, Object> toMap(JSONObject json) {
        Map<String, Object> map = new HashMap<>();
        for (String key : json.keySet()) {
            Object value = json.get(key);
            if (value instanceof JSONObject) {
                map.put(key, toMap((JSONObject) value));
            } else if (value instanceof JSONArray) {
                map.put(key, value.toString());
            } else {
                map.put(key, value);
            }
        }
        return map;
    }
}
