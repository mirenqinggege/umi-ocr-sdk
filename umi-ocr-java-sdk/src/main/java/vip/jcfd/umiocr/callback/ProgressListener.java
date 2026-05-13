package vip.jcfd.umiocr.callback;

import vip.jcfd.umiocr.model.DocResult;

/**
 * 文档识别进度监听器
 */
public interface ProgressListener {
    
    /**
     * 上传完成回调
     * @param taskId 任务ID
     */
    void onUploaded(String taskId);
    
    /**
     * 进度更新回调
     * @param processedCount 已处理页数
     * @param totalCount 总页数
     * @param progress 进度百分比 (0-100)
     */
    void onProgress(int processedCount, int totalCount, int progress);
    
    /**
     * 识别完成回调
     * @param result 最终结果
     */
    void onCompleted(DocResult result);
    
    /**
     * 识别失败回调
     * @param errorMsg 错误信息
     */
    void onFailed(String errorMsg);
    
    /**
     * 空实现，方便调用者只实现需要的回调方法
     */
    ProgressListener EMPTY = new ProgressListener() {
        @Override
        public void onUploaded(String taskId) {}
        
        @Override
        public void onProgress(int processedCount, int totalCount, int progress) {}
        
        @Override
        public void onCompleted(DocResult result) {}
        
        @Override
        public void onFailed(String errorMsg) {}
    };
}
