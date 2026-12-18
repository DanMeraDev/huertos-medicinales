package com.huertos.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;

class PerfilProdConfigTest {

    private static final Map<String, Object> VARIABLES_PROD_COMPLETAS = Map.of(
            "DB_URL", "jdbc:mariadb://db:3306/huertos",
            "DB_USER", "huertos_prod",
            "DB_PASSWORD", "secreto_prod",
            "CORS_ORIGINS", "https://huertos.salud.gob.ec",
            "JWT_SECRET", "clave-prod-de-al-menos-32-caracteres-segura");

    private StandardEnvironment cargarEntornoProd(Map<String, Object> variables) throws IOException {
        StandardEnvironment entorno = new StandardEnvironment();
        entorno.getPropertySources().remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
        entorno.getPropertySources().remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
        entorno.getPropertySources().addFirst(new MapPropertySource("vars", variables));
        List<PropertySource<?>> fuentes = new YamlPropertySourceLoader()
                .load("application-prod", new ClassPathResource("application-prod.yml"));
        for (PropertySource<?> fuente : fuentes) {
            entorno.getPropertySources().addLast(fuente);
        }
        return entorno;
    }

    @Test
    void perfilProdOcultaDetallesDeHealthStacktracesYDesactivaSwaggerPorDefecto() throws IOException {
        StandardEnvironment entorno = cargarEntornoProd(VARIABLES_PROD_COMPLETAS);

        assertThat(entorno.getProperty("management.endpoint.health.show-details")).isEqualTo("never");
        assertThat(entorno.getProperty("server.error.include-stacktrace")).isEqualTo("never");
        assertThat(entorno.getProperty("server.error.include-message")).isEqualTo("never");
        assertThat(entorno.getProperty("spring.jpa.show-sql")).isEqualTo("false");
        assertThat(entorno.getProperty("springdoc.api-docs.enabled")).isEqualTo("false");
        assertThat(entorno.getProperty("springdoc.swagger-ui.enabled")).isEqualTo("false");
    }

    @Test
    void perfilProdHabilitaSwaggerSoloCuandoSwaggerEnabledEsTrue() throws IOException {
        Map<String, Object> variables = new HashMap<>(VARIABLES_PROD_COMPLETAS);
        variables.put("SWAGGER_ENABLED", "true");
        StandardEnvironment entorno = cargarEntornoProd(variables);

        assertThat(entorno.getProperty("springdoc.api-docs.enabled")).isEqualTo("true");
        assertThat(entorno.getProperty("springdoc.swagger-ui.enabled")).isEqualTo("true");
    }

    @ParameterizedTest
    @CsvSource({
        "spring.datasource.url, DB_URL",
        "spring.datasource.username, DB_USER",
        "spring.datasource.password, DB_PASSWORD",
        "app.cors.allowed-origins, CORS_ORIGINS",
        "app.jwt.secreto, JWT_SECRET"
    })
    void perfilProdExigeCadaVariableObligatoriaSinValorPorDefecto(String propiedad, String variableFaltante)
            throws IOException {
        Map<String, Object> variables = new HashMap<>(VARIABLES_PROD_COMPLETAS);
        variables.remove(variableFaltante);
        StandardEnvironment entorno = cargarEntornoProd(variables);

        assertThatThrownBy(() -> entorno.getRequiredProperty(propiedad))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(variableFaltante);
    }
}
