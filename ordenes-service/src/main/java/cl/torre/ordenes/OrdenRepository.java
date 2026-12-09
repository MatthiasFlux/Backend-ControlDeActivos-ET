package cl.torre.ordenes;

import cl.torre.plataforma.Repositorio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class OrdenRepository extends Repositorio {
    public OrdenRepository(JdbcTemplate jdbc){
        super(jdbc,"tc_ordenes","incidenciaId","tecnicoId","descripcion","estado","observacion","tecnicoNombre","tecnicoEmail","planId","activoId","reservaId","ocurrencia","actor");
    }
}
