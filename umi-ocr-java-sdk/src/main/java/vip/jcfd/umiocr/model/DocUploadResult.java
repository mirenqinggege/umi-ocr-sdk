package vip.jcfd.umiocr.model;

import org.json.JSONObject;
import vip.jcfd.umiocr.util.JsonUtils;

/**
 * 文档上传结果
 */
public class DocUploadResult {
    
    private int code;
    private String data; // 任务ID
    
    public static DocUploadResult fromJson(String json) {
        JSONObject obj = JsonUtils.parseObject(json);
        DocUploadResult result = new DocUploadResult();
        result.code = JsonUtils.getInt(obj, "code", 0);
        result.data = JsonUtils.getString(obj, "data");
        return result;
    }
    
    public int getCode() {
        return code;
    }
    
    public String getTaskId() {
        return data;
    }
    
    public boolean isSuccess() {
        return code == 100;
    }
    
    @Override
    public String toString() {
        return "DocUploadResult{" +
                "code=" + code +
                ", taskId='" + data + '\'' +
                '}';
    }
}
