package cl.torre.movimientos;

import cl.torre.plataforma.*;
import static cl.torre.plataforma.Datos.*;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class MovimientoService extends Crud<MovimientoRequest> {
    public MovimientoService(MovimientoRepository repo,Sesion sesion,Eventos eventos,Red red){
        super(repo,sesion,eventos,red);
    }
    @Override protected void preparar(Map<String,Object> datos,Map<String,Object> anterior){
        long repuesto=numero(datos,"repuestoId"), orden=numero(datos,"ordenId"), cantidad=numero(datos,"cantidad");
        red.detalle(8090,"repuestos",repuesto,sesion.token());
        if(orden>0)red.detalle(8087,"ordenes",orden,sesion.token());
        var movimientos=repo.listar().stream().filter(m->numero(m,"repuestoId")==repuesto).toList();
        long saldo=movimientos.stream().mapToLong(m->numero(m,"cantidad")*("CONSUMO".equals(m.get("tipo"))?-1:1)).sum();
        switch(datos.get("tipo").toString()){
            case "CONSUMO" -> exigir(orden>0 && saldo>=cantidad,"El consumo requiere una orden y saldo suficiente");
            case "DEVOLUCION" -> {
                long origen=numero(datos,"movimientoOrigenId");
                long consumido=movimientos.stream().filter(m->numero(m,"id")==origen && numero(m,"ordenId")==orden && "CONSUMO".equals(m.get("tipo"))).mapToLong(m->numero(m,"cantidad")).sum();
                long devuelto=movimientos.stream().filter(m->numero(m,"movimientoOrigenId")==origen && "DEVOLUCION".equals(m.get("tipo"))).mapToLong(m->numero(m,"cantidad")).sum();
                exigir(orden>0 && origen>0 && cantidad<=consumido-devuelto,"La devolución excede el consumo de la orden");
            }
        }
        datos.put("saldo",saldo+("CONSUMO".equals(datos.get("tipo"))?-cantidad:cantidad));
    }
}
