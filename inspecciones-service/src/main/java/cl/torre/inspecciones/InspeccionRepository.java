package cl.torre.inspecciones;

import cl.torre.plataforma.Repositorio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class InspeccionRepository extends Repositorio {
    public InspeccionRepository(JdbcTemplate jdbc){
        super(jdbc,"tc_inspecciones","activoId","fecha","hallazgo","resultado");
    }
}
