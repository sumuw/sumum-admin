package com.sumum.common.datascope.config;

import com.sumum.common.datascope.aspect.DataScopeAspect;
import com.sumum.common.datascope.interceptor.DataScopeInterceptor;
import com.sumum.common.datascope.service.DataScopeService;
import com.sumum.common.datascope.service.impl.DataScopeServiceImpl;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.util.List;

/**
 * 数据权限自动配置
 * 
 * 通过配置开关控制是否创建相关Bean：
 * - system.data-scope.enabled=true：启用数据权限功能
 * - system.data-scope.enabled=false（默认）：不启用，零开销
 *
 * @author sumum
 */
@Configuration
@ConditionalOnProperty(prefix = "system.data-scope", name = "enabled", havingValue = "true", matchIfMissing = false)
public class DataScopeAutoConfiguration {

    @Autowired(required = false)
    private List<SqlSessionFactory> sqlSessionFactoryList;

    /**
     * 数据权限AOP切面
     */
    @Bean
    @ConditionalOnMissingBean
    public DataScopeAspect dataScopeAspect() {
        return new DataScopeAspect();
    }

    /**
     * 数据权限MyBatis拦截器
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(name = "org.apache.ibatis.session.SqlSessionFactory")
    public DataScopeInterceptor dataScopeInterceptor() {
        return new DataScopeInterceptor();
    }

    /**
     * 数据权限服务
     */
    @Bean
    @ConditionalOnMissingBean
    public DataScopeService dataScopeService() {
        return new DataScopeServiceImpl();
    }

    /**
     * 注册MyBatis拦截器
     */
    @PostConstruct
    public void addInterceptor() {
        if (sqlSessionFactoryList != null) {
            DataScopeInterceptor interceptor = dataScopeInterceptor();
            for (SqlSessionFactory sqlSessionFactory : sqlSessionFactoryList) {
                sqlSessionFactory.getConfiguration().addInterceptor(interceptor);
            }
        }
    }
}
