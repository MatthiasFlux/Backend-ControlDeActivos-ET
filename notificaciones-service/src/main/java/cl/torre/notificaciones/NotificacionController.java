package cl.torre.notificaciones;

import java.util.*;
import cl.torre.plataforma.*;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class NotificacionController {
    private final NotificacionRepository repo;
    private final Red red;
    private final Sesion sesion;
    public NotificacionController(NotificacionRepository repo, Red red, Sesion sesion){
        this.repo=repo;this.red=red;this.sesion=sesion;
    }
    @PostMapping("/interno/eventos") @ResponseStatus(HttpStatus.NO_CONTENT) @Transactional
    public void recibir(@RequestHeader("X-Torre-Interna") String clave,@RequestBody Map<String,Object> evento){
        red.interna(clave);
        repo.bloquear();
        String id=Objects.toString(evento.get("eventoId"),"");
        if(id.isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Falta eventoId");
        if(repo.contieneEvento(id))return;
        var aviso=new LinkedHashMap<String,Object>();
        aviso.put("eventoId",id);
        aviso.put("destinatario",evento.getOrDefault("destinatario",evento.get("actor")));
        aviso.put("mensaje",evento.get("modulo")+" · "+evento.get("operacion")+" #"+evento.get("registroId"));
        aviso.put("fecha",evento.get("fecha"));aviso.put("leido",false);
        repo.insertar(aviso);
    }
    @GetMapping("/api/v1/notificaciones")
    public List<Map<String,Object>> listar(){
        String email=sesion.email();
        return repo.listar().stream().filter(a->email.equals(a.get("destinatario"))).toList();
    }
    @GetMapping("/api/v1/notificaciones/{id}")
    public Map<String,Object> detalle(@PathVariable long id){
        String email=sesion.email();
        var aviso=repo.buscar(id);
        if(!email.equals(aviso.get("destinatario")))throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return aviso;
    }
    @PutMapping("/api/v1/notificaciones/{id}") @Transactional
    public Map<String,Object> marcarLeido(@PathVariable long id){
        detalle(id);
        return repo.editar(id,Map.of("leido",true));
    }
}

