package com.previred.people.staging;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import jakarta.persistence.EntityManagerFactory;

/**
 * Configuración ONLY para el perfil 'staging'. Usa H2 en disco y reutiliza las
 * entidades y repos del dominio (Person, PersonRepository). No interfiere con
 * el autoconfig de JPA del resto de perfiles.
 */
@Configuration
@Profile("staging")
@EnableJpaRepositories(basePackages = "com.previred.people.domain.repository", entityManagerFactoryRef = "stagingEntityManagerFactory", transactionManagerRef = "stagingTransactionManager")
public class StagingDataSourceConfig {

    @Bean
    @ConfigurationProperties("staging.datasource")
    public DataSourceProperties stagingDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties("staging.datasource")
    public DataSource stagingDataSource(@Qualifier("stagingDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder().build();
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean stagingEntityManagerFactory(EntityManagerFactoryBuilder builder,
            @Qualifier("stagingDataSource") DataSource dataSource) {

        Map<String, Object> props = new HashMap<>();
        props.put("hibernate.hbm2ddl.auto", "validate");
        props.put("hibernate.format_sql", "true");

        return builder.dataSource(dataSource).packages("com.previred.people.domain.model").persistenceUnit("staging")
                .properties(props).build();
    }

    @Bean(name = "stagingTransactionManager")
    public PlatformTransactionManager stagingTransactionManager(
            @Qualifier("stagingEntityManagerFactory") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }

    @Bean(name = "stagingJdbcTemplate")
    public JdbcTemplate stagingJdbcTemplate(@Qualifier("stagingDataSource") DataSource ds) {
        return new JdbcTemplate(ds);
    }
}
