package cl.torre.ubicaciones;

import cl.torre.plataforma.*;
import static cl.torre.plataforma.Datos.*;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class UbicacionService extends Crud<UbicacionRequest> {
    public UbicacionService(UbicacionRepository repo,Sesion sesion,Eventos eventos,Red red){
        super(repo,sesion,eventos,red);
    }
    @Override protected void preparar(Map<String,Object> datos,Map<String,Object> anterior){
        datos.put("nombre",datos.get("nombre").toString().trim());
        datos.put("piso",datos.get("piso").toString().trim());
    }
}
