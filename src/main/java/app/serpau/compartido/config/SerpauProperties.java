package app.serpau.compartido.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "serpau")
public record SerpauProperties(List<String> origenesPermitidos, Supabase supabase) {

    public record Supabase(String url, String claveServicio, String bucket) {
    }
}
