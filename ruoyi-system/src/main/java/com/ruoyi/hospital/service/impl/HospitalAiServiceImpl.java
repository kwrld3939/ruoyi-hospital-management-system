package com.ruoyi.hospital.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.hospital.config.HospitalAiProperties;
import com.ruoyi.hospital.domain.ai.AiVisitDraftRequest;
import com.ruoyi.hospital.domain.ai.AiVisitDraftResponse;
import com.ruoyi.hospital.domain.ai.HospitalAiStatus;
import com.ruoyi.hospital.provider.AiProvider;
import com.ruoyi.hospital.domain.HospitalRegistration;
import com.ruoyi.hospital.service.IHospitalRegistrationService;
import com.ruoyi.hospital.service.IHospitalAiService;

/**
 * 医院 AI 服务实现。
 */
@Service
public class HospitalAiServiceImpl implements IHospitalAiService
{
    private static final String REGISTRATION_STATUS_BOOKED = "0";

    @Autowired
    private HospitalAiProperties aiProperties;

    @Autowired
    private AiProvider aiProvider;

    @Autowired
    private IHospitalRegistrationService hospitalRegistrationService;

    @Override
    public HospitalAiStatus getStatus()
    {
        HospitalAiStatus status = new HospitalAiStatus();
        status.setEnabled(Boolean.TRUE.equals(aiProperties.getEnabled()));
        status.setProvider(aiProperties.getProvider());
        status.setBaseUrl(aiProperties.getBaseUrl());
        status.setModel(aiProperties.getModel());
        status.setApiKeyConfigured(StringUtils.isNotBlank(aiProperties.getApiKey()));
        return status;
    }

    @Override
    public AiVisitDraftResponse generateVisitDraft(AiVisitDraftRequest request)
    {
        HospitalRegistration registration = hospitalRegistrationService
            .selectHospitalRegistrationByRegistrationId(request.getRegistrationId());
        if (StringUtils.isNull(registration))
        {
            throw new ServiceException("AI辅助生成失败，挂号记录不存在或无权访问");
        }
        if (!REGISTRATION_STATUS_BOOKED.equals(registration.getStatus()))
        {
            throw new ServiceException("AI辅助生成失败，只有已预约状态的挂号记录可以接诊");
        }
        if (!Boolean.TRUE.equals(aiProperties.getEnabled()))
        {
            throw new ServiceException("AI辅助功能未启用");
        }
        if (StringUtils.isBlank(aiProperties.getApiKey()))
        {
            throw new ServiceException("真实大模型API Key未配置，请先设置环境变量HOSPITAL_AI_API_KEY");
        }
        return aiProvider.generateVisitDraft(request);
    }
}
