package cl.torre.tecnicos;

import cl.torre.plataforma.Repositorio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TecnicoRepository extends Repositorio {
    public TecnicoRepository(JdbcTemplate jdbc){
        super(jdbc,"tc_tecnicos","nombre","email","especialidad","capacidad");
    }
}
