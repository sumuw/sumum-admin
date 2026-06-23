package com.sumum.job.handler;

import com.sumum.system.service.ISysOperLogService;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 系统清理任务Handler
 *
 * @author sumum
 */
@Component
public class SysCleanJobHandler {
    private static final Logger logger = LoggerFactory.getLogger(SysCleanJobHandler.class);

    @Autowired
    private ISysOperLogService operLogService;

    /**
     * 清空操作日志
     */
    @XxlJob("cleanOperLogJobHandler")
    public void cleanOperLogJobHandler() throws Exception {
        logger.info("XXL-JOB, cleanOperLogJobHandler executed at {}", LocalDateTime.now());
        operLogService.cleanOperLog();
        logger.info("XXL-JOB, cleanOperLogJobHandler finished, all oper logs cleaned");
    }

    /**
     * 清空登录日志（需要注入ISysLogininforService）
     */
    @XxlJob("cleanLoginLogJobHandler")
    public void cleanLoginLogJobHandler() throws Exception {
        logger.info("XXL-JOB, cleanLoginLogJobHandler executed at {}", LocalDateTime.now());
        // logininforService.cleanLogininfor();
        logger.info("XXL-JOB, cleanLoginLogJobHandler finished");
    }
}
