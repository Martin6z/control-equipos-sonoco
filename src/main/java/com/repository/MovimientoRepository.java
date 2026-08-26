package com.sonoco.control_equipos.repository;

import com.sonoco.control_equipos.model.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    List<Movimiento> findByEquipoIdOrderByFechaHoraDesc(Long equipoId);
    List<Movimiento> findByEquipoExternoIdOrderByFechaHoraDesc(Long equipoExternoId);
    List<Movimiento> findBySerialOrderByFechaHoraDesc(String serial);
    List<Movimiento> findByNombrePersonaExternaContainingIgnoreCaseOrderByFechaHoraDesc(String nombrePersonaExterna);
    List<Movimiento> findByNombrePersonaExternaIgnoreCaseOrderByFechaHoraDesc(String nombrePersonaExterna);
}
