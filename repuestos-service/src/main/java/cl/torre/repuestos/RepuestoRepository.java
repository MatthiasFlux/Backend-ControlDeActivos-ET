package cl.torre.repuestos;

import cl.torre.plataforma.Repositorio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RepuestoRepository extends Repositorio {
    public RepuestoRepository(JdbcTemplate jdbc){
        super(jdbc,"tc_repuestos","nombre","unidad","minimo");
    }
}
