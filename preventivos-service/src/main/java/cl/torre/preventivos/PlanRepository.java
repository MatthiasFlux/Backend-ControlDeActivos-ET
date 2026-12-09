package cl.torre.preventivos;

import cl.torre.plataforma.Repositorio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PlanRepository extends Repositorio {
    public PlanRepository(JdbcTemplate jdbc){
        super(jdbc,"tc_planes","activoId","tecnicoId","actividad","frecuenciaDias","proximaFecha","tecnicoNombre","tecnicoEmail","ultimaOrdenId");
    }
}
