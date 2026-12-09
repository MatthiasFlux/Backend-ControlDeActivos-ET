package cl.torre.notificaciones;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages={"cl.torre.notificaciones","cl.torre.plataforma"})
public class NotificacionApplication {
    public static void main(String[] args){SpringApplication.run(NotificacionApplication.class,args);}
}
