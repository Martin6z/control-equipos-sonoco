package com.sonoco.control_equipos.service;

import com.sonoco.control_equipos.model.Equipo;
import com.sonoco.control_equipos.model.EquipoExterno;
import org.springframework.stereotype.Service;

/**
 * Genera y conserva el identificador interno de cada elemento.
 *
 * El ID de la entidad es la fuente de unicidad y el código se construye
 * después de guardar el registro.
 */
@Service
public class CodigoInternoService {

    public void asegurarCodigo(Equipo equipo) {
        if (equipo == null || equipo.getId() == null) {
            return;
        }

        if (equipo.getCodigoInterno() == null
                || equipo.getCodigoInterno().isBlank()) {

            equipo.setCodigoInterno(
                    String.format("EQ-%06d", equipo.getId())
            );
        }
    }

    public void asegurarCodigoExterno(EquipoExterno equipo) {
        if (equipo == null || equipo.getId() == null) {
            return;
        }

        if (equipo.getCodigoInterno() == null
                || equipo.getCodigoInterno().isBlank()) {

            equipo.setCodigoInterno(
                    String.format("EXT-%06d", equipo.getId())
            );
        }
    }
}
