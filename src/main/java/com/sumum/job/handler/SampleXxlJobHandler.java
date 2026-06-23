package com.sumum.job.handler;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 示例任务Handler
 *
 * @author sumum
 */
@Component
public class SampleXxlJobHandler {
    private static final Logger logger = LoggerFactory.getLogger(SampleXxlJobHandler.class);

    /**
     * 示例任务：简单任务
     */
    @XxlJob("sampleJobHandler")
    public void sampleJobHandler() throws Exception {
        logger.info("XXL-JOB, sampleJobHandler executed at {}", LocalDateTime.now());
        // 业务逻辑处理
        for (int i = 0; i < 5; i++) {
            logger.info("sampleJobHandler running, count: {}", i);
            Thread.sleep(1000);
        }
        logger.info("XXL-JOB, sampleJobHandler finished");
    }

    /**
     * 示例任务：分片广播任务
     */
    @XxlJob("shardingJobHandler")
    public void shardingJobHandler() throws Exception {
        // 分片参数
        int shardIndex = XxlJobHelper.getShardIndex();
        int shardTotal = XxlJobHelper.getShardTotal();

        logger.info("XXL-JOB, shardingJobHandler executed, shardIndex: {}, shardTotal: {}", shardIndex, shardTotal);

        // 业务逻辑处理
        for (int i = 0; i < shardTotal; i++) {
            if (i == shardIndex) {
                logger.info("shardingJobHandler processing shard: {}", i);
                // 处理当前分片的数据
            }
        }
    }

    /**
     * 示例任务：命令任务
     */
    @XxlJob("commandJobHandler")
    public void commandJobHandler() throws Exception {
        String command = XxlJobHelper.getJobParam();
        if (command == null || command.isEmpty()) {
            XxlJobHelper.log("command is empty");
            return;
        }

        logger.info("XXL-JOB, commandJobHandler executed, command: {}", command);

        // 执行命令
        int exitValue = Runtime.getRuntime().exec(command).waitFor();
        if (exitValue == 0) {
            XxlJobHelper.log("command execute success");
        } else {
            XxlJobHelper.log("command execute failed, exitValue: {}", exitValue);
            XxlJobHelper.handleFail("command execute failed");
        }
    }
}
