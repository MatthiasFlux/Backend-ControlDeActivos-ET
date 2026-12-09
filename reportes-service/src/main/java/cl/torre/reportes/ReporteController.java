package cl.torre.reportes;

import cl.torre.plataforma.Red;
import cl.torre.plataforma.Sesion;
import java.time.*;
import java.util.*;
import java.util.function.Function;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/reportes")
public class ReporteController {
    private final Red red;
    private final Sesion sesion;
    public ReporteController(Red red,Sesion sesion){this.red=red;this.sesion=sesion;}
    public record Indicador(String indicador,Number valor){}
    private static boolean dentro(Object valor, LocalDate desde, LocalDate hasta) {
        LocalDate dia=LocalDate.parse(valor.toString().substring(0,10));
        return (desde==null || !dia.isBefore(desde)) && (hasta==null || !dia.isAfter(hasta));
    }
    private static void agrupar(List<Indicador> salida,List<Map<String,Object>> datos,Function<Map<String,Object>,String> etiqueta){
        Map<String,Integer> conteo=new TreeMap<>();
        datos.forEach(f->conteo.merge(etiqueta.apply(f),1,Integer::sum));
        conteo.forEach((nombre,total)->salida.add(new Indicador(nombre,total)));
    }
    @GetMapping public List<Indicador> listar(@RequestParam(required=false) LocalDate desde,@RequestParam(required=false) LocalDate hasta){
        sesion.gestion();
        if(desde!=null && hasta!=null && desde.isAfter(hasta))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Rango inválido");
        String token=sesion.token();
        var fallas=red.lista(8083,"solicitudes",token).stream().filter(f->dentro(f.get("fechaCreacion"),desde,hasta)).toList();
        var trabajos=red.lista(8087,"ordenes",token).stream().filter(t->dentro(t.get("creado"),desde,hasta)).toList();
        var preventivos=trabajos.stream().filter(t->t.get("planId")!=null).toList();
        var promedio=fallas.stream().filter(f->"RESUELTA".equals(f.get("estado")) && f.get("fechaActualizacion")!=null)
            .mapToDouble(f->Math.max(0,Duration.between(LocalDateTime.parse(f.get("fechaCreacion").toString()),
                LocalDateTime.parse(f.get("fechaActualizacion").toString())).toSeconds())/3600.0).average();
        var salida=new ArrayList<Indicador>();
        salida.add(new Indicador("Activos operativos actuales",red.lista(8082,"recursos",token).stream().filter(a->Boolean.TRUE.equals(a.get("operativo"))).count()));
        salida.add(new Indicador("Incidencias pendientes del periodo",fallas.stream().filter(f->"PENDIENTE".equals(f.get("estado"))).count()));
        salida.add(new Indicador("Tiempo medio de resolución (horas)",promedio.isPresent()?Math.round(promedio.getAsDouble()*100)/100.0:null));
        salida.add(new Indicador("Preventivos programados",preventivos.size()));
        salida.add(new Indicador("Preventivos completados",preventivos.stream().filter(t->"CERRADA".equals(t.get("estado"))).count()));
        salida.add(new Indicador("Planes preventivos activos",red.lista(8088,"planes",token).size()));
        agrupar(salida,fallas,f->"Fallas · "+f.get("recursoNombre")+" (#"+f.get("recursoId")+")");
        agrupar(salida,trabajos.stream().filter(t->!"CERRADA".equals(t.get("estado"))).toList(),t->"OT abiertas · "+t.get("tecnicoNombre"));
        return salida;
    }
}
