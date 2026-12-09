package com.app.mantenimiento_service.service;

import com.app.mantenimiento_service.dto.AsignarTecnicoRequest;
import com.app.mantenimiento_service.dto.CrearSolicitudRequest;
import com.app.mantenimiento_service.dto.RecursoExternoDTO;
import com.app.mantenimiento_service.dto.ResolverSolicitudRequest;
import com.app.mantenimiento_service.model.SolicitudMantenimiento;
import com.app.mantenimiento_service.model.enums.EstadoSolicitud;
import com.app.mantenimiento_service.repository.SolicitudRepository;
import com.app.mantenimiento_service.security.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@org.springframework.transaction.annotation.Transactional
@RequiredArgsConstructor
public class SolicitudService {

    private final SolicitudRepository solicitudRepository;
    private final RecursosClientService recursosClientService;

    public List<SolicitudMantenimiento> listarSolicitudes(UsuarioAutenticado usuario) {
        if ("JEFE_MANTENIMIENTO".equals(usuario.getRol())) {
            return solicitudRepository.findAllByOrderByFechaCreacionDesc();
        }
        return solicitudRepository.findBySolicitanteEmailOrderByFechaCreacionDesc(usuario.getEmail());
    }

    public SolicitudMantenimiento obtenerPorId(Long id, UsuarioAutenticado usuario) {
        SolicitudMantenimiento solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada con ID: " + id));

        if (!"JEFE_MANTENIMIENTO".equals(usuario.getRol())
                && !solicitud.getSolicitanteEmail().equals(usuario.getEmail())) {
            throw new IllegalStateException("No tienes acceso a esta solicitud");
        }
        return solicitud;
    }

    public SolicitudMantenimiento crearSolicitud(CrearSolicitudRequest request, UsuarioAutenticado usuario) {
        // 1. Validar que el recurso existe en recursos-service
        RecursoExternoDTO recurso = recursosClientService.obtenerRecurso(request.getRecursoId(), usuario.getToken());

        // 2. Guardar la solicitud
        SolicitudMantenimiento solicitud = SolicitudMantenimiento.builder()
                .afectaOperatividad(Boolean.TRUE.equals(request.getAfectaOperatividad()))
                .recursoId(recurso.getId())
                .recursoNombre(recurso.getNombre())
                .solicitanteId(usuario.getUserId())
                .solicitanteNombre(usuario.getNombre())
                .solicitanteEmail(usuario.getEmail())
                .oficina(usuario.getOficina())
                .descripcion(request.getDescripcion())
                .prioridad(request.getPrioridad())
                .estado(EstadoSolicitud.PENDIENTE)
                .build();

        SolicitudMantenimiento guardada = solicitudRepository.save(solicitud);

        // 3. Si la falla deja inoperativo el activo, actualizar recursos-service automáticamente
        if (Boolean.TRUE.equals(request.getAfectaOperatividad())) {
            recursosClientService.actualizarEstadoOperativo(recurso.getId(), false, usuario.getToken());
        }

        return guardada;
    }

    public SolicitudMantenimiento asignarTecnico(Long id, AsignarTecnicoRequest request) {
        SolicitudMantenimiento solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada con ID: " + id));

        if (solicitud.getEstado() == EstadoSolicitud.RESUELTA || solicitud.getEstado() == EstadoSolicitud.ANULADA) {
            throw new IllegalStateException("No se puede reasignar una solicitud que ya fue resuelta");
        }

        solicitud.setTecnicoAsignado(request.getTecnicoAsignado());
        solicitud.setEstado(EstadoSolicitud.EN_PROCESO);
        return solicitudRepository.save(solicitud);
    }

