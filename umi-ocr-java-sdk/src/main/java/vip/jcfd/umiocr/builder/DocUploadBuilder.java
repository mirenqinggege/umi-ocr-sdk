package vip.jcfd.umiocr.builder;

import org.json.JSONObject;
import vip.jcfd.umiocr.OcrClient;
import vip.jcfd.umiocr.callback.OcrCallback;
import vip.jcfd.umiocr.exception.OcrException;
import vip.jcfd.umiocr.model.DocUploadResult;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;

/**
 * 文档上传 Builder
 */
public class DocUploadBuilder {
    
    private final OcrClient client;
    private File file;
    private Map<String, Object> config;
    
    public DocUploadBuilder(OcrClient client) {
        this.client = client;
        this.config = new HashMap<>();
    }
    
    /**
     * 设置要上传的文件
     */
    public DocUploadBuilder file(File file) {
        this.file = file;
        return this;
    }
    
    /**
     * 添加配置项
     */
    public DocUploadBuilder config(String key, Object value) {
        this.config.put(key, value);
        return this;
    }
    
    /**
     * 设置 OCR 语言
     */
    public DocUploadBuilder language(String language) {
        this.config.put("ocr.language", language);
        return this;
    }
    
    /**
     * 设置数据返回格式
     */
    public DocUploadBuilder format(String format) {
        this.config.put("data.format", format);
        return this;
    }
    
    /**
     * 同步执行上传
     */
    public DocUploadResult execute() throws OcrException {
        validate();
        
        String jsonConfig = new JSONObject(config).toString();
        String response = client.doUpload("/api/doc/upload", file, jsonConfig);
        return DocUploadResult.fromJson(response);
    }
    
    /**
     * 异步执行上传
     */
    public void executeAsync(OcrCallback<DocUploadResult> callback) {
        ExecutorService executor = client.getExecutor();
        executor.submit(() -> {
            try {
                DocUploadResult result = execute();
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
        if (file == null || !file.exists()) {
            throw new OcrException("文件不存在或未设置");
        }
    }
}
