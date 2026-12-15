package cl.duoc.centrobotanicodalia.repository;

import cl.duoc.centrobotanicodalia.dao.PersistenciaException;
import cl.duoc.centrobotanicodalia.dao.PlantaDAO;
import cl.duoc.centrobotanicodalia.model.Planta;
import cl.duoc.centrobotanicodalia.model.PlantaInterior;
import cl.duoc.centrobotanicodalia.model.PlantaSuculenta;

import java.util.List;

public class PlantaRepository {

    private static final int MAX_POR_ENCARGADO = 5;
    private static final int MAX_INTERIOR = 50;
    private static final int MAX_SUCULENTA = 80;

    private final PlantaDAO plantaDAO;

    public PlantaRepository(PlantaDAO plantaDAO) {
        if (plantaDAO == null) {
            throw new IllegalArgumentException("El DAO de plantas no puede ser nulo.");
        }
        this.plantaDAO = plantaDAO;
    }

    public List<Planta> listarPlantas() throws PersistenciaException {
        return plantaDAO.obtenerTodos();
    }

    public void registrarPlanta(Planta nueva) throws PersistenciaException {
        validarReglasNegocio(nueva, false);
        plantaDAO.insertar(nueva);
    }

    public void actualizarPlanta(Planta editada) throws PersistenciaException {
        validarReglasNegocio(editada, true);
        plantaDAO.actualizar(editada);
    }

    public void eliminarPlanta(int id) throws PersistenciaException {
        plantaDAO.eliminar(id);
    }

    private void validarReglasNegocio(Planta planta, boolean esEdicion) throws PersistenciaException {
        List<Planta> existentes = plantaDAO.obtenerTodos();

        // 1. Validar código único no duplicado
        for (Planta p : existentes) {
            if (esEdicion && p.getId() == planta.getId()) {
                continue;
            }
            if (p.getCodigoUnico().equalsIgnoreCase(planta.getCodigoUnico())) {
                throw new IllegalArgumentException("Ya existe una planta registrada con el código: " + planta.getCodigoUnico());
            }
        }

        // 2. Validar capacidad máxima por tipo (50 Interior / 80 Suculenta)
        if (!esEdicion) {
            long totalInterior = existentes.stream().filter(p -> p instanceof PlantaInterior).count();
            long totalSuculenta = existentes.stream().filter(p -> p instanceof PlantaSuculenta).count();

            if (planta instanceof PlantaInterior && totalInterior >= MAX_INTERIOR) {
                throw new IllegalArgumentException("Capacidad máxima alcanzada: máximo 50 plantas de interior.");
            }
            if (planta instanceof PlantaSuculenta && totalSuculenta >= MAX_SUCULENTA) {
                throw new IllegalArgumentException("Capacidad máxima alcanzada: máximo 80 plantas suculentas.");
            }
        }

        // 3. Validar máximo 5 plantas por Encargado
        if (planta.getEncargado() != null && planta.getEncargado().getRut() != null) {
            String rutBuscado = planta.getEncargado().getRut().trim();
            long plantasDelEncargado = existentes.stream()
                    .filter(p -> !esEdicion || p.getId() != planta.getId())
                    .filter(p -> p.getEncargado() != null && p.getEncargado().getRut() != null)
                    .filter(p -> p.getEncargado().getRut().trim().equalsIgnoreCase(rutBuscado))
                    .count();

            if (plantasDelEncargado >= MAX_POR_ENCARGADO) {
                throw new IllegalArgumentException("El encargado con RUT " + rutBuscado + " ya tiene el máximo de 5 plantas registradas.");
            }
        }
    }
}