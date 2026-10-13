package com.ruoyi.hospital.provider.impl;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.hospital.config.HospitalAiProperties;
import com.ruoyi.hospital.domain.ai.AiVisitDraftRequest;
import com.ruoyi.hospital.domain.ai.AiVisitDraftResponse;
import com.ruoyi.hospital.provider.AiProvider;

/**
 * DeepSeek AI 提供方。
 */
@Component
public class DeepSeekAiProvider implements AiProvider
{
    private static final String JSON_CONTENT_TYPE = "application/json";

    private static final String DEFAULT_RISK_WARNING = "AI生成内容仅供医生参考，不能替代医生诊断、处方或医嘱。";

    @Autowired
    private HospitalAiProperties aiProperties;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String name()
    {
        return aiProperties.getProvider();
    }

    @Override
    public AiVisitDraftResponse generateVisitDraft(AiVisitDraftRequest request)
    {
        try
        {
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", aiProperties.getModel());
            requestBody.put("temperature", aiProperties.getTemperature());
            requestBody.put("max_tokens", aiProperties.getMaxTokens());

            ObjectNode responseFormat = requestBody.putObject("response_format");
            responseFormat.put("type", "json_object");

            ArrayNode messages = requestBody.putArray("messages");
            ObjectNode systemMessage = messages.addObject();
            systemMessage.put("role", "system");
            systemMessage.put("content", buildSystemPrompt());

            ObjectNode userMessage = messages.addObject();
            userMessage.put("role", "user");
            userMessage.put("content", request.getChiefComplaint().trim());

            HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(buildChatCompletionsUrl()))
                .timeout(Duration.ofSeconds(aiProperties.getTimeoutSeconds()))
                .header("Content-Type", JSON_CONTENT_TYPE)
                .header("Authorization", "Bearer " + aiProperties.getApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(requestBody)))
                .build();

            HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(aiProperties.getTimeoutSeconds()))
                .build();
            HttpResponse<String> httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (httpResponse.statusCode() < 200 || httpResponse.statusCode() >= 300)
            {
                throw new ServiceException("真实大模型调用失败，HTTP状态码：" + httpResponse.statusCode());
            }

            JsonNode responseJson = objectMapper.readTree(httpResponse.body());
            String content = responseJson.path("choices").path(0).path("message").path("content").asText("");
            if (StringUtils.isBlank(content))
            {
                throw new ServiceException("真实大模型返回内容为空");
            }

            AiVisitDraftResponse response = objectMapper.readValue(stripJsonCodeFence(content), AiVisitDraftResponse.class);
            if (StringUtils.isBlank(response.getRiskWarning()))
            {
                response.setRiskWarning(DEFAULT_RISK_WARNING);
            }
            return response;
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            throw new ServiceException("真实大模型调用被中断");
        }
        catch (IOException | RuntimeException e)
        {
            throw new ServiceException("真实大模型调用失败，请检查网络、API Key和模型配置");
        }
    }

    private String buildChatCompletionsUrl()
    {
        String baseUrl = aiProperties.getBaseUrl();
        if (baseUrl.endsWith("/"))
        {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl + "/chat/completions";
    }

    private String buildSystemPrompt()
    {
        return "你是门诊医生的接诊辅助工具。请根据医生提供的患者主诉，输出合法JSON，不要输出Markdown代码块。"
            + "你只能提供接诊参考，不能替代医生诊断，不能开药，不能提供具体药品或剂量。"
            + "请严格返回以下字段："
            + "{\"presentIllnessDraft\":\"现病史草稿\","
            + "\"followUpQuestions\":[\"建议追问问题\"],"
            + "\"diagnosisSuggestion\":\"可能诊断方向，仅供参考\","
            + "\"treatmentSuggestion\":\"检查和一般处理建议，不包含具体药品或剂量\","
            + "\"riskWarning\":\"风险提示\"}。"
            + "如果信息不足，请明确提示医生补充信息，不要编造患者没有提供的事实。";
    }

    private String stripJsonCodeFence(String content)
    {
        String result = content.trim();
        if (result.startsWith("```"))
        {
            result = result.replaceFirst("^```(?:json)?\\s*", "");
            result = result.replaceFirst("\\s*```$", "");
        }
        return result.trim();
    }
}
