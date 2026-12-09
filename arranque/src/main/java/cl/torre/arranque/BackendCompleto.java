package cl.torre.arranque;

import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.file.*;
import java.security.SecureRandom;
import java.time.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

/** Un proceso por aplicación Spring Boot. Se puede ejecutar desde IntelliJ o con Java 17. */
public class BackendCompleto {
    private record Modulo(String nombre,int puerto,Path jar) {}
    private static final List<Process> hijos=new CopyOnWriteArrayList<>();
    private static final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    private static final boolean WINDOWS=System.getProperty("os.name").startsWith("Windows");

    public static void main(String[] args) throws Exception {
        Path base=Path.of("").toAbsolutePath().normalize();
        if(Files.isDirectory(base.resolve("backend/arranque")))base=base.resolve("backend");
        if(!Files.isDirectory(base.resolve("arranque")))throw new IllegalStateException("Abre la carpeta backend y ejecuta desde ella.");
        Path local=base.resolve(".local");
        if(Arrays.asList(args).contains("--detener")){detenerRegistrados(local);return;}
        List<Modulo> modulos=modulos(base);
        if (requiereCompilacion(base,modulos) || !Files.isDirectory(base.resolve("lib"))) {
            throw new IllegalStateException("Compila primero el proyecto backend en IntelliJ: Maven > Lifecycle > package.");
        }
        for(Modulo m:modulos) {
            try(ServerSocket puerto=new ServerSocket()){puerto.bind(new InetSocketAddress("127.0.0.1",m.puerto));}
            catch(IOException e){throw new IllegalStateException("El puerto "+m.puerto+" de "+m.nombre+" está ocupado. Detén la instancia anterior.");}
            if(!Files.isRegularFile(m.jar))throw new FileNotFoundException(m.jar.toString());
        }
        boolean pruebaLocal = Arrays.asList(args).contains("--local");
        if (!pruebaLocal) {
            String host=System.getenv().getOrDefault("DB_HOST","127.0.0.1");
            int dbPort=Integer.parseInt(System.getenv().getOrDefault("DB_PORT","3306"));
            try(Socket socket=new Socket()){socket.connect(new InetSocketAddress(host,dbPort),3000);}
            catch(IOException e){throw new IllegalStateException("MySQL no responde en "+host+":"+dbPort+". Inicia MySQL en Laragon o ajusta DB_HOST y DB_PORT.");}
        }

        Files.createDirectories(local.resolve("logs"));
        Path pids=local.resolve("procesos.txt");
        String jwt=clave("TORRE_JWT_SECRET"), eventos=clave("TORRE_EVENT_KEY");
        Runtime.getRuntime().addShutdownHook(new Thread(BackendCompleto::detenerHijos));
        System.out.println("Iniciando el Gateway y 15 servicios Spring Boot con "+(pruebaLocal ? "H2 local" : "MySQL")+". Registros: "+local.resolve("logs"));
        Files.writeString(pids,"");
        try{
            for(int i=0;i<modulos.size();i+=4){
                var grupo=modulos.subList(i,Math.min(i+4,modulos.size()));
                for(Modulo m:grupo){
                    String java=Path.of(System.getProperty("java.home"),"bin",WINDOWS?"java.exe":"java").toString();
                    ProcessBuilder pb=new ProcessBuilder(java,"-Xms24m","-Xmx160m","-Xss512k","-XX:+UseSerialGC","-XX:ActiveProcessorCount=2",
                        "-jar",m.jar.toString(),"--spring.profiles.active="+(pruebaLocal ? "local" : "mysql"),"--spring.datasource.hikari.maximum-pool-size=4","--server.tomcat.threads.max=24");
                    if (!pruebaLocal && Arrays.asList(args).contains("--esquemas") && m.puerto != 8080) {
                        String prefijo = System.getenv().getOrDefault("DB_NAME", "tc");
                        String dominio = m.nombre.replace("-service", "");
                        pb.environment().put("DB_NAME", prefijo + "_" + dominio);
                    }
                    pb.environment().put("TORRE_JWT_SECRET",jwt);pb.environment().put("TORRE_EVENT_KEY",eventos);
                    Process hijo=pb.directory(local.toFile()).redirectErrorStream(true).redirectOutput(local.resolve("logs/"+m.nombre+".log").toFile()).start();
                    registrar(hijo,pids);
                }
                for(Modulo m:grupo)esperar(m);
            }
            HttpRequest prueba=HttpRequest.newBuilder(URI.create("http://127.0.0.1:8080/api/v2/acceso/login"))
                .header("Content-Type","application/json").timeout(Duration.ofSeconds(15)).POST(HttpRequest.BodyPublishers.ofString("{}")).build();
            if(http.send(prueba,HttpResponse.BodyHandlers.discarding()).statusCode()!=400)
                throw new IllegalStateException("El Gateway no llegó al controlador de acceso.");
            System.out.println("Backend listo: Gateway en http://127.0.0.1:8080 y 15 servicios en 8081–8095. Inicia el frontend por separado.");
            while(true){comprobarHijos();Thread.sleep(1000);}
        }finally{detenerHijos();Files.deleteIfExists(pids);}
    }

