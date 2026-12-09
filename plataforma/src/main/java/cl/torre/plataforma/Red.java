package cl.torre.plataforma;

import java.util.*;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;

@Component
public class Red {
    private final RestTemplate http;
    private final String clave;
    public Red(RestTemplateBuilder builder,@Value("${TORRE_EVENT_KEY}") String clave) {
        this.http=builder.connectTimeout(Duration.ofSeconds(3)).readTimeout(Duration.ofSeconds(10)).build();
        this.clave=clave;
    }
    public void interna(String valor) {
        if(!clave.equals(valor)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Origen interno requerido");
    }
    public Object llamar(int puerto,String ruta,HttpMethod metodo,String token,Object datos,boolean interna) {
        HttpHeaders headers=new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if(token!=null) headers.set(HttpHeaders.AUTHORIZATION,token);
        if(interna) headers.set("X-Torre-Interna",clave);
        try {
            return http.exchange("http://127.0.0.1:"+puerto+ruta,metodo,new HttpEntity<>(datos,headers),Object.class).getBody();
        } catch(HttpStatusCodeException e) {
            throw new ResponseStatusException(e.getStatusCode(),"La operación fue rechazada por el servicio relacionado",e);
        } catch(ResourceAccessException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Servicio relacionado no disponible",e);
        }
    }
    public Map<String,Object> detalle(int puerto,String recurso,long id,String token) {
        return Datos.mapa(llamar(puerto,"/api/v1/"+recurso+"/"+id,HttpMethod.GET,token,null,false));
    }
    @SuppressWarnings("unchecked")
    public List<Map<String,Object>> lista(int puerto,String recurso,String token) {
        return (List<Map<String,Object>>)llamar(puerto,"/api/v1/"+recurso,HttpMethod.GET,token,null,false);
    }
    public Object enviar(int puerto,String ruta,Object datos) {
        return llamar(puerto,ruta,HttpMethod.POST,null,datos,true);
    }
}