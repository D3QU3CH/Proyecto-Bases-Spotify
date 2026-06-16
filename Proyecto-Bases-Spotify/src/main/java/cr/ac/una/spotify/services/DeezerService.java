package cr.ac.una.spotify.services;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;

@Service
public class DeezerService {

    private final RestTemplate restTemplate = new RestTemplate();// para hacer peticiones a la pai
    private static final String BASE_URL = "https://api.deezer.com/search?q=";// url de la api

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> buscarCanciones(String query) {
        String url = BASE_URL + query.replace(" ", "+");

        Map<String, Object> respuesta = restTemplate.getForObject(url, Map.class); // esto para que al buscar la api devuelva un json que entienda java

        if (respuesta == null || respuesta.get("data") == null) {
            return List.of();
        }

        return (List<Map<String, Object>>) respuesta.get("data");
    }
}