package cl.torre.reportes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages={"cl.torre.reportes","cl.torre.plataforma"})
public class ReporteApplication {
    public static void main(String[] args){SpringApplication.run(ReporteApplication.class,args);}
}
