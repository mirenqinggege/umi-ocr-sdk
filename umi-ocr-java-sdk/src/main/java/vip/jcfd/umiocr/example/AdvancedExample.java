package vip.jcfd.umiocr.example;

import vip.jcfd.umiocr.DocumentOcr;
import vip.jcfd.umiocr.OcrClient;
import vip.jcfd.umiocr.callback.OcrCallback;
import vip.jcfd.umiocr.callback.ProgressListener;
import vip.jcfd.umiocr.exception.OcrException;
import vip.jcfd.umiocr.model.DocResult;

import java.io.File;
import java.util.concurrent.Future;

/**
 * Umi OCR Java SDK 高级用法示例
 */
public class AdvancedExample {
    
    public static void main(String[] args) {
        OcrClient client = new OcrClient.Builder()
                .baseUrl("http://localhost:8080")
                .connectTimeout(5000)
                .readTimeout(30000)
                .build();
        
        try {
            // 示例 1: 同步等待结果（带进度监听）
            syncWithProgressExample(client);
            
            // 示例 2: 异步等待结果
            asyncWithProgressExample(client);
            
            // 示例 3: 使用 Future（可取消）
            futureExample(client);
            
            // 示例 4: Lambda 表达式简化
            lambdaExample(client);
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            client.shutdown();
        }
    }
    
    /**
     * 示例 1: 同步等待结果（带进度监听）
     */
    private static void syncWithProgressExample(OcrClient client) throws OcrException {
        System.out.println("=== 同步文档识别（带进度） ===");
        
        File document = new File("document.pdf");
        if (!document.exists()) {
            System.out.println("文档不存在，跳过示例");
            return;
        }
        
        DocResult result = client.documentOcr()
                .file(document)
                .language("models/config_chinese.txt")
                .format("text")
                .pollingInterval(1000)  // 每秒查询一次
                .timeout(300000)         // 超时 5 分钟
                .progressListener(new ProgressListener() {
                    @Override
                    public void onUploaded(String taskId) {
                        System.out.println("✅ 文档上传成功，任务ID: " + taskId);
                    }
                    
                    @Override
                    public void onProgress(int processedCount, int totalCount, int progress) {
                        System.out.printf("📊 进度: %d/%d (%d%%)%n", 
                                processedCount, totalCount, progress);
                    }
                    
                    @Override
                    public void onCompleted(DocResult result) {
                        System.out.println("✅ 识别完成！");
                    }
                    
                    @Override
                    public void onFailed(String errorMsg) {
                        System.err.println("❌ 识别失败: " + errorMsg);
                    }
                })
                .execute();
        
        if (result.isSuccess()) {
            System.out.println("识别结果: " + result.getDataAsString());
        }
    }
    
    /**
     * 示例 2: 异步等待结果
     */
    private static void asyncWithProgressExample(OcrClient client) {
        System.out.println("\n=== 异步文档识别（带进度） ===");
        
        File document = new File("document.pdf");
        if (!document.exists()) {
            System.out.println("文档不存在，跳过示例");
            return;
        }
        
        client.documentOcr()
                .file(document)
                .language("models/config_chinese.txt")
                .progressListener(new ProgressListener() {
                    @Override
                    public void onUploaded(String taskId) {
                        System.out.println("异步上传完成: " + taskId);
                    }
                    
                    @Override
                    public void onProgress(int processedCount, int totalCount, int progress) {
                        System.out.println("异步进度: " + progress + "%");
                    }
                    
                    @Override
                    public void onCompleted(DocResult result) {
                        System.out.println("异步完成！");
                    }
                    
                    @Override
                    public void onFailed(String errorMsg) {
                        System.err.println("异步失败: " + errorMsg);
                    }
                })
                .executeAsync(new OcrCallback<DocResult>() {
                    @Override
                    public void onSuccess(DocResult result) {
                        System.out.println("✅ 异步识别成功！");
                        System.out.println("结果: " + result.getDataAsString());
                    }
                    
                    @Override
                    public void onError(OcrException e) {
                        System.err.println("❌ 异步识别失败: " + e.getMessage());
                    }
                });
        
        // 等待异步完成（实际使用时不需要）
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 示例 3: 使用 Future（可取消）
     */
    private static void futureExample(OcrClient client) {
        System.out.println("\n=== Future 模式（可取消） ===");
        
        File document = new File("document.pdf");
        if (!document.exists()) {
            System.out.println("文档不存在，跳过示例");
            return;
        }
        
        // 提交任务
        Future<DocResult> future = client.documentOcr()
                .file(document)
                .language("models/config_chinese.txt")
                .progressListener(new ProgressListener() {
                    @Override
                    public void onUploaded(String taskId) {
                        System.out.println("Future 上传完成");
                    }
                    
                    @Override
                    public void onProgress(int processedCount, int totalCount, int progress) {
                        System.out.println("Future 进度: " + progress + "%");
                    }
                    
                    @Override
                    public void onCompleted(DocResult result) {
                        System.out.println("Future 完成");
                    }
                    
                    @Override
                    public void onFailed(String errorMsg) {
                        System.err.println("Future 失败: " + errorMsg);
                    }
                })
                .executeFuture();
        
        try {
            // 可以在需要时取消任务
            // future.cancel(true);
            
            // 等待结果（可以设置超时）
            DocResult result = future.get(); // 或 future.get(30, TimeUnit.SECONDS)
            
            if (result.isSuccess()) {
                System.out.println("✅ Future 结果: " + result.getDataAsString());
            }
        } catch (Exception e) {
            System.err.println("Future 异常: " + e.getMessage());
        }
    }
    
    /**
     * 示例 4: Lambda 表达式简化（Java 8+）
     */
    private static void lambdaExample(OcrClient client) {
        System.out.println("\n=== Lambda 表达式简化 ===");
        
        File document = new File("document.pdf");
        if (!document.exists()) {
            System.out.println("文档不存在，跳过示例");
            return;
        }
        
        try {
            DocResult result = client.documentOcr()
                    .file(document)
                    .language("models/config_chinese.txt")
                    .format("text")
                    .progressListener(new ProgressListener() {
                        @Override
                        public void onUploaded(String taskId) {
                            System.out.println("上传完成");
                        }
                        
                        @Override
                        public void onProgress(int processedCount, int totalCount, int progress) {
                            System.out.println("进度: " + progress + "%");
                        }
                        
                        @Override
                        public void onCompleted(DocResult result) {
                            System.out.println("完成");
                        }
                        
                        @Override
                        public void onFailed(String errorMsg) {
                            System.err.println("失败: " + errorMsg);
                        }
                    })
                    .execute();
            
            System.out.println("结果: " + result.getDataAsString());
            
        } catch (OcrException e) {
            e.printStackTrace();
        }
    }
}
