package com.gymchat.bootstrap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Punto de entrada de GymChat: el único artefacto ejecutable del monolito modular. */
@SpringBootApplication(scanBasePackages = "com.gymchat")
public class GymChatApplication {

  public static void main(String[] args) {
    SpringApplication.run(GymChatApplication.class, args);
  }
}
