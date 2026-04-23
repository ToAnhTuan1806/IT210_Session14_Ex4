package com.example.ex4.config;

import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

@Configuration
@EnableTransactionManagement
public class HibernateConfig {

    @Autowired
    private Environment env;

    @Bean
    public LocalSessionFactoryBean factoryBean(DataSource dataSource)  {
        LocalSessionFactoryBean bean = new LocalSessionFactoryBean();
        bean.setDataSource(dataSource);
        bean.setPackagesToScan("com.example.ex4.model.entity");

        Properties prop = new Properties();
        prop.setProperty("hibernate.show_sql", env.getProperty("hibernate.show_sql"));
        prop.setProperty("hibernate.hbm2ddl.auto", env.getProperty("hibernate.hbm2ddl.auto"));
        prop.setProperty("hibernate.dialect", env.getProperty("hibernate.dialect"));
        prop.setProperty("hibernate.format_sql", env.getProperty("hibernate.format_sql"));

        bean.setHibernateProperties(prop);
        return bean;
    }

    @Bean
    public HibernateTransactionManager transactionManager(LocalSessionFactoryBean factoryBean) {
        HibernateTransactionManager manager = new HibernateTransactionManager();
        manager.setSessionFactory(factoryBean.getObject());
        return manager;
    }

    @Bean
    public SessionFactory sessionFactory(LocalSessionFactoryBean factoryBean) {
        return factoryBean.getObject();
    }
}
