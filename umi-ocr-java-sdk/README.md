# Umi OCR Java SDK

适用于 Umi OCR 的 Java SDK，支持 Java 8+。

## 特性

- ✅ 轻量级设计，仅依赖 `org.json`
- ✅ 支持 Java 8+
- ✅ Builder 模式 API，优雅易用
- ✅ 同步 + 异步支持
- ✅ 完善的异常处理
- ✅ 支持所有 OCR API 接口

## 安装

### Maven

```xml
<dependency>
    <groupId>vip.jcfd</groupId>
    <artifactId>umi-ocr-java-sdk</artifactId>
    <version>1.0</version>
</dependency>
```

## 快速开始

### 1. 创建客户端

```java
OcrClient client = new OcrClient.Builder()
        .baseUrl("http://localhost:8080")
        .connectTimeout(5000)  // 连接超时 5 秒
        .readTimeout(30000)     // 读取超时 30 秒
        .build();
```

### 2. OCR 识别

#### 同步调用

```java
String base64Image = "iVBORw0KGgo..."; // 图片 Base64 编码

OcrResult result = client.ocr()
        .base64(base64Image)
        .language("models/config_chinese.txt")
        .format("text")
        .execute();

if (result.isSuccess()) {
    System.out.println("识别结果: " + result.getDataAsString());
    System.out.println("置信度: " + result.getScore());
}
```

#### 异步调用

```java
client.ocr()
        .base64(base64Image)
        .language("models/config_chinese.txt")
        .executeAsync(new OcrCallback<OcrResult>() {
            @Override
            public void onSuccess(OcrResult result) {
                System.out.println("识别成功: " + result.getDataAsString());
            }
            
            @Override
            public void onError(OcrException e) {
                System.err.println("识别失败: " + e.getMessage());
            }
        });
```

### 3. 文档识别

```java
// 上传文档
DocUploadResult uploadResult = client.docUpload()
        .file(new File("document.pdf"))
        .language("models/config_chinese.txt")
        .format("text")
        .execute();

String taskId = uploadResult.getTaskId();

// 查询结果
DocResult result = client.docResult()
        .taskId(taskId)
        .returnData(true)
        .format("text")
        .execute();

if (result.isDone()) {
    System.out.println("识别结果: " + result.getDataAsString());
}
```

### 4. 查询参数选项

```java
String options = client.getOptions();
System.out.println(options);
```

## API 文档

### OcrClient.Builder

| 方法 | 说明 | 默认值 |
|------|------|--------|
| `baseUrl(String)` | OCR 服务地址 | `http://localhost:8080` |
| `connectTimeout(int)` | 连接超时时间（毫秒） | `5000` |
| `readTimeout(int)` | 读取超时时间（毫秒） | `30000` |

### OcrBuilder

| 方法 | 说明 | 必填 |
|------|------|------|
| `base64(String)` | 图片 Base64 编码 | 是 |
| `language(String)` | 识别语言模型 | 否 |
| `cls(boolean)` | 是否纠正文本方向 | 否 |
| `limitSideLen(int)` | 图像边长限制 | 否 |
| `parser(String)` | 排版解析方案 | 否 |
| `format(String)` | 返回格式（text/dict） | 否 |
| `execute()` | 同步执行 | - |
| `executeAsync(OcrCallback)` | 异步执行 | - |

### DocUploadBuilder

| 方法 | 说明 | 必填 |
|------|------|------|
| `file(File)` | 要上传的文件 | 是 |
| `language(String)` | 识别语言模型 | 否 |
| `format(String)` | 返回格式 | 否 |
| `config(String, Object)` | 自定义配置项 | 否 |
| `execute()` | 同步执行 | - |
| `executeAsync(OcrCallback)` | 异步执行 | - |

### DocResultBuilder

| 方法 | 说明 | 必填 |
|------|------|------|
| `taskId(String)` | 任务 ID | 是 |
| `returnData(boolean)` | 是否返回数据 | 否 |
| `unreadOnly(boolean)` | 只返回未读结果 | 否 |
| `format(String)` | 返回格式 | 否 |
| `execute()` | 同步执行 | - |
| `executeAsync(OcrCallback)` | 异步执行 | - |

## 高级用法

### 文档自动识别（推荐）

使用 `documentOcr()` 方法可以自动完成上传、进度监控和等待结果，无需手动轮询：

#### 同步等待结果

```java
DocResult result = client.documentOcr()
        .file(new File("document.pdf"))
        .language("models/config_chinese.txt")
        .format("text")
        .pollingInterval(1000)  // 每秒查询一次进度
        .timeout(300000)         // 超时 5 分钟
        .progressListener(new ProgressListener() {
            @Override
            public void onUploaded(String taskId) {
                System.out.println("上传完成，任务ID: " + taskId);
            }
            
            @Override
            public void onProgress(int processedCount, int totalCount, int progress) {
                System.out.printf("进度: %d/%d (%d%%)%n", 
                        processedCount, totalCount, progress);
            }
            
            @Override
            public void onCompleted(DocResult result) {
                System.out.println("识别完成！");
            }
            
            @Override
            public void onFailed(String errorMsg) {
                System.err.println("识别失败: " + errorMsg);
            }
        })
        .execute();

if (result.isSuccess()) {
    System.out.println("结果: " + result.getDataAsString());
}
```

#### 异步等待结果

```java
client.documentOcr()
        .file(new File("document.pdf"))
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
        .executeAsync(new OcrCallback<DocResult>() {
            @Override
            public void onSuccess(DocResult result) {
                System.out.println("识别成功: " + result.getDataAsString());
            }
            
            @Override
            public void onError(OcrException e) {
                System.err.println("识别失败: " + e.getMessage());
            }
        });
```

#### 使用 Future（可取消）

```java
Future<DocResult> future = client.documentOcr()
        .file(new File("document.pdf"))
        .progressListener(progressListener)
        .executeFuture();

// 可以在需要时取消
// future.cancel(true);

// 等待结果
DocResult result = future.get();
// 或设置超时
// DocResult result = future.get(30, TimeUnit.SECONDS);
```

### DocumentOcr 配置选项

| 方法 | 说明 | 默认值 |
|------|------|--------|
| `file(File)` | 要识别的文件 | 必填 |
| `language(String)` | 识别语言 | `models/config_chinese.txt` |
| `format(String)` | 返回格式 | `text` |
| `config(String, Object)` | 自定义配置 | - |
| `progressListener(ProgressListener)` | 进度监听器 | 空 |
| `pollingInterval(long)` | 轮询间隔（毫秒） | `1000` |
| `timeout(long)` | 超时时间（毫秒） | `300000` |

## 异常处理

SDK 使用受检异常 `OcrException`，强制调用者处理错误：

```java
try {
    OcrResult result = client.ocr()
            .base64(base64Image)
            .execute();
} catch (OcrException e) {
    System.err.println("OCR 失败: " + e.getMessage());
    System.err.println("错误码: " + e.getCode());
}
```

## 资源释放

使用完毕后，建议关闭客户端释放资源：

```java
client.shutdown();
```

## 依赖

- Java 8+
- org.json:json 20231013

## 许可证

MIT License
