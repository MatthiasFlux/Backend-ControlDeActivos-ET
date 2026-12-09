package cl.torre.plataforma;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.*;
import java.time.Instant;

/** La escritura del evento participa en la misma transacción que el cambio de negocio. */
@Component
public class Eventos {
    private final JdbcTemplate jdbc;
    private final Red red;
    private final String servicio;
    private final String mascara;
    public Eventos(JdbcTemplate jdbc, Red red,@Value("${spring.application.name}") String servicio,@Value("${torre.mascara}") String mascara){
        this.jdbc=jdbc;this.red=red;this.servicio=servicio;this.mascara=mascara;
    }
    public void guardar(String operacion,long id,String actor,Map<String,Object> detalles){
        Map<String,Object> ev=new LinkedHashMap<>(detalles);
        ev.put("eventoId",UUID.randomUUID().toString());ev.put("modulo",mascara);ev.put("operacion",operacion);
        ev.put("registroId",id);ev.put("actor",actor);ev.put("fecha",Instant.now().toString());
        jdbc.update("INSERT INTO tc_pendiente(servicio,cuerpo) VALUES (?,?)",servicio,Datos.json(ev));
    }
    @Scheduled(fixedDelay=1500)
    public void entregar(){
        var filas=jdbc.queryForList("SELECT id,cuerpo FROM tc_pendiente WHERE servicio=? ORDER BY id LIMIT 30",servicio);
        for(var fila:filas){
            var evento=Datos.leer(fila.get("cuerpo").toString());
            try{
                if(evento.containsKey("avance")) red.enviar(8083,"/api/v1/solicitudes/"+evento.get("incidenciaId")+"/orden",evento.get("avance"));
                red.enviar(8094,"/interno/eventos",evento);
                red.enviar(8093,"/interno/eventos",evento);
                jdbc.update("DELETE FROM tc_pendiente WHERE id=?",fila.get("id"));
            } catch(org.springframework.web.server.ResponseStatusException e){return;}
        }
    }
}