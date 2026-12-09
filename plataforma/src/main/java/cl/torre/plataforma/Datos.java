package cl.torre.plataforma;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;

public final class Datos {
    private static final ObjectMapper JSON = new ObjectMapper().findAndRegisterModules()
        .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private Datos() {}
    public static Map<String,Object> mapa(Object cuerpo) {
        return JSON.convertValue(cuerpo, new TypeReference<LinkedHashMap<String,Object>>(){});
    }
    public static String json(Object dato) {
        try { return JSON.writeValueAsString(dato); } catch(Exception e) {throw new IllegalStateException(e);}
    }
    public static Map<String,Object> leer(String dato) {
        try {return JSON.readValue(dato,new TypeReference<LinkedHashMap<String,Object>>(){});} catch(Exception e){throw new IllegalStateException(e);}
    }
    public static long numero(Map<String,Object> fila,String campo) {
        return fila.get(campo) instanceof Number n ? n.longValue() : 0;
    }
    public static void exigir(boolean condicion,String mensaje) {
        if(!condicion) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,mensaje);
    }
}