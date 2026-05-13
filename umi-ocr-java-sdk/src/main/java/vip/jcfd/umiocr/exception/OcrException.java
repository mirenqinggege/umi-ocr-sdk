package vip.jcfd.umiocr.exception;

/**
 * OCR 受检异常
 */
public class OcrException extends Exception {
    
    private int code;
    private String message;
    
    public OcrException(String message) {
        super(message);
        this.message = message;
    }
    
    public OcrException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }
    
    public OcrException(String message, Throwable cause) {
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
