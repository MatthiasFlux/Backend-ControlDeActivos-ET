package cl.torre.inspecciones;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages={"cl.torre.inspecciones","cl.torre.plataforma"})
public class InspeccionApplication {
    public static void main(String[] args){SpringApplication.run(InspeccionApplication.class,args);}
}
