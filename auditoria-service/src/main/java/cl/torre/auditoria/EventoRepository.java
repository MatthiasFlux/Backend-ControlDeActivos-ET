package cl.torre.auditoria;

import cl.torre.plataforma.Repositorio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class EventoRepository extends Repositorio {
    public EventoRepository(JdbcTemplate jdbc){
        super(jdbc,"tc_eventos","eventoId","actor","modulo","operacion","registroId","fecha");
    }
    public boolean contieneEvento(String id){
        return jdbc.queryForObject("SELECT COUNT(*) FROM tc_eventos WHERE eventoId=?",Integer.class,id)>0;
    }
}
