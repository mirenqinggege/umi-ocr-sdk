package vip.jcfd.umiocr.model;

import org.json.JSONObject;
import vip.jcfd.umiocr.util.JsonUtils;

/**
 * 文档识别结果
 */
public class DocResult {
    
    private int code;
    private int processedCount;
    private int pagesCount;
    private boolean isDone;
    private String state;
    private Object data;
    
    public static DocResult fromJson(String json) {
        JSONObject obj = JsonUtils.parseObject(json);
        DocResult result = new DocResult();
        result.code = JsonUtils.getInt(obj, "code", 0);
        result.processedCount = JsonUtils.getInt(obj, "processed_count", 0);
        result.pagesCount = JsonUtils.getInt(obj, "pages_count", 0);
        result.isDone = JsonUtils.getBoolean(obj, "is_done", false);
        result.state = JsonUtils.getString(obj, "state");
        result.data = obj.has("data") ? obj.get("data") : null;
        return result;
    }
    
    public int getCode() {
        return code;
    }
    
    public int getProcessedCount() {
        return processedCount;
    }
    
    public int getPagesCount() {
        return pagesCount;
    }
    
    public boolean isDone() {
        return isDone;
    }
    
    public String getState() {
        return state;
    }
    
    public Object getData() {
        return data;
    }
    
    /**
     * 如果 format 为 text，返回文本内容
     */
    public String getDataAsString() {
        return data != null ? data.toString() : null;
    }
    
    public boolean isSuccess() {
        return code == 100 && "success".equals(state);
    }
    
    public boolean isProcessing() {
        return "processing".equals(state) || !isDone;
    }
    
    @Override
    public String toString() {
        return "DocResult{" +
                "code=" + code +
                ", processedCount=" + processedCount +
                ", pagesCount=" + pagesCount +
                ", isDone=" + isDone +
                ", state='" + state + '\'' +
                ", data=" + data +
                '}';
    }
}
