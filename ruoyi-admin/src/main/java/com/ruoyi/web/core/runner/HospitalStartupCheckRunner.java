package com.ruoyi.web.core.runner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import com.ruoyi.hospital.service.IHospitalScheduleService;

/**
 * Startup correction for expired hospital schedule data.
 */
@Component
public class HospitalStartupCheckRunner implements ApplicationRunner
{
    private static final Logger log = LoggerFactory.getLogger(HospitalStartupCheckRunner.class);

    private final IHospitalScheduleService hospitalScheduleService;

    public HospitalStartupCheckRunner(IHospitalScheduleService hospitalScheduleService)
    {
        this.hospitalScheduleService = hospitalScheduleService;
    }

    @Override
    public void run(ApplicationArguments args)
    {
        int rows = hospitalScheduleService.disableExpiredScheduleAndSource();
        if (rows > 0)
        {
            log.info("Hospital startup check disabled {} expired schedule/source rows.", rows);
        }
    }
}
