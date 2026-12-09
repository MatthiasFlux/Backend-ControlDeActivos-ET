package cl.torre.ubicaciones;

import cl.torre.plataforma.Repositorio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UbicacionRepository extends Repositorio {
    public UbicacionRepository(JdbcTemplate jdbc){
        super(jdbc,"tc_ubicaciones","nombre","piso");
    }
}
