package com.coutureos.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Cors cors = new Cors();
    private Ai ai = new Ai();
    private Uploads uploads = new Uploads();
    private Seed seed = new Seed();

    @Data
    public static class Jwt {
        private String secret;
        private long expirationMinutes = 720;
        private String issuer = "couture-os-ai";
    }

    @Data
    public static class Cors {
        private String allowedOrigins = "http://localhost:5173";
    }

    @Data
    public static class Ai {
        private String baseUrl = "http://localhost:8000";
        private long timeoutSeconds = 12;
    }

    @Data
    public static class Uploads {
        private String dir = "./uploads";
        private long maxImageMb = 15;
        private long maxModelMb = 25;
    }

    @Data
    public static class Seed {
        private boolean enabled = true;
    }
}
