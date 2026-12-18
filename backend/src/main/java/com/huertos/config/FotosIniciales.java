package com.huertos.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

/**
 * Copia al arrancar las fotografías iniciales (plantas del MSP y huertos demo) que trae el jar.
 * Nunca sobrescribe una fotografía que ya esté en el directorio.
 */
@Component
public class FotosIniciales implements ApplicationRunner {

    private static final List<String> SUBCARPETAS = List.of("plantas", "huertos");

    private final Path directorioBase;

    public FotosIniciales(@Value("${app.fotos.directorio}") String directorio) {
        this.directorioBase = Path.of(directorio);
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        for (String subcarpeta : SUBCARPETAS) {
            Path destino = directorioBase.resolve(subcarpeta);
            Files.createDirectories(destino);
            for (Resource foto : resolver.getResources("classpath:fotos-iniciales/" + subcarpeta + "/*")) {
                if (foto.isReadable() && foto.getFilename() != null) {
                    copiarSiFalta(foto, destino.resolve(foto.getFilename()));
                }
            }
        }
    }

    private static void copiarSiFalta(Resource foto, Path destino) throws IOException {
        if (Files.notExists(destino)) {
            try (InputStream contenido = foto.getInputStream()) {
                Files.copy(contenido, destino);
            }
        }
    }
}
