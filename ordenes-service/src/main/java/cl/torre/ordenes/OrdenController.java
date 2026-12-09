package cl.torre.ordenes;

import java.util.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/ordenes")
public class OrdenController {
    private final OrdenService servicio;
    public OrdenController(OrdenService servicio){this.servicio=servicio;}
    @GetMapping public List<Map<String,Object>> listar(){return servicio.listar();}
    @GetMapping("/{id}") public Map<String,Object> detalle(@PathVariable long id){return servicio.detalle(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> crear(@Valid @RequestBody OrdenRequest body){return servicio.guardar(null,body);}
    @PutMapping("/{id}") public Map<String,Object> editar(@PathVariable long id,@Valid @RequestBody OrdenRequest body){return servicio.guardar(id,body);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable long id){servicio.eliminar(id);}
}
