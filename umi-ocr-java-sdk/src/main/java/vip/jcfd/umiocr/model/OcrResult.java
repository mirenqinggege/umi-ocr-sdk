package vip.jcfd.umiocr.model;

import org.json.JSONObject;
import vip.jcfd.umiocr.util.JsonUtils;

/**
 * OCR 识别结果
 */
public class OcrResult {
    
    private int code;
    private Object data;
    private double score;
    private double time;
    private double timestamp;
    
    public static OcrResult fromJson(String json) {
        JSONObject obj = JsonUtils.parseObject(json);
        OcrResult result = new OcrResult();
        result.code = JsonUtils.getInt(obj, "code", 0);
        result.data = obj.has("data") ? obj.get("data") : null;
        result.score = JsonUtils.getDouble(obj, "score", 0.0);
        result.time = JsonUtils.getDouble(obj, "time", 0.0);
        result.timestamp = JsonUtils.getDouble(obj, "timestamp", 0.0);
        return result;
    }
    
    public int getCode() {
        return code;
    }
    
    public Object getData() {
        return data;
    }
    
    /**
     * 如果 data.format 为 text，返回文本内容
     */
    public String getDataAsString() {
        return data != null ? data.toString() : null;
    }
    
    public double getScore() {
        return score;
    }
    
    public double getTime() {
        return time;
    }
    
    public double getTimestamp() {
        return timestamp;
    }
    
    public boolean isSuccess() {
        return code == 100;
    }
    
    @Override
    public String toString() {
        return "OcrResult{" +
                "code=" + code +
                ", data=" + data +
                ", score=" + score +
                ", time=" + time +
                ", timestamp=" + timestamp +
                '}';
    }
}
