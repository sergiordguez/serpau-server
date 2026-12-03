package app.serpau.compartido.almacenamiento;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import app.serpau.compartido.config.SerpauProperties;

/** Cliente mínimo de Supabase Storage para el bucket privado de fotos. */
@Component
public class AlmacenamientoFotos {

    private static final Logger log = LoggerFactory.getLogger(AlmacenamientoFotos.class);

    /** Validez de las URLs firmadas de lectura: 24 h. */
    private static final int SEGUNDOS_LECTURA = 86_400;

    private final RestClient cliente;
    private final String base;
    private final String bucket;

    public AlmacenamientoFotos(SerpauProperties propiedades, RestClient.Builder builder) {
        SerpauProperties.Supabase supabase = propiedades.supabase();
        String url = supabase.url() == null ? "" : supabase.url().replaceAll("/+$", "");
        this.base = url + "/storage/v1";
        this.bucket = supabase.bucket();
        this.cliente = builder
                .baseUrl(base)
                .defaultHeader("apikey", supabase.claveServicio())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + supabase.claveServicio())
                .build();
    }

    /** Crea el bucket privado si no existe. Nunca impide el arranque. */
    @EventListener(ApplicationReadyEvent.class)
    public void asegurarBucket() {
        try {
            cliente.post()
                    .uri("/bucket")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("id", bucket, "name", bucket, "public", false))
                    .retrieve()
                    .toBodilessEntity();
            log.info("Bucket '{}' creado", bucket);
        } catch (RestClientResponseException e) {
            log.info("Bucket '{}' no creado (probablemente ya existe): {}", bucket, e.getStatusCode());
        } catch (Exception e) {
            log.warn("No se pudo comprobar el bucket '{}': {}", bucket, e.getMessage());
        }
    }

    /** Devuelve una URL firmada para subir un fichero con PUT. */
    public String firmarSubida(String ruta) {
        RespuestaFirmaSubida respuesta = cliente.post()
                .uri("/object/upload/sign/" + bucket + "/" + ruta)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of())
                .retrieve()
                .body(RespuestaFirmaSubida.class);
        if (respuesta == null || respuesta.url() == null) {
            throw new IllegalStateException("Supabase no devolvió la URL de subida");
        }
        return base + respuesta.url();
    }

    /** Firma varias rutas de lectura en una sola llamada. Devuelve ruta → URL completa. */
    public Map<String, String> firmarLectura(Collection<String> rutas) {
        Map<String, String> urls = new HashMap<>();
        List<String> pendientes = rutas.stream().distinct().toList();
        if (pendientes.isEmpty()) {
            return urls;
        }
        try {
            List<FirmaLectura> firmas = cliente.post()
                    .uri("/object/sign/" + bucket)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("expiresIn", SEGUNDOS_LECTURA, "paths", pendientes))
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<FirmaLectura>>() {
                    });
            if (firmas != null) {
                for (FirmaLectura firma : firmas) {
                    if (firma.path() != null && firma.signedURL() != null) {
                        urls.put(firma.path(), base + firma.signedURL());
                    }
                }
            }
        } catch (RestClientException e) {
            log.warn("No se pudieron firmar {} rutas: {}", pendientes.size(), e.getMessage());
        }
        return urls;
    }

    /** Borra ficheros. Los fallos se registran pero no se propagan. */
    public void borrar(Collection<String> rutas) {
        if (rutas.isEmpty()) {
            return;
        }
        try {
            cliente.method(HttpMethod.DELETE)
                    .uri("/object/" + bucket)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("prefixes", List.copyOf(rutas)))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.warn("No se pudieron borrar {} ficheros: {}", rutas.size(), e.getMessage());
        }
    }

    record RespuestaFirmaSubida(String url) {
    }

    record FirmaLectura(String path, String signedURL, String error) {
    }
}
