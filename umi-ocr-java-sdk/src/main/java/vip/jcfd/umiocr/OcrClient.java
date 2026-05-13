package vip.jcfd.umiocr;

import vip.jcfd.umiocr.builder.DocResultBuilder;
import vip.jcfd.umiocr.builder.DocUploadBuilder;
import vip.jcfd.umiocr.builder.OcrBuilder;
import vip.jcfd.umiocr.exception.OcrException;
import vip.jcfd.umiocr.util.HttpUtils;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Umi OCR Java SDK 客户端
 */
public class OcrClient {
    
    private final String baseUrl;
    private final int connectTimeout;
    private final int readTimeout;
    private final ExecutorService executor;
    
    private OcrClient(Builder builder) {
        this.baseUrl = builder.baseUrl;
        this.connectTimeout = builder.connectTimeout;
        this.readTimeout = builder.readTimeout;
        this.executor = Executors.newCachedThreadPool();
    }
    
    /**
     * 创建 OCR 识别 Builder
     */
    public OcrBuilder ocr() {
        return new OcrBuilder(this);
    }
    
    /**
     * 创建文档上传 Builder
     */
    public DocUploadBuilder docUpload() {
        return new DocUploadBuilder(this);
    }
    
    /**
     * 创建文档结果查询 Builder
     */
    public DocResultBuilder docResult() {
        return new DocResultBuilder(this);
    }
    
    /**
     * 创建高级文档识别接口
     * 支持自动上传、监控进度、等待结果
     */
    public DocumentOcr documentOcr() {
        return new DocumentOcr(this);
    }
    
    /**
     * 查询 OCR 参数选项
     */
    public String getOptions() throws OcrException {
        return HttpUtils.get(baseUrl + "/api/ocr/get_options", connectTimeout, readTimeout);
    }
    
    /**
     * 发送 POST 请求 (JSON)
     */
    public String doPost(String path, String jsonBody) throws OcrException {
        return HttpUtils.postJson(baseUrl + path, jsonBody, connectTimeout, readTimeout);
    }
    
    /**
     * 发送上传请求 (Multipart)
     */
    public String doUpload(String path, File file, String jsonConfig) throws OcrException {
        return HttpUtils.postMultipart(baseUrl + path, file, jsonConfig, connectTimeout, readTimeout);
    }
    
    /**
     * 获取线程池
     */
    public ExecutorService getExecutor() {
        return executor;
    }
    
    /**
     * 关闭客户端，释放资源
     */
    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * 客户端构建器
     */
    public static class Builder {
        private String baseUrl = "http://localhost:8080";
        private int connectTimeout = 5000;
        private int readTimeout = 30000;
        
        /**
         * 设置服务地址
         */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }
        
        /**
         * 设置连接超时时间（毫秒）
         */
        public Builder connectTimeout(int connectTimeout) {
            this.connectTimeout = connectTimeout;
            return this;
        }
        
        /**
         * 设置读取超时时间（毫秒）
         */
        public Builder readTimeout(int readTimeout) {
            this.readTimeout = readTimeout;
            return this;
        }
        
        /**
         * 构建 OcrClient 实例
         */
        public OcrClient build() {
            return new OcrClient(this);
        }
    }
}
