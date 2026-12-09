package cl.torre.movimientos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages={"cl.torre.movimientos","cl.torre.plataforma"})
public class MovimientoApplication {
    public static void main(String[] args){SpringApplication.run(MovimientoApplication.class,args);}
}
