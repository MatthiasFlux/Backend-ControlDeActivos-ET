package cl.torre.plataforma;

import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.server.ResponseStatusException;

@Component @RequestScope
public class Sesion {
    private final Red red;
    private final HttpServletRequest request;
    private Map<String,Object> perfil;
    public Sesion(Red red,HttpServletRequest request){this.red=red;this.request=request;}
    public String token(){
        String token=request.getHeader("Authorization");
        if(token==null || !token.startsWith("Bearer ")) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Inicia sesión");
        return token;
    }
    private Map<String,Object> perfil(){
        if(perfil==null) perfil=Datos.mapa(red.llamar(8081,"/api/v1/usuarios/me",HttpMethod.GET,token(),null,false));
        return perfil;
    }
    public String email(){return perfil().get("email").toString();}
    public boolean tecnico(){return "TECNICO".equals(perfil().get("rol"));}
    public void roles(String... roles){
        if(!Arrays.asList(roles).contains(perfil().get("rol"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Permiso insuficiente");
    }
    public void gestion(){roles("ADMIN","JEFE_MANTENIMIENTO");}
}