package com.gymchat.adapter.in.rest.support;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import org.yaml.snakeyaml.Yaml;

/** Lee el contrato OpenAPI publicado por {@code gymchat-contracts} para verificar respuestas. */
public final class OpenApiContract {

  private static final Map<String, Object> SPEC = load();

  private OpenApiContract() {}

  /** Campos obligatorios de un esquema de {@code components.schemas}. */
  @SuppressWarnings("unchecked")
  public static List<String> requiredFieldsOf(String schema) {
    Map<String, Object> components = (Map<String, Object>) SPEC.get("components");
    Map<String, Object> schemas = (Map<String, Object>) components.get("schemas");
    Map<String, Object> definition = (Map<String, Object>) schemas.get(schema);
    return (List<String>) definition.get("required");
  }

  /** Métodos HTTP declarados para una ruta del contrato. */
  @SuppressWarnings("unchecked")
  public static List<String> methodsOf(String path) {
    Map<String, Object> paths = (Map<String, Object>) SPEC.get("paths");
    Map<String, Object> operations = (Map<String, Object>) paths.get(path);
    return operations.keySet().stream()
        .filter(key -> List.of("get", "put", "post", "delete", "patch").contains(key))
        .toList();
  }

  private static Map<String, Object> load() {
    try (InputStream in =
        OpenApiContract.class.getClassLoader().getResourceAsStream("api/gymchat-api.yaml")) {
      if (in == null) {
        throw new IllegalStateException("No se encontró api/gymchat-api.yaml en el classpath");
      }
      return new Yaml().load(in);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
