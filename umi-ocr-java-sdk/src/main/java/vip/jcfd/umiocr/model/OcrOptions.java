package vip.jcfd.umiocr.model;

import org.json.JSONObject;

/**
 * OCR 识别选项配置
 */
public class OcrOptions {
    
    private OcrConfig ocr;
    private TbpuConfig tbpu;
    private DataConfig data;
    
    public OcrOptions() {
        this.ocr = new OcrConfig();
        this.tbpu = new TbpuConfig();
        this.data = new DataConfig();
    }
    
    public OcrOptions setLanguage(String language) {
        this.ocr.setLanguage(language);
        return this;
    }
    
    public OcrOptions setCls(boolean cls) {
        this.ocr.setCls(cls);
        return this;
    }
    
    public OcrOptions setLimitSideLen(int limitSideLen) {
        this.ocr.setLimitSideLen(limitSideLen);
        return this;
    }
    
    public OcrOptions setParser(String parser) {
        this.tbpu.setParser(parser);
        return this;
    }
    
    public OcrOptions setFormat(String format) {
        this.data.setFormat(format);
        return this;
    }
    
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("ocr", ocr.toJson());
        json.put("tbpu", tbpu.toJson());
        json.put("data", data.toJson());
        return json;
    }
    
    /**
     * OCR 配置
     */
    public static class OcrConfig {
        private String language = "models/config_chinese.txt";
        private boolean cls = true;
        private int limitSideLen = 4320;
        
        public void setLanguage(String language) {
            this.language = language;
        }
        
        public void setCls(boolean cls) {
            this.cls = cls;
        }
        
        public void setLimitSideLen(int limitSideLen) {
            this.limitSideLen = limitSideLen;
        }
        
        public JSONObject toJson() {
            JSONObject json = new JSONObject();
            json.put("language", language);
            json.put("cls", cls);
            json.put("limit_side_len", limitSideLen);
            return json;
        }
    }
    
    /**
     * 排版解析配置
     */
    public static class TbpuConfig {
        private String parser = "multi_none";
        
        public void setParser(String parser) {
            this.parser = parser;
        }
        
        public JSONObject toJson() {
            JSONObject json = new JSONObject();
            json.put("parser", parser);
            return json;
        }
    }
    
    /**
     * 数据返回配置
     */
    public static class DataConfig {
        private String format = "text";
        
        public void setFormat(String format) {
            this.format = format;
        }
        
        public JSONObject toJson() {
            JSONObject json = new JSONObject();
            json.put("format", format);
            return json;
        }
    }
}
