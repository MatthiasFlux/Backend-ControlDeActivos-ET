package cl.torre.preventivos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages={"cl.torre.preventivos","cl.torre.plataforma"})
public class PlanApplication {
    public static void main(String[] args){SpringApplication.run(PlanApplication.class,args);}
}
