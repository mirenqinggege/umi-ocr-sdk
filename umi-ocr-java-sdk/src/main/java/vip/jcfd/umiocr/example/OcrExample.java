package vip.jcfd.umiocr.example;

import vip.jcfd.umiocr.OcrClient;
import vip.jcfd.umiocr.callback.OcrCallback;
import vip.jcfd.umiocr.exception.OcrException;
import vip.jcfd.umiocr.model.DocResult;
import vip.jcfd.umiocr.model.DocUploadResult;
import vip.jcfd.umiocr.model.OcrResult;

import java.io.File;

/**
 * Umi OCR Java SDK 使用示例
 */
public class OcrExample {
    
    public static void main(String[] args) {
        // 1. 创建客户端
        OcrClient client = new OcrClient.Builder()
                .baseUrl("http://localhost:8080")
                .connectTimeout(5000)
                .readTimeout(30000)
                .build();
        
        try {
            // 2. 示例：同步 OCR 识别
            syncOcrExample(client);
            
            // 3. 示例：异步 OCR 识别
            asyncOcrExample(client);
            
            // 4. 示例：文档识别
            documentOcrExample(client);
            
            // 5. 示例：查询参数
            getOptionsExample(client);
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // 关闭客户端
            client.shutdown();
        }
    }
    
    /**
     * 同步 OCR 识别示例
     */
    private static void syncOcrExample(OcrClient client) throws OcrException {
        System.out.println("=== 同步 OCR 识别 ===");
        
        String base64Image = "iVBORw0KGgoAAAANSUhEUg..."; // 你的图片 Base64 编码
        
        OcrResult result = client.ocr()
                .base64(base64Image)
                .language("models/config_chinese.txt")
                .format("text")
                .execute();
        
        if (result.isSuccess()) {
            System.out.println("识别结果: " + result.getDataAsString());
            System.out.println("置信度: " + result.getScore());
            System.out.println("耗时: " + result.getTime() + "秒");
        } else {
            System.out.println("识别失败，错误码: " + result.getCode());
        }
    }
    
    /**
     * 异步 OCR 识别示例
     */
    private static void asyncOcrExample(OcrClient client) {
        System.out.println("\n=== 异步 OCR 识别 ===");
        
        String base64Image = "iVBORw0KGgoAAAANSUhEUg..."; // 你的图片 Base64 编码
        
        client.ocr()
                .base64(base64Image)
                .language("models/config_chinese.txt")
                .executeAsync(new OcrCallback<OcrResult>() {
                    @Override
                    public void onSuccess(OcrResult result) {
                        System.out.println("异步识别成功: " + result.getDataAsString());
                    }
                    
                    @Override
                    public void onError(OcrException e) {
                        System.err.println("异步识别失败: " + e.getMessage());
                    }
                });
    }
    
    /**
     * 文档识别示例
     */
    private static void documentOcrExample(OcrClient client) throws OcrException {
        System.out.println("\n=== 文档识别 ===");
        
        // 上传文档
        File document = new File("document.pdf");
        if (document.exists()) {
            DocUploadResult uploadResult = client.docUpload()
                    .file(document)
                    .language("models/config_chinese.txt")
                    .format("text")
                    .execute();
            
            if (uploadResult.isSuccess()) {
                String taskId = uploadResult.getTaskId();
                System.out.println("上传成功，任务ID: " + taskId);
                
                // 轮询查询结果
                while (true) {
                    DocResult result = client.docResult()
                            .taskId(taskId)
                            .returnData(true)
                            .format("text")
                            .execute();
                    
                    if (result.isDone()) {
                        System.out.println("识别完成！");
                        System.out.println("结果: " + result.getDataAsString());
                        break;
                    } else {
                        System.out.println("处理中... " + result.getProcessedCount() + "/" + result.getPagesCount());
                        try {
                            Thread.sleep(1000);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            System.err.println("轮询被中断");
                            break;
                        }
                    }
                }
            }
        } else {
            System.out.println("文档文件不存在，跳过示例");
        }
    }
    
    /**
     * 查询参数选项示例
     */
    private static void getOptionsExample(OcrClient client) throws OcrException {
        System.out.println("\n=== 查询参数选项 ===");
        
        String options = client.getOptions();
        System.out.println("可用参数: " + options);
    }
}
