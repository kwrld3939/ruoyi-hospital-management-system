package com.ruoyi.hospital.provider.impl;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.hospital.config.HospitalAiProperties;
import com.ruoyi.hospital.domain.HospitalDepartment;
import com.ruoyi.hospital.domain.ai.AiTriageRequest;
import com.ruoyi.hospital.domain.ai.AiTriageResponse;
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

    /** 导诊为交互式场景，超时上限 8 秒，避免前台长时间等待 */
    private static final int TRIAGE_TIMEOUT_SECONDS = 8;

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
            String content = chatJson(buildVisitDraftSystemPrompt(), request.getChiefComplaint().trim(),
                    aiProperties.getTimeoutSeconds());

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

    @Override
    public AiTriageResponse generateTriage(AiTriageRequest request, List<HospitalDepartment> departments, String patientContext)
    {
        try
        {
            String content = chatJson(buildTriageSystemPrompt(departments), buildTriageUserContent(request, patientContext),
                    resolveTriageTimeout());

            AiTriageResponse response = objectMapper.readerFor(AiTriageResponse.class)
                    .without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .readValue(stripJsonCodeFence(content));
            if (response.getEmergency() == null)
            {
                response.setEmergency(Boolean.FALSE);
            }
            if (StringUtils.isBlank(response.getRiskWarning()))
            {
                response.setRiskWarning(AiTriageResponse.DEFAULT_RISK_WARNING);
            }
            return response;
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new ServiceException("真实大模型调用失败，请检查网络、API Key和模型配置");
        }
    }

    /**
     * 统一的 chat/completions 调用，返回模型输出的文本内容。
     *
     * @param systemPrompt   系统提示词
     * @param userContent    用户输入
     * @param timeoutSeconds 超时时间（秒）
     * @return 模型输出文本
     */
    private String chatJson(String systemPrompt, String userContent, int timeoutSeconds) throws IOException, InterruptedException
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
        systemMessage.put("content", systemPrompt);

        ObjectNode userMessage = messages.addObject();
        userMessage.put("role", "user");
        userMessage.put("content", userContent);

        HttpRequest httpRequest = HttpRequest.newBuilder()
            .uri(URI.create(buildChatCompletionsUrl()))
            .timeout(Duration.ofSeconds(timeoutSeconds))
            .header("Content-Type", JSON_CONTENT_TYPE)
            .header("Authorization", "Bearer " + aiProperties.getApiKey())
            .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(requestBody)))
            .build();

        HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(timeoutSeconds))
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
        return content;
    }

    private int resolveTriageTimeout()
    {
        Integer configured = aiProperties.getTimeoutSeconds();
        if (configured == null || configured < 1)
        {
            return TRIAGE_TIMEOUT_SECONDS;
        }
        return Math.min(TRIAGE_TIMEOUT_SECONDS, configured);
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

    private String buildVisitDraftSystemPrompt()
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

    private String buildTriageSystemPrompt(List<HospitalDepartment> departments)
    {
        StringBuilder dictionary = new StringBuilder();
        if (departments != null)
        {
            for (HospitalDepartment department : departments)
            {
                if (dictionary.length() > 0)
                {
                    dictionary.append("、");
                }
                dictionary.append(department.getDepartmentId()).append(":").append(department.getDepartmentName());
            }
        }

        return "你是医院门诊分诊台的导诊助手，服务对象是挂号台的工作人员。"
            + "你的任务是根据患者的年龄、性别和主诉，从给定的科室列表中推荐最合适的科室。"
            + "只能从以下科室中选择，禁止编造科室，格式为 科室ID:科室名称：「" + dictionary + "」。"
            + "你只提供科室建议，不得给出诊断结论、药品名称、剂量或治疗方案。"
            + "若主诉出现胸痛、呼吸困难、意识不清、大出血、抽搐等危急情况，将 emergency 置为 true，"
            + "并在 emergencyAdvice 中提示立即前往急诊。"
            + "若主诉与门诊就诊无关（例如咨询费用、投诉），departments 返回空数组。"
            + "请输出合法JSON，不要输出Markdown代码块，字段严格为："
            + "{\"emergency\":false,"
            + "\"emergencyAdvice\":\"\","
            + "\"departments\":[{\"departmentId\":0,\"departmentName\":\"\",\"reason\":\"推荐理由\"}],"
            + "\"followUpQuestions\":[\"分诊时可追问的问题\"],"
            + "\"riskWarning\":\"风险提示\"}。"
            + "departments 最多返回2条，按可能性从高到低排序；信息不足时如实说明，不要编造患者未提供的事实。";
    }

    private String buildTriageUserContent(AiTriageRequest request, String patientContext)
    {
        StringBuilder content = new StringBuilder();
        if (StringUtils.isNotBlank(patientContext))
        {
            content.append("患者信息：").append(patientContext).append("\n");
        }
        content.append("主诉：").append(request.getChiefComplaint().trim());
        return content.toString();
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
