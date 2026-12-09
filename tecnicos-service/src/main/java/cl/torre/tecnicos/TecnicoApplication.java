package cl.torre.tecnicos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages={"cl.torre.tecnicos","cl.torre.plataforma"})
public class TecnicoApplication {
    public static void main(String[] args){SpringApplication.run(TecnicoApplication.class,args);}
}
