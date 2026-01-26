package com.smart.configurations;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = {
                "com.smart.common.print_material.repository"
                ,"com.smart.disposal_usage.repository"
                ,"com.smart.inventory.repositories"
                ,"com.smart.manage_warehouse.repository"
                ,"com.smart.receipt.data.repository.inv"
                ,"com.smart.report.repository"
                ,"com.smart.transfer.repository"
                ,"com.smart.warehouse.repository"
                ,"com.smart.warehouse_return.repository"
        },
        entityManagerFactoryRef = "cardEntityManagerFactory",
        transactionManagerRef = "cardTransactionManager"
)
public class CardDatasourceConfig {

    @Bean(name = "cardDataSource")
    @ConfigurationProperties(prefix = "schema-card.datasource")
    public DataSource cardDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean cardEntityManagerFactory(
            EntityManagerFactoryBuilder builder) {
        return builder
                .dataSource(cardDataSource())
                .packages( "com.smart.common.print_material.entity"
                        ,"com.smart.disposal_usage.model.entity"
                        ,"com.smart.inventory.entity"
                        ,"com.smart.manage_warehouse.entity"
                        ,"com.smart.receipt.data.entity.inv"
                        ,"com.smart.report.entity"
                        ,"com.smart.transfer.entity"
                        ,"com.smart.warehouse.entity"
                        ,"com.smart.warehouse_return.entity"
                )
                .persistenceUnit("cardPU")
                .build();
    }

    @Bean
    public PlatformTransactionManager cardTransactionManager(
            @Qualifier("cardEntityManagerFactory") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }

    @Bean(name = "cardJdbcTemplate")
    public JdbcTemplate cardJdbcTemplate(@Qualifier("cardDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean(name = "cardNamedJdbcTemplate")
    public NamedParameterJdbcTemplate cardNamedJdbcTemplate(@Qualifier("cardDataSource") DataSource dataSource) {
        return new NamedParameterJdbcTemplate(dataSource);
    }

    @Bean(name = "cardJdbcClient")
    public JdbcClient cardJdbcClient(@Qualifier("cardDataSource") DataSource dataSource) {
        return JdbcClient.create(dataSource);
    }

}
