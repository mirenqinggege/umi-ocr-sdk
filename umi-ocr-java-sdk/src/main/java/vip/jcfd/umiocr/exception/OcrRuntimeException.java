package vip.jcfd.umiocr.exception;

/**
 * OCR 运行时异常
 */
public class OcrRuntimeException extends RuntimeException {
    
    private int code;
    private String message;
    
    public OcrRuntimeException(String message) {
        super(message);
        this.message = message;
    }
    
    public OcrRuntimeException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }
    
    public OcrRuntimeException(String message, Throwable cause) {
        super(message, cause);
        this.message = message;
    }
    
    public int getCode() {
        return code;
    }
    
    @Override
    public String getMessage() {
        return message;
    }
}
