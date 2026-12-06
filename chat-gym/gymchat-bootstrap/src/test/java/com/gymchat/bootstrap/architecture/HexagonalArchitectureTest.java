package com.gymchat.bootstrap.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** T015: reglas de la arquitectura hexagonal (Principio III), evaluadas en cada build. */
@AnalyzeClasses(
    packages = "com.gymchat",
    importOptions = {ImportOption.DoNotIncludeTests.class, ImportOption.DoNotIncludeJars.class})
class HexagonalArchitectureTest {

  @ArchTest
  static final ArchRule DEPENDENCIES_POINT_INWARDS =
      onionArchitecture()
          .domainModels("com.gymchat.domain..")
          .applicationServices("com.gymchat.application..")
          .adapter("rest", "com.gymchat.adapter.in.rest..")
          .adapter("websocket", "com.gymchat.adapter.in.websocket..")
          .adapter("persistence", "com.gymchat.adapter.out.persistence..")
          .withOptionalLayers(true);

  @ArchTest
  static final ArchRule DOMAIN_AND_APPLICATION_ARE_PURE_JAVA =
      noClasses()
          .that()
          .resideInAnyPackage("com.gymchat.domain..", "com.gymchat.application..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "org.springframework..",
              "jakarta.persistence..",
              "com.fasterxml.jackson..",
              "tools.jackson..");

  @ArchTest
  static final ArchRule DOMAIN_DOES_NOT_KNOW_CONTRACTS =
      noClasses()
          .that()
          .resideInAnyPackage("com.gymchat.domain..", "com.gymchat.application..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("com.gymchat.contracts..");

  @ArchTest
  static final ArchRule PACKAGES_FOLLOW_CONVENTION =
      classes()
          .that()
          .resideInAPackage("com.gymchat..")
          .should()
          .resideInAnyPackage(
              "com.gymchat.contracts..",
              "com.gymchat.domain..",
              "com.gymchat.application..",
              "com.gymchat.adapter.in.rest..",
              "com.gymchat.adapter.in.websocket..",
              "com.gymchat.adapter.out.persistence..",
              "com.gymchat.bootstrap..");

  @ArchTest
  static final ArchRule JPA_ONLY_IN_PERSISTENCE =
      noClasses()
          .that()
          .resideOutsideOfPackage("com.gymchat.adapter.out.persistence..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("jakarta.persistence..");
}
