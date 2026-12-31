package com.foundry.framework.manager;

import java.util.TimerTask;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import com.foundry.common.utils.Threads;
import com.foundry.system.service.ISysLogininforService;
import com.foundry.system.service.ISysOperLogService;

/**
 * 异步任务管理器（Spring 管理的单例 Bean；保留 AsyncManager.me() 调用方式以兼容现有调用点）
 *
 * @author liuhulu
 */
@Component
public class AsyncManager
{
    /** 操作延迟10毫秒 */
    private static final int OPERATE_DELAY_TIME = 10;

    private static AsyncManager instance;

    private final ScheduledExecutorService executor;
    private final ObjectProvider<ISysOperLogService> operLogServiceProvider;
    private final ObjectProvider<ISysLogininforService> logininforServiceProvider;

    @Autowired
    public AsyncManager(@Qualifier("scheduledExecutorService") ScheduledExecutorService executor,
            ObjectProvider<ISysOperLogService> operLogServiceProvider,
            ObjectProvider<ISysLogininforService> logininforServiceProvider)
    {
        this.executor = executor;
        this.operLogServiceProvider = operLogServiceProvider;
        this.logininforServiceProvider = logininforServiceProvider;
    }

    @PostConstruct
    private void init()
    {
        AsyncManager.instance = this;
    }

    public static AsyncManager me()
    {
        if (instance == null)
        {
            throw new IllegalStateException("AsyncManager 尚未由 Spring 容器初始化");
        }
        return instance;
    }

    /**
     * 执行任务
     */
    public void execute(TimerTask task)
    {
        executor.schedule(task, OPERATE_DELAY_TIME, TimeUnit.MILLISECONDS);
    }

    /**
     * 停止任务线程池
     */
    public void shutdown()
    {
        Threads.shutdownAndAwaitTermination(executor);
    }

    public ISysOperLogService getOperLogService()
    {
        return operLogServiceProvider.getObject();
    }

    public ISysLogininforService getLogininforService()
    {
        return logininforServiceProvider.getObject();
    }
}
