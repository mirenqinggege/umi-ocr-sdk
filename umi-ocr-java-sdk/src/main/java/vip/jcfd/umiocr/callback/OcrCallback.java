package vip.jcfd.umiocr.callback;

import vip.jcfd.umiocr.exception.OcrException;

/**
 * OCR 异步回调接口
 * @param <T> 返回结果类型
 */
public interface OcrCallback<T> {
    
    /**
     * 成功回调
     * @param result 处理结果
     */
    void onSuccess(T result);
    
    /**
     * 失败回调
     * @param e 异常信息
     */
    void onError(OcrException e);
}
