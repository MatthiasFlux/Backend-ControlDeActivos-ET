package cl.torre.agenda;

import java.util.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/reservas")
public class ReservaController {
    private final ReservaService servicio;
    public ReservaController(ReservaService servicio){this.servicio=servicio;}
    @GetMapping public List<Map<String,Object>> listar(){return servicio.listar();}
    @GetMapping("/{id}") public Map<String,Object> detalle(@PathVariable long id){return servicio.detalle(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> crear(@Valid @RequestBody ReservaRequest body){return servicio.guardar(null,body);}
    @PutMapping("/{id}") public Map<String,Object> editar(@PathVariable long id,@Valid @RequestBody ReservaRequest body){return servicio.guardar(id,body);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable long id){servicio.eliminar(id);}
}
