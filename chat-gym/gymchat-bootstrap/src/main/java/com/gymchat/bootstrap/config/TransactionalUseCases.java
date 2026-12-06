package com.gymchat.bootstrap.config;

import org.springframework.aop.framework.ProxyFactory;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.interceptor.MatchAlwaysTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;

/**
 * Envuelve cada caso de uso en una transacción (REQUIRED, rollback ante excepciones no comprobadas)
 * sin anotar la capa de aplicación, que no conoce Spring (Principio II).
 */
public final class TransactionalUseCases {

  private final TransactionInterceptor interceptor;

  public TransactionalUseCases(PlatformTransactionManager transactionManager) {
    this.interceptor =
        new TransactionInterceptor(transactionManager, new MatchAlwaysTransactionAttributeSource());
  }

  /** Proxy JDK sobre la interfaz del caso de uso: cada llamada es una transacción. */
  public <T> T wrap(Class<T> useCase, T service) {
    ProxyFactory factory = new ProxyFactory(service);
    factory.setInterfaces(useCase);
    factory.addAdvice(interceptor);
    return useCase.cast(factory.getProxy(useCase.getClassLoader()));
  }
}
