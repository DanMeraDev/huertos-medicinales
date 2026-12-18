package com.huertos.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.foro")
public record ForoProperties(List<String> palabrasProhibidas) {
}
