package com.gymchat.bootstrap.config;

import com.gymchat.application.port.in.SyncGymUserUseCase;
import com.gymchat.application.port.in.SyncTrainerRelationshipUseCase;
import com.gymchat.application.port.out.AuditLog;
import com.gymchat.application.port.out.ClockPort;
import com.gymchat.application.port.out.InstitutionalChannel;
import com.gymchat.application.port.out.IntegrationEventLog;
import com.gymchat.application.port.out.UserDirectory;
import com.gymchat.application.ratelimit.RateLimitPolicy;
import com.gymchat.application.ratelimit.TokenBucketRateLimiter;
import com.gymchat.application.service.SyncGymUserService;
import com.gymchat.application.service.SyncTrainerRelationshipService;
import java.time.Clock;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/** T038: wiring de los casos de uso (Java puro) con sus adaptadores. */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(RateLimitProperties.class)
public class ApplicationConfig {

  @Bean
  Clock clock() {
    return Clock.systemUTC();
  }

  @Bean
  ClockPort clockPort(Clock clock) {
    return clock::instant;
  }

  @Bean
  RateLimitPolicy rateLimitPolicy(RateLimitProperties properties) {
    return new RateLimitPolicy(
        properties.sendMessagePerMinute(),
        properties.uploadAttachmentPerHour(),
        properties.reportPerHour());
  }

  @Bean
  TokenBucketRateLimiter tokenBucketRateLimiter(RateLimitPolicy policy, ClockPort clock) {
    return new TokenBucketRateLimiter(policy, clock);
  }

  @Bean
  TransactionalUseCases transactionalUseCases(PlatformTransactionManager transactionManager) {
    return new TransactionalUseCases(transactionManager);
  }

  @Bean
  SyncGymUserUseCase syncGymUserUseCase(
      TransactionalUseCases transactional,
      UserDirectory users,
      IntegrationEventLog integrationEvents,
      InstitutionalChannel institutionalChannel,
      AuditLog auditLog,
      ClockPort clock) {
    return transactional.wrap(
        SyncGymUserUseCase.class,
        new SyncGymUserService(users, integrationEvents, institutionalChannel, auditLog, clock));
  }

  @Bean
  SyncTrainerRelationshipUseCase syncTrainerRelationshipUseCase(
      TransactionalUseCases transactional,
      UserDirectory users,
      IntegrationEventLog integrationEvents,
      AuditLog auditLog,
      ClockPort clock) {
    return transactional.wrap(
        SyncTrainerRelationshipUseCase.class,
        new SyncTrainerRelationshipService(users, integrationEvents, auditLog, clock));
  }
}
