package cl.torre.agenda;

import cl.torre.plataforma.Repositorio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ReservaRepository extends Repositorio {
    public ReservaRepository(JdbcTemplate jdbc){
        super(jdbc,"tc_reservas","activoId","tecnicoId","inicio","fin","ocurrencia","planId");
    }
}
