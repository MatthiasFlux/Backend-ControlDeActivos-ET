package cl.torre.preventivos;

import cl.torre.plataforma.*;
import static cl.torre.plataforma.Datos.*;
import java.util.*;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlanService extends Crud<PlanRequest> {
    public PlanService(PlanRepository repo,Sesion sesion,Eventos eventos,Red red){
        super(repo,sesion,eventos,red);
    }
    @Override protected void preparar(Map<String,Object> datos,Map<String,Object> anterior){
        red.detalle(8082,"recursos",numero(datos,"activoId"),sesion.token());
        var tecnico=red.detalle(8086,"tecnicos",numero(datos,"tecnicoId"),sesion.token());
        datos.put("tecnicoEmail",tecnico.get("email"));datos.put("tecnicoNombre",tecnico.get("nombre"));
    }
    @Transactional public Map<String,Object> programar(long id,String fecha){
        sesion.gestion();repo.bloquear();
        var plan=repo.buscar(id);exigir(Objects.equals(fecha,plan.get("proximaFecha")),"La fecha del plan cambió");
        var datos=new LinkedHashMap<String,Object>();
        for(String k:List.of("activoId","tecnicoId","tecnicoEmail","tecnicoNombre"))datos.put(k,plan.get(k));
        datos.put("planId",id);datos.put("actor",sesion.email());datos.put("ocurrencia",id+"@"+fecha);
        datos.put("inicio",fecha+"T09:00");datos.put("fin",fecha+"T10:00");
        var reserva=Datos.mapa(red.enviar(8089,"/interno/preventivo",datos));
        datos.put("reservaId",reserva.get("id"));datos.put("descripcion",plan.get("actividad"));datos.put("estado","ASIGNADA");
        var orden=Datos.mapa(red.enviar(8087,"/interno/preventivo",datos));
        String proxima=LocalDate.parse(fecha).plusDays(numero(plan,"frecuenciaDias")).toString();
        eventos.guardar("PROGRAMAR",id,sesion.email(),Map.of());
        return repo.editar(id,Map.of("proximaFecha",proxima,"ultimaOrdenId",orden.get("id")));
    }
}
