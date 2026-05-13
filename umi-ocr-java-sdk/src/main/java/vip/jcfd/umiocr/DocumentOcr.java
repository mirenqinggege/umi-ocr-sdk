package vip.jcfd.umiocr;

import vip.jcfd.umiocr.callback.OcrCallback;
import vip.jcfd.umiocr.callback.ProgressListener;
import vip.jcfd.umiocr.exception.OcrException;
import vip.jcfd.umiocr.model.DocResult;
import vip.jcfd.umiocr.model.DocUploadResult;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 高级文档识别接口
 * 支持自动监控进度并等待结果
 */
public class DocumentOcr {
    
    private final OcrClient client;
    private File file;
    private Map<String, Object> config;
    private ProgressListener progressListener;
    private long pollingInterval = 1000; // 默认轮询间隔 1秒
    private long timeout = 300000; // 默认超时时间 5分钟
    
    DocumentOcr(OcrClient client) {
        this.client = client;
        this.config = new HashMap<>();
    }
    
    /**
     * 设置要识别的文件
     */
    public DocumentOcr file(File file) {
        this.file = file;
        return this;
    }
    
    /**
     * 设置识别语言
     */
    public DocumentOcr language(String language) {
        this.config.put("ocr.language", language);
        return this;
    }
    
    /**
     * 设置返回格式
     */
    public DocumentOcr format(String format) {
        this.config.put("data.format", format);
        return this;
    }
    
    /**
     * 添加自定义配置
     */
    public DocumentOcr config(String key, Object value) {
        this.config.put(key, value);
        return this;
    }
    
    /**
     * 设置进度监听器
     */
    public DocumentOcr progressListener(ProgressListener listener) {
        this.progressListener = listener;
        return this;
    }
    
    /**
     * 设置轮询间隔（毫秒）
     */
    public DocumentOcr pollingInterval(long millis) {
        this.pollingInterval = millis;
        return this;
    }
    
    /**
     * 设置超时时间（毫秒）
     */
    public DocumentOcr timeout(long millis) {
        this.timeout = millis;
        return this;
    }
    
    /**
     * 同步执行文档识别，自动轮询等待结果
     */
    public DocResult execute() throws OcrException {
        validate();
        
        if (progressListener == null) {
            progressListener = ProgressListener.EMPTY;
        }
        
        // 1. 上传文件
        DocUploadResult uploadResult = client.docUpload()
                .file(file)
                .execute();
        
        if (!uploadResult.isSuccess()) {
            throw new OcrException("文档上传失败");
        }
        
        String taskId = uploadResult.getTaskId();
        progressListener.onUploaded(taskId);
        
        // 2. 轮询查询结果
        long startTime = System.currentTimeMillis();
        DocResult result;
        
        while (true) {
            result = client.docResult()
                    .taskId(taskId)
                    .returnData(true)
                    .format((String) config.getOrDefault("data.format", "text"))
                    .execute();
            
            if (result.isDone()) {
                if (result.isSuccess()) {
                    progressListener.onCompleted(result);
                } else {
                    progressListener.onFailed("识别失败: " + result.getState());
                }
                return result;
            }
            
            // 更新进度
            int progress = result.getPagesCount() > 0 
                    ? (result.getProcessedCount() * 100 / result.getPagesCount()) 
                    : 0;
            progressListener.onProgress(result.getProcessedCount(), result.getPagesCount(), progress);
            
            // 检查超时
            if (System.currentTimeMillis() - startTime > timeout) {
                throw new OcrException("文档识别超时");
            }
            
            // 等待下一次轮询
            try {
                Thread.sleep(pollingInterval);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new OcrException("识别被中断", e);
            }
        }
    }
    
    /**
     * 异步执行文档识别，自动轮询等待结果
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
     * 异步执行，返回 Future 以便取消
     */
    public Future<DocResult> executeFuture() {
        ExecutorService executor = client.getExecutor();
        return executor.submit(this::execute);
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
