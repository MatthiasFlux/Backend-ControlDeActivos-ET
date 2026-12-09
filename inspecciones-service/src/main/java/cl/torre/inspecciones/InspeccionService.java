package cl.torre.inspecciones;

import cl.torre.plataforma.*;
import static cl.torre.plataforma.Datos.*;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class InspeccionService extends Crud<InspeccionRequest> {
    public InspeccionService(InspeccionRepository repo,Sesion sesion,Eventos eventos,Red red){
        super(repo,sesion,eventos,red);
    }
    @Override protected void preparar(Map<String,Object> datos,Map<String,Object> anterior){
        red.detalle(8082,"recursos",numero(datos,"activoId"),sesion.token());
    }
}
