package cl.torre.usuarios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages={"cl.torre.usuarios","cl.torre.plataforma"})
public class UsuarioApplication {
    public static void main(String[] args){SpringApplication.run(UsuarioApplication.class,args);}
}
