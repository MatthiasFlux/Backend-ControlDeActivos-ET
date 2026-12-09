package cl.torre.usuarios;

import cl.torre.plataforma.Red;
import cl.torre.plataforma.Sesion;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {
    private final Red red;
    private final Sesion sesion;
    public UsuarioController(Red red, Sesion sesion) {this.red=red;this.sesion=sesion;}
    public record Perfil(@NotBlank String nombre, @Email @NotBlank String email, @NotBlank String oficina,
                         @NotBlank String rol, @Size(min=6) String password) {}

    private Object directorio(String sufijo,HttpMethod metodo,Perfil perfil){
        sesion.roles("ADMIN");
        return red.llamar(8081,"/api/v1/administracion"+sufijo,metodo,sesion.token(),perfil,false);
    }
    @GetMapping public Object listar(){return directorio("",HttpMethod.GET,null);}
    @GetMapping("/{id}") public Object consultar(@PathVariable long id){return directorio("/"+id,HttpMethod.GET,null);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Object crear(@Valid @RequestBody Perfil perfil){return directorio("",HttpMethod.POST,perfil);}
    @PutMapping("/{id}") public Object editar(@PathVariable long id,@Valid @RequestBody Perfil perfil){return directorio("/"+id,HttpMethod.PUT,perfil);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable long id){directorio("/"+id,HttpMethod.DELETE,null);}
}
