package cl.torre.auditoria;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages={"cl.torre.auditoria","cl.torre.plataforma"})
public class EventoApplication {
    public static void main(String[] args){SpringApplication.run(EventoApplication.class,args);}
}
