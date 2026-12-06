package com.gymchat.adapter.out.persistence;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * El adaptador declara sus propias entidades y repositorios: no dependen del paquete de la clase
 * principal de la aplicación.
 */
@Configuration(proxyBeanMethods = false)
@EntityScan(basePackageClasses = PersistenceConfig.class)
@EnableJpaRepositories(basePackageClasses = PersistenceConfig.class)
public class PersistenceConfig {}
