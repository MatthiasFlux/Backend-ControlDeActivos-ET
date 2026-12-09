package cl.torre.ordenes;

import cl.torre.plataforma.*;
import static cl.torre.plataforma.Datos.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrdenService extends Crud<OrdenRequest> {
    public OrdenService(OrdenRepository repo,Sesion sesion,Eventos eventos,Red red){
        super(repo,sesion,eventos,red);
    }
    @Override protected void autorizar(boolean escritura){sesion.roles("TECNICO","ADMIN","JEFE_MANTENIMIENTO");}
    @Override protected boolean visible(Map<String,Object> r){return !sesion.tecnico() || sesion.email().equals(r.get("tecnicoEmail"));}
    @Override protected void validarBaja(Map<String,Object> r){
        sesion.gestion();exigir(!"CERRADA".equals(r.get("estado")),"La orden ya está cerrada");
    }
    @Override protected void preparar(Map<String,Object> datos,Map<String,Object> anterior){
        long folio=numero(datos,"incidenciaId"), tecnico=numero(datos,"tecnicoId");
        String estado=datos.get("estado").toString();
        if(sesion.tecnico()){
            if(anterior==null||numero(anterior,"tecnicoId")!=tecnico||numero(anterior,"incidenciaId")!=folio||
                !Objects.equals(anterior.get("descripcion"),datos.get("descripcion")))
                throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"Solo puedes actualizar el avance de tu orden");
        } else {
            var ficha=red.detalle(8086,"tecnicos",tecnico,sesion.token());
            datos.put("tecnicoEmail",ficha.get("email"));datos.put("tecnicoNombre",ficha.get("nombre"));
        }
        if(anterior==null){
            exigir(folio>0 && "ASIGNADA".equals(estado),"Una OT correctiva requiere un folio pendiente y comienza asignada");
            exigir(repo.listar().stream().noneMatch(r->numero(r,"incidenciaId")==folio),"Esta incidencia ya tiene una OT");
            exigir("PENDIENTE".equals(red.detalle(8083,"solicitudes",folio,sesion.token()).get("estado")),"Selecciona una incidencia pendiente");
        } else {
            String previo=anterior.get("estado").toString();
            exigir(folio==numero(anterior,"incidenciaId") && !previo.equals("CERRADA") &&
                !(previo.equals("ASIGNADA")&&estado.equals("CERRADA")) && !(previo.equals("EN_PROCESO")&&estado.equals("ASIGNADA")),"Transición de orden inválida");
            if(estado.equals("CERRADA")) exigir(datos.get("observacion")!=null && !datos.get("observacion").toString().isBlank(),"Indica el resultado del trabajo");
        }
    }
    @Override protected Map<String,Object> detalles(String metodo,Map<String,Object> fila){
        var extra=new LinkedHashMap<String,Object>();extra.put("destinatario",fila.get("tecnicoEmail"));
        if(numero(fila,"incidenciaId")>0){
            var avance=new LinkedHashMap<String,Object>();
            avance.put("ordenId",fila.get("id"));avance.put("tecnico",fila.get("tecnicoNombre"));
            avance.put("estado",metodo.equals("DELETE")?"CANCELADA":fila.get("estado"));avance.put("observacion",fila.get("observacion"));
            extra.put("incidenciaId",fila.get("incidenciaId"));extra.put("avance",avance);
        }
        return extra;
    }
    @Transactional public Map<String,Object> preventiva(Map<String,Object> datos){
        repo.bloquear();
        for(var r:repo.listar()) if(Objects.equals(r.get("ocurrencia"),datos.get("ocurrencia")))return r;
        var orden=repo.insertar(datos);
        eventos.guardar("POST",numero(orden,"id"),datos.get("actor").toString(),detalles("POST",orden));
        return orden;
    }
}
