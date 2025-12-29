package com.chatapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.web.client.RestTemplate;

import javax.sql.DataSource;

@Configuration
public class DatabaseConfig {

    private final AppProperties appProperties;

    public DatabaseConfig(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Bean
    public DataSource dataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setUrl(appProperties.getDbUrl());
        // SQLite doesn't need username/password
        return dataSource;
    }
    
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}