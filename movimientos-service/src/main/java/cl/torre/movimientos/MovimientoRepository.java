package cl.torre.movimientos;

import cl.torre.plataforma.Repositorio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class MovimientoRepository extends Repositorio {
    public MovimientoRepository(JdbcTemplate jdbc){
        super(jdbc,"tc_movimientos","repuestoId","tipo","cantidad","ordenId","movimientoOrigenId","saldo");
    }
}
