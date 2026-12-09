package cl.torre.notificaciones;

import cl.torre.plataforma.Repositorio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class NotificacionRepository extends Repositorio {
    public NotificacionRepository(JdbcTemplate jdbc){
        super(jdbc,"tc_notificaciones","eventoId","destinatario","mensaje","fecha","leido");
    }
    public boolean contieneEvento(String id){
        return jdbc.queryForObject("SELECT COUNT(*) FROM tc_notificaciones WHERE eventoId=?",Integer.class,id)>0;
    }
}
