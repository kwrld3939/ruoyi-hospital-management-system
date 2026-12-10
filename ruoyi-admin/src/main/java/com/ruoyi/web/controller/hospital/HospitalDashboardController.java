package com.ruoyi.web.controller.hospital;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.hospital.service.IHospitalDashboardService;

/**
 * 医院首页看板Controller
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/hospital/dashboard")
public class HospitalDashboardController extends BaseController
{
    @Autowired
    private IHospitalDashboardService hospitalDashboardService;

    /**
     * 查询医院首页看板数据
     *
     * <p>看板包含待就诊患者信息，按预约查询权限控制；管理员与医生角色均已授予该权限。</p>
     */
    @PreAuthorize("@ss.hasPermi('hospital:registration:list')")
    @GetMapping
    public AjaxResult dashboard()
    {
        return success(hospitalDashboardService.selectHospitalDashboard());
    }
}
