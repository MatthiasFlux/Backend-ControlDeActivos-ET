package cl.torre.preventivos;

import java.util.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/planes")
public class PlanController {
    private final PlanService servicio;
    public PlanController(PlanService servicio){this.servicio=servicio;}
    @GetMapping public List<Map<String,Object>> listar(){return servicio.listar();}
    @GetMapping("/{id}") public Map<String,Object> detalle(@PathVariable long id){return servicio.detalle(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> crear(@Valid @RequestBody PlanRequest body){return servicio.guardar(null,body);}
    @PutMapping("/{id}") public Map<String,Object> editar(@PathVariable long id,@Valid @RequestBody PlanRequest body){return servicio.guardar(id,body);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable long id){servicio.eliminar(id);}
    @PostMapping("/{id}/programar")
    public Map<String,Object> programar(@PathVariable long id,@RequestBody Map<String,String> body){return servicio.programar(id,body.get("fecha"));}
}