    public SolicitudMantenimiento resolverSolicitud(Long id, ResolverSolicitudRequest request, UsuarioAutenticado usuario) {
        SolicitudMantenimiento solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada con ID: " + id));

        if (solicitud.getEstado() != EstadoSolicitud.EN_PROCESO) {
            throw new IllegalStateException("Solo se puede resolver una solicitud en proceso");
        }

        solicitud.setObservacionesResolucion(request.getObservacionesResolucion());
        solicitud.setEstado(EstadoSolicitud.RESUELTA);
        SolicitudMantenimiento resuelta = solicitudRepository.save(solicitud);

        // Verificar si quedan otras fallas abiertas sobre el mismo recurso antes de marcarlo operativo
        boolean quedanFallasAbiertas = solicitudRepository.existsByRecursoIdAndAfectaOperatividadTrueAndEstadoIn(
                solicitud.getRecursoId(),
                List.of(EstadoSolicitud.PENDIENTE,EstadoSolicitud.EN_PROCESO)
        );

        if (Boolean.TRUE.equals(solicitud.getAfectaOperatividad()) && !quedanFallasAbiertas) {
            recursosClientService.actualizarEstadoOperativo(solicitud.getRecursoId(), true, usuario.getToken());
        }

        return resuelta;
    }
    public SolicitudMantenimiento modificar(Long id, CrearSolicitudRequest datos, UsuarioAutenticado usuario) {
        var solicitud = obtenerPorId(id, usuario);
        if (solicitud.getEstado()!=EstadoSolicitud.PENDIENTE) throw new IllegalStateException("La solicitud ya fue atendida");
        if (!solicitud.getRecursoId().equals(datos.getRecursoId()) || !java.util.Objects.equals(solicitud.getAfectaOperatividad(),datos.getAfectaOperatividad()))
            throw new IllegalArgumentException("Mantén el activo y el impacto originales");
        solicitud.setDescripcion(datos.getDescripcion()); solicitud.setPrioridad(datos.getPrioridad());
        return solicitudRepository.save(solicitud);
    }
    public void anular(Long id, UsuarioAutenticado usuario) {
        var solicitud = obtenerPorId(id,usuario);
        if (solicitud.getEstado()==EstadoSolicitud.ANULADA) return;
        if (solicitud.getEstado()!=EstadoSolicitud.PENDIENTE) throw new IllegalStateException("Solo puedes anular solicitudes pendientes");
        solicitud.setEstado(EstadoSolicitud.ANULADA);
        solicitudRepository.saveAndFlush(solicitud);
        if(Boolean.TRUE.equals(solicitud.getAfectaOperatividad()) &&
           !solicitudRepository.existsByRecursoIdAndAfectaOperatividadTrueAndEstadoIn(solicitud.getRecursoId(), List.of(EstadoSolicitud.PENDIENTE,EstadoSolicitud.EN_PROCESO)))
            recursosClientService.actualizarEstadoOperativo(solicitud.getRecursoId(),true,usuario.getToken());
    }
    public void avanzarOrden(Long id,Long ordenId,String tecnico,String estado,String observacion) {
        var solicitud = solicitudRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Folio inexistente"));
        if(solicitud.getOrdenId()!=null && !solicitud.getOrdenId().equals(ordenId)) throw new IllegalStateException("Otra OT ya vinculada");
        if ("CANCELADA".equals(estado)) {
            if(solicitud.getEstado()!=EstadoSolicitud.EN_PROCESO) return;
            solicitud.setEstado(EstadoSolicitud.PENDIENTE); solicitud.setOrdenId(null); solicitud.setTecnicoAsignado(null);
        } else if ("CERRADA".equals(estado)) {
            if(solicitud.getEstado()==EstadoSolicitud.RESUELTA && ordenId.equals(solicitud.getOrdenId())) return;
            if(solicitud.getEstado()!=EstadoSolicitud.EN_PROCESO) throw new IllegalStateException("Folio fuera de proceso");
            solicitud.setEstado(EstadoSolicitud.RESUELTA); solicitud.setObservacionesResolucion(observacion);
            solicitudRepository.saveAndFlush(solicitud);
            if(Boolean.TRUE.equals(solicitud.getAfectaOperatividad()) && !solicitudRepository.existsByRecursoIdAndAfectaOperatividadTrueAndEstadoIn(
                solicitud.getRecursoId(),List.of(EstadoSolicitud.PENDIENTE,EstadoSolicitud.EN_PROCESO)))
                recursosClientService.actualizarEstadoOperativo(solicitud.getRecursoId(),true,null);
        } else {
            if(solicitud.getEstado()!=EstadoSolicitud.PENDIENTE && solicitud.getEstado()!=EstadoSolicitud.EN_PROCESO) throw new IllegalStateException("El folio está cerrado");
            solicitud.setOrdenId(ordenId); solicitud.setTecnicoAsignado(tecnico); solicitud.setEstado(EstadoSolicitud.EN_PROCESO);
        }
        solicitudRepository.save(solicitud);
    }
}
