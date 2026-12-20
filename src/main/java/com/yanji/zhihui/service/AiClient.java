// Author: jinshuyu_
package com.yanji.zhihui.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.client.SimpleClientHttpRequestFactory;

/**
 * 大模型 API 客户端（OpenAI 兼容协议，适配 DeepSeek / 通义 / Kimi 等）。
 * 密钥从配置文件读取、严禁硬编码提交；只处理单条笔记文本，不做全库批量调用。
 */
@Component
public class AiClient {

    @Value("${ai.api-key:}")
    private String apiKey;

    @Value("${ai.base-url:https://api.deepseek.com}")
    private String baseUrl;

    @Value("${ai.model:deepseek-chat}")
    private String model;

    /** 视觉模型（拍照 OCR 用），如 qwen-vl-plus / glm-4v-flash */
    @Value("${ai.vision-model:}")
    private String visionModel;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 连接 5 秒 / 读取 30 秒超时，避免网络异常时请求挂起 */
    private final RestTemplate restTemplate = createRestTemplate();

    private static RestTemplate createRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(30000);
        return new RestTemplate(factory);
    }

    /** 调用大模型，返回文本内容 */
    public String chat(String systemPrompt, String userPrompt) {
        requireApiKey();
        Map<String, Object> msgSystem = new HashMap<>();
        msgSystem.put("role", "system");
        msgSystem.put("content", systemPrompt);

        Map<String, Object> msgUser = new HashMap<>();
        msgUser.put("role", "user");
        msgUser.put("content", userPrompt);

        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("messages", java.util.Arrays.asList(msgSystem, msgUser));
        body.put("temperature", 0.3);
        return doChat(body);
    }

    /** 视觉调用：图片（dataURL）+ 提示词，用于拍照/粘贴 OCR */
    public String chatVision(String systemPrompt, String imageDataUrl) {
        requireApiKey();
        if (visionModel == null || visionModel.trim().isEmpty()) {
            throw new IllegalStateException("OCR 需要视觉模型：请配置 ai.vision-model（默认 glm-4.6v-flash，免费）");
        }
        if (imageDataUrl == null || !imageDataUrl.startsWith("data:image/")) {
            throw new IllegalStateException("图片格式无效，请上传 png/jpg 图片");
        }
        if (imageDataUrl.length() > 4 * 1024 * 1024) {
            throw new IllegalStateException("图片过大，请控制在 3MB 以内");
        }
        Map<String, Object> msgSystem = new HashMap<>();
        msgSystem.put("role", "system");
        msgSystem.put("content", systemPrompt);

        Map<String, Object> textPart = new HashMap<>();
        textPart.put("type", "text");
        textPart.put("text", "请识别图片中的全部文字，按原始阅读顺序输出纯文本，不要添加任何解释或总结。");
        Map<String, Object> imagePart = new HashMap<>();
        imagePart.put("type", "image_url");
        imagePart.put("image_url", java.util.Collections.singletonMap("url", imageDataUrl));

        Map<String, Object> msgUser = new HashMap<>();
        msgUser.put("role", "user");
        msgUser.put("content", java.util.Arrays.asList(textPart, imagePart));

        Map<String, Object> body = new HashMap<>();
        body.put("model", visionModel);
        body.put("messages", java.util.Arrays.asList(msgSystem, msgUser));
        body.put("temperature", 0.1);
        return doChat(body);
    }

    /** 校验密钥是否已配置 */
    private void requireApiKey() {
        if (apiKey == null || apiKey.trim().isEmpty()
                || apiKey.startsWith("你的") || apiKey.contains("填写")) {
            throw new IllegalStateException("尚未配置大模型密钥：请到智谱开放平台 bigmodel.cn 免费注册并创建 API Key，粘贴到「研记智汇 - 一键启动.vbs」的 AI_API_KEY 引号内，再双击重启");
        }
    }

    /** 统一发送请求并解析响应（文本与视觉调用共用） */
    private String doChat(Map<String, Object> body) {
        String url = baseUrl + "/chat/completions";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<String> resp;
        try {
            resp = restTemplate.postForEntity(url, entity, String.class);
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            int status = e.getRawStatusCode();
            if (status == 401 || status == 403) {
                throw new IllegalStateException("大模型密钥无效或已过期，请检查 ai.api-key");
            }
            if (status == 429) {
                throw new IllegalStateException("大模型调用过于频繁或额度不足，请稍后重试");
            }
            throw new IllegalStateException("大模型接口返回错误（" + status + "），请检查配置");
        } catch (org.springframework.web.client.ResourceAccessException e) {
            throw new IllegalStateException("连接大模型服务失败，请检查网络或 base-url 配置");
        }

        try {
            JsonNode root = objectMapper.readTree(resp.getBody());
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                String content = choices.get(0).path("message").path("content").asText();
                if (content != null && !content.trim().isEmpty()) {
                    return content;
                }
            }
            JsonNode error = root.path("error");
            if (!error.isMissingNode()) {
                throw new IllegalStateException("大模型返回错误：" + error.path("message").asText("未知错误"));
            }
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("解析大模型返回失败，请稍后重试");
        }
        throw new IllegalStateException("大模型未返回有效内容，请稍后重试");
    }

    /** 便捷方法：把多行文本按换行切成列表（供解析考点/题型/优先级） */
    public static List<String> splitLines(String text) {
        String[] arr = text.split("\\r?\\n");
        return java.util.Arrays.stream(arr)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(java.util.stream.Collectors.toList());
    }
}
