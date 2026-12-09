package cl.torre.plataforma;

import java.util.*;
import org.springframework.transaction.annotation.Transactional;

public class Crud<T> {
    protected final Repositorio repo;
    protected final Sesion sesion;
    protected final Eventos eventos;
    protected final Red red;
    public Crud(Repositorio repo,Sesion sesion,Eventos eventos,Red red){
        this.repo=repo;this.sesion=sesion;this.eventos=eventos;this.red=red;
    }
    protected void autorizar(boolean escritura){sesion.gestion();}
    protected boolean visible(Map<String,Object> r){return true;}
    protected void preparar(Map<String,Object> datos,Map<String,Object> anterior){}
    protected void validarBaja(Map<String,Object> anterior){}
    protected Map<String,Object> detalles(String operacion,Map<String,Object> registro){return Map.of();}
    protected Map<String,Object> acceso(long id){
        var registro=repo.buscar(id);
        if(!visible(registro)) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
        return registro;
    }
    public List<Map<String,Object>> listar(){autorizar(false);return repo.listar().stream().filter(this::visible).toList();}
    public Map<String,Object> detalle(long id){autorizar(false);return acceso(id);}
    @Transactional
    public Map<String,Object> guardar(Long id,T body){
        autorizar(true);repo.bloquear();
        var anterior=id==null?null:acceso(id);
        var datos=Datos.mapa(body);
        preparar(datos,anterior);
        var fila=id==null?repo.insertar(datos):repo.editar(id,datos);
        String metodo=id==null?"POST":"PUT";
        eventos.guardar(metodo,Datos.numero(fila,"id"),sesion.email(),detalles(metodo,fila));
        return fila;
    }
    @Transactional
    public void eliminar(long id){
        autorizar(true);repo.bloquear();var fila=acceso(id);validarBaja(fila);
        repo.eliminar(id);eventos.guardar("DELETE",id,sesion.email(),detalles("DELETE",fila));
    }
}