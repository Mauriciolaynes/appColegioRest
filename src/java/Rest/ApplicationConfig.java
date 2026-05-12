package Rest;

import java.util.Set;
import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

@ApplicationPath("api")
public class ApplicationConfig extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> resources = new java.util.HashSet<>();
        addRestResourceClasses(resources);
        return resources;
    }

    private void addRestResourceClasses(Set<Class<?>> resources) {
        resources.add(Rest.AsistenciaRest.class);
        resources.add(Rest.CursoRest.class);
        resources.add(Rest.JustificacionRest.class);
        resources.add(Rest.NotaRest.class);
        resources.add(Rest.UsuarioRest.class);
    }
}