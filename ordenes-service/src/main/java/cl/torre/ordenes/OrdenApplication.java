package cl.torre.ordenes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages={"cl.torre.ordenes","cl.torre.plataforma"})
public class OrdenApplication {
    public static void main(String[] args){SpringApplication.run(OrdenApplication.class,args);}
}
