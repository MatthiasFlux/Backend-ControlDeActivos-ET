package cl.torre.tecnicos;

import cl.torre.plataforma.*;
import static cl.torre.plataforma.Datos.*;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class TecnicoService extends Crud<TecnicoRequest> {
    public TecnicoService(TecnicoRepository repo,Sesion sesion,Eventos eventos,Red red){
        super(repo,sesion,eventos,red);
    }
    @Override protected void preparar(Map<String,Object> datos,Map<String,Object> anterior){
        datos.put("email",datos.get("email").toString().trim().toLowerCase(Locale.ROOT));
    }
}
