package com.app.mantenimiento_service.service;

import com.app.mantenimiento_service.dto.RecursoExternoDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecursosClientService {

    private final RestClient restClient;

    @Value("${servicios.recursos.url}")
    private String recursosUrl;
    @Value("${TORRE_EVENT_KEY}") private String claveInterna;

    public RecursoExternoDTO obtenerRecurso(Long recursoId, String jwtToken) {
        try {
            return restClient.get()
                    .uri(recursosUrl + "/" + recursoId)
                    .headers(h -> h.setBearerAuth(jwtToken))
                    .retrieve()
                    .body(RecursoExternoDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new IllegalArgumentException("El recurso con ID " + recursoId + " no existe en Torre Central");
        } catch (Exception e) {
            log.error("Error al consultar recursos-service: {}", e.getMessage());
            throw new IllegalStateException("No se pudo validar el recurso en recursos-service");
        }
    }

    public void actualizarEstadoOperativo(Long recursoId, boolean operativo, String jwtToken) {
        try {
            restClient.patch()
                    .uri(recursosUrl + "/" + recursoId + "/estado")
                    .headers(h -> { if(jwtToken!=null) h.setBearerAuth(jwtToken); })
                    .header("X-Torre-Interna",claveInterna)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("operativo", operativo))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo actualizar la operatividad del activo", e);
        }
    }
}