package cl.torre.movimientos;

import java.util.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/movimientos")
public class MovimientoController {
    private final MovimientoService servicio;
    public MovimientoController(MovimientoService servicio){this.servicio=servicio;}
    @GetMapping public List<Map<String,Object>> listar(){return servicio.listar();}
    @GetMapping("/{id}") public Map<String,Object> detalle(@PathVariable long id){return servicio.detalle(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> crear(@Valid @RequestBody MovimientoRequest body){return servicio.guardar(null,body);}
}
