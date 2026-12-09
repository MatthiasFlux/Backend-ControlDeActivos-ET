package cl.torre.agenda;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages={"cl.torre.agenda","cl.torre.plataforma"})
public class ReservaApplication {
    public static void main(String[] args){SpringApplication.run(ReservaApplication.class,args);}
}
