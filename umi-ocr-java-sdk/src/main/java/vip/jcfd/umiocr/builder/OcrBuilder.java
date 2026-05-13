package vip.jcfd.umiocr.builder;

import org.json.JSONObject;
import vip.jcfd.umiocr.OcrClient;
import vip.jcfd.umiocr.callback.OcrCallback;
import vip.jcfd.umiocr.exception.OcrException;
import vip.jcfd.umiocr.model.OcrOptions;
import vip.jcfd.umiocr.model.OcrResult;

import java.util.concurrent.ExecutorService;

/**
 * OCR 识别 Builder
 */
public class OcrBuilder {
    
    private final OcrClient client;
    private String base64;
    private final OcrOptions options;
    
    public OcrBuilder(OcrClient client) {
        this.client = client;
        this.options = new OcrOptions();
    }
    
    /**
     * 设置图片的 Base64 编码
     */
    public OcrBuilder base64(String base64) {
        this.base64 = base64;
        return this;
    }
    
    /**
     * 设置识别语言
     */
    public OcrBuilder language(String language) {
        this.options.setLanguage(language);
        return this;
    }
    
    /**
     * 设置是否纠正文本方向
     */
    public OcrBuilder cls(boolean cls) {
        this.options.setCls(cls);
        return this;
    }
    
    /**
     * 设置图像边长限制
     */
    public OcrBuilder limitSideLen(int limitSideLen) {
        this.options.setLimitSideLen(limitSideLen);
        return this;
    }
    
    /**
     * 设置排版解析方案
     */
    public OcrBuilder parser(String parser) {
        this.options.setParser(parser);
        return this;
    }
    
    /**
     * 设置数据返回格式 (text 或 dict)
     */
    public OcrBuilder format(String format) {
        this.options.setFormat(format);
        return this;
    }
    
    /**
     * 同步执行 OCR 识别
     */
    public OcrResult execute() throws OcrException {
        validate();
        
        JSONObject requestBody = new JSONObject();
        requestBody.put("base64", base64);
        requestBody.put("options", options.toJson());
        
        String response = client.doPost("/api/ocr", requestBody.toString());
        return OcrResult.fromJson(response);
    }
    
    /**
     * 异步执行 OCR 识别
     */
    public void executeAsync(OcrCallback<OcrResult> callback) {
        ExecutorService executor = client.getExecutor();
        executor.submit(() -> {
            try {
                OcrResult result = execute();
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
        if (base64 == null || base64.trim().isEmpty()) {
            throw new OcrException("base64 参数不能为空");
        }
    }
}
