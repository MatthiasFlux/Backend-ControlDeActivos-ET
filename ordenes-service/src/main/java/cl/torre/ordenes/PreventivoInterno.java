package cl.torre.ordenes;

import java.util.Map;
import cl.torre.plataforma.Red;
import org.springframework.web.bind.annotation.*;

@RestController
public class PreventivoInterno {
    private final Red red;
    private final OrdenService servicio;
    public PreventivoInterno(Red red,OrdenService servicio){this.red=red;this.servicio=servicio;}
    @PostMapping("/interno/preventivo")
    public Map<String,Object> registrar(@RequestHeader("X-Torre-Interna") String clave,@RequestBody Map<String,Object> datos){
        red.interna(clave);
        return servicio.preventiva(datos);
    }
}
