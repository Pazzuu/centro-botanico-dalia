package cl.duoc.centrobotanicodalia.dao;

import cl.duoc.centrobotanicodalia.model.Planta;
import java.util.List;

public interface PlantaDAO {

    List<Planta> obtenerTodos() throws PersistenciaException;

    void insertar(Planta planta) throws PersistenciaException;
    void actualizar(Planta planta) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}