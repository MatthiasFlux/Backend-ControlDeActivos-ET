package cl.torre.auditoria;

import java.util.*;
import cl.torre.plataforma.*;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class EventoController {
    private final EventoRepository repo;
    private final Red red;
    private final Sesion sesion;
    public EventoController(EventoRepository repo, Red red, Sesion sesion){
        this.repo=repo;this.red=red;this.sesion=sesion;
    }
    @PostMapping("/interno/eventos") @ResponseStatus(HttpStatus.NO_CONTENT) @Transactional
    public void recibir(@RequestHeader("X-Torre-Interna") String clave,@RequestBody Map<String,Object> evento){
        red.interna(clave);
        repo.bloquear();
        String id=Objects.toString(evento.get("eventoId"),"");
        if(id.isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Falta eventoId");
        if(repo.contieneEvento(id))return;
        repo.insertar(evento);
    }
    @GetMapping("/api/v1/eventos")
    public List<Map<String,Object>> listar(){
        sesion.gestion();return repo.listar();
    }
}

