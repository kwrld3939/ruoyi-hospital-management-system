package com.ruoyi.hospital.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 医院 AI 配置。
 *
 * <p>真实 API Key 不写入代码，通过环境变量 HOSPITAL_AI_API_KEY 注入。</p>
 */
@Component
@ConfigurationProperties(prefix = "hospital.ai")
public class HospitalAiProperties
{
    /** 是否启用 AI 辅助 */
    private Boolean enabled = false;

    /** AI 提供方，例如 deepseek */
    private String provider = "deepseek";

    /** AI 服务地址 */
    private String baseUrl = "https://api.deepseek.com";

    /** 真实大模型 API Key，由环境变量注入 */
    private String apiKey;

    /** 模型名称 */
    private String model = "deepseek-chat";

    /** 超时时间，单位秒 */
    private Integer timeoutSeconds = 30;

    /** 最大输出 token 数 */
    private Integer maxTokens = 1200;

    /** 生成温度 */
    private Double temperature = 0.2D;

    public Boolean getEnabled()
    {
        return enabled;
    }

    public void setEnabled(Boolean enabled)
    {
        this.enabled = enabled;
    }

    public String getProvider()
    {
        return provider;
    }

    public void setProvider(String provider)
    {
        this.provider = provider;
    }

    public String getBaseUrl()
    {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl)
    {
        this.baseUrl = baseUrl;
    }

    public String getApiKey()
    {
        return apiKey;
    }

    public void setApiKey(String apiKey)
    {
        this.apiKey = apiKey;
    }

    public String getModel()
    {
        return model;
    }

    public void setModel(String model)
    {
        this.model = model;
    }

    public Integer getTimeoutSeconds()
    {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(Integer timeoutSeconds)
    {
        this.timeoutSeconds = timeoutSeconds;
    }

    public Integer getMaxTokens()
    {
        return maxTokens;
    }

    public void setMaxTokens(Integer maxTokens)
    {
        this.maxTokens = maxTokens;
    }

    public Double getTemperature()
    {
        return temperature;
    }

    public void setTemperature(Double temperature)
    {
        this.temperature = temperature;
    }
}
