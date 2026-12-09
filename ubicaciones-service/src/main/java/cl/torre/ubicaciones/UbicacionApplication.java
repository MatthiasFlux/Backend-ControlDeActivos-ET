package cl.torre.ubicaciones;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages={"cl.torre.ubicaciones","cl.torre.plataforma"})
public class UbicacionApplication {
    public static void main(String[] args){SpringApplication.run(UbicacionApplication.class,args);}
}
