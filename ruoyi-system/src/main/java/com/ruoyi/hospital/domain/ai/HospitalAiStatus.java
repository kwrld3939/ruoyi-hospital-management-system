package com.ruoyi.hospital.domain.ai;

/**
 * AI 配置状态。
 *
 * <p>用于检查后端是否正确读取配置，不返回真实 API Key。</p>
 */
public class HospitalAiStatus
{
    private Boolean enabled;

    private String provider;

    private String baseUrl;

    private String model;

    private Boolean apiKeyConfigured;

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

    public String getModel()
    {
        return model;
    }

    public void setModel(String model)
    {
        this.model = model;
    }

    public Boolean getApiKeyConfigured()
    {
        return apiKeyConfigured;
    }

    public void setApiKeyConfigured(Boolean apiKeyConfigured)
    {
        this.apiKeyConfigured = apiKeyConfigured;
    }
}