    private static boolean requiereCompilacion(Path base,List<Modulo> modulos) throws IOException {
        for(Modulo m:modulos){
            Path proyecto=m.jar.getParent().getParent();
            if(desactualizado(m.jar,proyecto))return true;
        }
        return desactualizado(base.resolve("lib/plataforma-1.jar"),base.resolve("plataforma"));
    }
    private static boolean desactualizado(Path jar, Path proyecto) throws IOException {
        if(!Files.isRegularFile(jar))return true;
        long fecha=Files.getLastModifiedTime(jar).toMillis()+2000;
        if(Files.getLastModifiedTime(proyecto.resolve("pom.xml")).toMillis()>fecha)return true;
        try(var archivos=Files.walk(proyecto.resolve("src/main"))){
            for(Path archivo:archivos.filter(Files::isRegularFile).toList()){
                if(Files.getLastModifiedTime(archivo).toMillis()>fecha)return true;
            }
        }
        return false;
    }
    private static List<Modulo> modulos(Path base) throws IOException{
        List<Modulo> resultado=new ArrayList<>();
        try(var carpetas=Files.list(base)){
            for(Path dir:carpetas.toList()){
                Path archivo=dir.resolve("src/main/resources/application.properties");
                if(!Files.isRegularFile(archivo))continue;
                Properties props=new Properties();try(var entrada=Files.newInputStream(archivo)){props.load(entrada);}
                String nombre=props.getProperty("spring.application.name");
                if(nombre==null)continue;
                int puerto=Integer.parseInt(props.getProperty("server.port"));
                String version=puerto<=8083?"0.0.1-SNAPSHOT":"1";
                resultado.add(new Modulo(nombre,puerto,dir.resolve("target/"+nombre+"-"+version+".jar")));
            }
        }
        resultado.sort(Comparator.comparingInt(Modulo::puerto));
        if(resultado.size()!=16)throw new IllegalStateException("Se esperaban 15 servicios y el Gateway. Revisa las carpetas de backend.");
        return resultado;
    }
    private static void registrar(Process proceso,Path pids)throws IOException{
        hijos.add(proceso);
        long inicio=proceso.info().startInstant().orElseThrow().toEpochMilli();
        Files.writeString(pids,proceso.pid()+" "+inicio+System.lineSeparator(),StandardOpenOption.APPEND);
    }
    private static String clave(String variable){
        String existente=System.getenv(variable);
        if(existente!=null && !existente.isBlank())return existente;
        byte[] bytes=new byte[64];new SecureRandom().nextBytes(bytes);return Base64.getEncoder().encodeToString(bytes);
    }
    private static void esperar(Modulo m) throws Exception {
        long limite=System.nanoTime()+TimeUnit.MINUTES.toNanos(3);
        while(System.nanoTime()<limite){
            comprobarHijos();
            try{
                HttpRequest req=HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+m.puerto+(m.puerto==8080?"/":"/v3/api-docs")))
                    .timeout(Duration.ofSeconds(5)).build();
                int status=http.send(req,HttpResponse.BodyHandlers.discarding()).statusCode();
                if(status==(m.puerto==8080?404:200)){System.out.println(m.nombre+" listo en "+m.puerto);return;}
            }catch(IOException ignored){}
            Thread.sleep(500);
        }
        throw new IllegalStateException(m.nombre+" no respondió. Consulta .local/logs/"+m.nombre+".log");
    }
    private static void comprobarHijos(){
        for(Process p:hijos)if(!p.isAlive())throw new IllegalStateException("Un proceso Spring terminó ("+p.pid()+"). Revisa .local/logs.");
    }
    private static void detenerHijos(){
        hijos.forEach(Process::destroy);
        for(Process p:hijos)try{if(!p.waitFor(3,TimeUnit.SECONDS))p.destroyForcibly();}
        catch(InterruptedException e){Thread.currentThread().interrupt();}
    }
    private static void detenerRegistrados(Path local)throws IOException{
        Path pids=local.resolve("procesos.txt");
        if(!Files.exists(pids)){System.out.println("No hay procesos registrados.");return;}
        for(String linea:Files.readAllLines(pids)){
            if(linea.isBlank())continue;
            String[] campos=linea.split(" ");
            ProcessHandle.of(Long.parseLong(campos[0])).filter(p->p.info().startInstant()
                .map(i->i.toEpochMilli()==Long.parseLong(campos[1])).orElse(false)).ifPresent(ProcessHandle::destroy);
        }
    }
}

