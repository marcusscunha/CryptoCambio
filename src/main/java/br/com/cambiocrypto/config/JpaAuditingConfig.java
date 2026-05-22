package br.com.cambiocrypto.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Ativa a auditoria do Spring Data JPA. Com {@code @EnableJpaAuditing}, os
 * campos anotados com {@code @CreatedDate} e {@code @LastModifiedDate} nas
 * entidades são preenchidos automaticamente ao salvar.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
