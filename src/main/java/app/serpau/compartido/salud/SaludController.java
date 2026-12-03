package app.serpau.compartido.salud;

import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Lo llama el cron externo: mantiene Render despierto y evita que Supabase pause el proyecto. */
@RestController
public class SaludController {

    private final JdbcTemplate jdbc;

    public SaludController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/api/salud")
    public Map<String, String> salud() {
        jdbc.queryForObject("select 1", Integer.class);
        return Map.of("estado", "ok");
    }
}
