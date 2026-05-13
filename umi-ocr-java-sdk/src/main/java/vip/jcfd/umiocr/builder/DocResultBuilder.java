package vip.jcfd.umiocr.builder;

import org.json.JSONObject;
import vip.jcfd.umiocr.OcrClient;
import vip.jcfd.umiocr.callback.OcrCallback;
import vip.jcfd.umiocr.exception.OcrException;
import vip.jcfd.umiocr.model.DocResult;

import java.util.concurrent.ExecutorService;

/**
 * 文档结果查询 Builder
 */
public class DocResultBuilder {
    
    private final OcrClient client;
    private String taskId;
    private boolean returnData = true;
    private boolean unreadOnly = false;
    private String format = "text";
    
    public DocResultBuilder(OcrClient client) {
        this.client = client;
    }
    
    /**
     * 设置任务 ID
     */
    public DocResultBuilder taskId(String taskId) {
        this.taskId = taskId;
        return this;
    }
    
    /**
     * 设置是否返回识别结果
     */
    public DocResultBuilder returnData(boolean returnData) {
        this.returnData = returnData;
        return this;
    }
    
    /**
     * 设置是否只返回未读结果
     */
    public DocResultBuilder unreadOnly(boolean unreadOnly) {
        this.unreadOnly = unreadOnly;
        return this;
    }
    
    /**
     * 设置返回格式 (text 或 dict)
     */
    public DocResultBuilder format(String format) {
        this.format = format;
        return this;
    }
    
    /**
     * 同步执行查询
     */
    public DocResult execute() throws OcrException {
        validate();
        
        JSONObject requestBody = new JSONObject();
        requestBody.put("id", taskId);
        requestBody.put("is_data", returnData);
        requestBody.put("is_unread", unreadOnly);
        requestBody.put("format", format);
        
        String response = client.doPost("/api/doc/result", requestBody.toString());
        return DocResult.fromJson(response);
    }
    
    /**
     * 异步执行查询
     */
    public void executeAsync(OcrCallback<DocResult> callback) {
        ExecutorService executor = client.getExecutor();
        executor.submit(() -> {
            try {
                DocResult result = execute();
                callback.onSuccess(result);
            } catch (OcrException e) {
                callback.onError(e);
            }
        });
    }
    
    /**
     * 验证参数
     */
    private void validate() throws OcrException {
        if (taskId == null || taskId.trim().isEmpty()) {
            throw new OcrException("taskId 参数不能为空");
        }
    }
}
