package cl.torre.repuestos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages={"cl.torre.repuestos","cl.torre.plataforma"})
public class RepuestoApplication {
    public static void main(String[] args){SpringApplication.run(RepuestoApplication.class,args);}
}
