package cl.torre.plataforma;

import java.time.Instant;
import java.util.*;
import org.springframework.jdbc.core.*;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Cada repositorio declara su tabla y sus columnas en el módulo propietario. */
public class Repositorio {
    protected final JdbcTemplate jdbc;
    private final String tabla;
    private final List<String> campos;
    private final SimpleJdbcInsert alta;
    public Repositorio(JdbcTemplate jdbc,String tabla,String... campos){
        this.jdbc=jdbc;this.tabla=tabla;this.campos=List.of(campos);
        this.alta=new SimpleJdbcInsert(jdbc).withTableName(tabla).usingGeneratedKeyColumns("id");
    }
    public void bloquear(){jdbc.queryForObject("SELECT id FROM "+tabla+"_lock WHERE id=1 FOR UPDATE",Long.class);}
    protected Map<String,Object> fila(java.sql.ResultSet rs,int indice) throws java.sql.SQLException {
        Map<String,Object> fila=new LinkedHashMap<>();
        fila.put("id",rs.getLong("id"));
        for(String campo:campos) fila.put(campo,rs.getObject(campo));
        fila.put("creado",rs.getString("creado"));
        return fila;
    }
    public List<Map<String,Object>> listar(){return jdbc.query("SELECT * FROM "+tabla+" ORDER BY id DESC",this::fila);}
    public Map<String,Object> buscar(long id){
        return jdbc.query("SELECT * FROM "+tabla+" WHERE id=?",this::fila,id).stream().findFirst()
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Registro inexistente"));
    }
    public Map<String,Object> insertar(Map<String,Object> datos){
        Map<String,Object> valores=new LinkedHashMap<>();
        for(String campo:campos) valores.put(campo,datos.get(campo));
        valores.put("creado",Instant.now().toString());
        return buscar(alta.executeAndReturnKey(valores).longValue());
    }
    public Map<String,Object> editar(long id,Map<String,Object> datos){
        List<Object> valores=new ArrayList<>();
        List<String> columnas=new ArrayList<>();
        for(String campo:campos) if(datos.containsKey(campo)){columnas.add(campo+"=?");valores.add(datos.get(campo));}
        if(!columnas.isEmpty()){
            valores.add(id);
            jdbc.update("UPDATE "+tabla+" SET "+String.join(",",columnas)+" WHERE id=?",valores.toArray());
        }
        return buscar(id);
    }
    public void eliminar(long id){jdbc.update("DELETE FROM "+tabla+" WHERE id=?",id);}
}