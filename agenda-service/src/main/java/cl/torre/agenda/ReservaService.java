package cl.torre.agenda;

import cl.torre.plataforma.*;
import static cl.torre.plataforma.Datos.*;
import java.util.*;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservaService extends Crud<ReservaRequest> {
    public ReservaService(ReservaRepository repo,Sesion sesion,Eventos eventos,Red red){
        super(repo,sesion,eventos,red);
    }
    private void verificarHorario(Map<String,Object> datos,long excluir){
        var inicio=LocalDateTime.parse(datos.get("inicio").toString());
        var fin=LocalDateTime.parse(datos.get("fin").toString());
        exigir(fin.isAfter(inicio),"El fin debe ser posterior al inicio");
        boolean ocupado=repo.listar().stream().filter(r->numero(r,"id")!=excluir)
            .filter(r->numero(r,"tecnicoId")==numero(datos,"tecnicoId")||numero(r,"activoId")==numero(datos,"activoId"))
            .anyMatch(r->LocalDateTime.parse(r.get("inicio").toString()).isBefore(fin) && inicio.isBefore(LocalDateTime.parse(r.get("fin").toString())));
        exigir(!ocupado,"El técnico o el activo ya está reservado en ese horario");
    }
    @Override protected void preparar(Map<String,Object> datos,Map<String,Object> anterior){
        red.detalle(8082,"recursos",numero(datos,"activoId"),sesion.token());
        red.detalle(8086,"tecnicos",numero(datos,"tecnicoId"),sesion.token());
        verificarHorario(datos,anterior==null?0:numero(anterior,"id"));
    }
    @Transactional public Map<String,Object> preventiva(Map<String,Object> datos){
        repo.bloquear();
        for(var r:repo.listar()) if(Objects.equals(r.get("ocurrencia"),datos.get("ocurrencia"))) return r;
        verificarHorario(datos,0);
        var reserva=repo.insertar(datos);
        eventos.guardar("POST",numero(reserva,"id"),datos.get("actor").toString(),Map.of());
        return reserva;
    }
}
