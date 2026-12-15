package cl.duoc.centrobotanicodalia.dao;

import cl.duoc.centrobotanicodalia.conexion.ConexionBD;
import cl.duoc.centrobotanicodalia.model.Encargado;
import cl.duoc.centrobotanicodalia.model.EstadoPlanta;
import cl.duoc.centrobotanicodalia.model.Planta;
import cl.duoc.centrobotanicodalia.model.PlantaInterior;
import cl.duoc.centrobotanicodalia.model.PlantaSuculenta;

import java.sql.*;

import java.util.ArrayList;
import java.util.List;

public class PlantaMysqlDAO implements PlantaDAO{
    private static final int PLANTA_INTERIOR = 1;
    private static final int PLANTA_SUCULENTA = 2;

    @Override
    public List<Planta> obtenerTodos() throws PersistenciaException{
        String sql = """
                SELECT p.id, p.id_tipo, p.rut_encargado, p.codigo_unico, p.nombre, p.edad_meses, p.altura_cm,
                       p.estado, p.especie, p.requiere_sombra, p.en_floracion, p.nivel_riego, p.disponible_intercambio,
                       e.nombre_completo, e.telefono, e.correo
                FROM planta p
                LEFT JOIN encargado e ON p.rut_encargado = e.rut
                ORDER BY p.id
                """;
        List<Planta> plantas = new ArrayList<>();

        try (Connection conexion = ConexionBD.getConnection();
        PreparedStatement sentencia = conexion.prepareStatement(sql);
        ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()){
                plantas.add(leerPlanta(filas));
            }
        }catch (SQLException | IllegalArgumentException e){
            throw error("Cargar las plantas", e);
        }
        return plantas;
    }

    @Override
    public void insertar(Planta planta) throws PersistenciaException{
        String sql = """
                INSERT INTO planta(id_tipo, rut_encargado, codigo_unico, nombre, edad_meses, altura_cm,
                            estado, especie, requiere_sombra, en_floracion, nivel_riego, disponible_intercambio)
                VALUES(?,?,?,?,?,?,?,?,?,?,?,?)
                """;
        try(Connection conexion = ConexionBD.getConnection()) {
            asegurarEncargado(conexion, planta.getEncargado());

            try (PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                asignarDatos(sentencia, planta);
                sentencia.executeUpdate();
                try (ResultSet claves = sentencia.getGeneratedKeys()) {
                    if (!claves.next()) {
                        throw new PersistenciaException("No se ha encontrado ninguna planta");
                    }
                    planta.setId(claves.getInt(1));
                }
            }
        }catch (SQLException e) {
            throw error("Insertar planta", e);
        }
    }

    @Override
    public void actualizar(Planta planta) throws PersistenciaException{
        String sql = """
                UPDATE planta
                SET id_tipo = ?, rut_encargado = ?, codigo_unico = ?, nombre = ?, edad_meses = ?, altura_cm = ?,
                    estado = ?, especie = ?, requiere_sombra=?, en_floracion = ?, nivel_riego = ?, disponible_intercambio=?
                WHERE id=?
                """;
        try(Connection conexion = ConexionBD.getConnection()) {
            asegurarEncargado(conexion, planta.getEncargado());

            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                asignarDatos(sentencia, planta);
                sentencia.setInt(13, planta.getId());

                if (sentencia.executeUpdate() == 0) {
                    throw new PersistenciaException("No se ha encontrado la planta");
                }
            }
        }catch (SQLException e){
            throw error ("Actualizar planta", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException{
        String sql = "DELETE FROM planta WHERE id = ?";
        try(
                Connection conexion = ConexionBD.getConnection();
                PreparedStatement sentencia = conexion.prepareStatement(sql)
        ){
            sentencia.setInt(1, id);
            if(sentencia.executeUpdate()== 0){
                throw new PersistenciaException("No se ha encontrado la planta");
            }
        }catch (SQLException e){
            throw error("Eliminar planta", e);
        }
    }

    private void asegurarEncargado(Connection conexion, Encargado encargado) throws SQLException{
        if (encargado == null || encargado.getRut() == null || encargado.getRut().isBlank()){
            return;
        }
        String sql = """
                    INSERT INTO encargado (rut, nombre_completo, telefono, correo)
                    VALUES (?, ?, ?, ?)
                    ON DUPLICATE KEY UPDATE
                        nombre_completo = VALUES(nombre_completo),
                        telefono = VALUES(telefono),
                        correo = VALUES(correo)
                """;
        try(PreparedStatement sentencia = conexion.prepareStatement(sql)){
            sentencia.setString(1, encargado.getRut().trim());
            sentencia.setString(2, encargado.getNombreCompleto());
            sentencia.setString(3, encargado.getTelefono());
            sentencia.setString(4, encargado.getCorreo());
            sentencia.executeUpdate();
        }
    }

    private PersistenciaException error(String operacion, Exception causa){
        String detalle = (causa != null && causa.getMessage() != null &&  !causa.getMessage().isBlank())
        ? causa.getMessage() : "Revisa los datos y la configuracion de MySQL.";
        return new PersistenciaException("No se pudo "+operacion+ ": "+ detalle, causa);


    }

    private Planta leerPlanta(ResultSet fila) throws SQLException {
        String codigoUnico = fila.getString("codigo_unico");
        String nombre = fila.getString("nombre");
        int edadMeses = fila.getInt("edad_meses");
        double alturaCm = fila.getDouble("altura_cm");
        EstadoPlanta estado = EstadoPlanta.valueOf(fila.getString("estado"));
        boolean disponible = fila.getBoolean("disponible_intercambio");

        Encargado encargado = null;
        String rutEncargado = fila.getString("rut_encargado");
        if (rutEncargado != null && !rutEncargado.isBlank()) {
            encargado = new Encargado(
                    rutEncargado,
                    fila.getString("nombre_completo"),
                    fila.getString("telefono"),
                    fila.getString("correo")
            );
        }

        Planta planta = switch (fila.getInt("id_tipo")) {
            case PLANTA_INTERIOR -> new PlantaInterior(
                    codigoUnico, nombre, edadMeses, alturaCm, estado, encargado,
                    fila.getString("especie"), fila.getBoolean("requiere_sombra"), disponible);
            case PLANTA_SUCULENTA -> new PlantaSuculenta(
                    codigoUnico, nombre, edadMeses, alturaCm, estado, encargado,
                    fila.getBoolean("en_floracion"), fila.getString("nivel_riego"), disponible);
            default -> throw new SQLException("Tipo de planta fuera del catálogo esperado.");
        };
        planta.setId(fila.getInt("id"));
        return planta;
    }

    private void asignarDatos(PreparedStatement sentencia, Planta planta) throws SQLException{
        String rutEncargado = planta.getEncargado() != null ? planta.getEncargado().getRut() : null;
        if(rutEncargado != null && !rutEncargado.isBlank()){
            sentencia.setString(2, rutEncargado.trim());
        }else{
            sentencia.setNull(2, Types.VARCHAR);
        }

        sentencia.setString(3, planta.getCodigoUnico());
        sentencia.setString(4, planta.getNombre());
        sentencia.setInt(5, planta.getEdadMeses());
        sentencia.setDouble(6, planta.getAlturaCm());
        sentencia.setString(7, planta.getEstado().name());
        if(planta instanceof PlantaInterior interior){
            sentencia.setInt(1, PLANTA_INTERIOR);
            sentencia.setString(8, interior.getEspecie());
            sentencia.setBoolean(9, interior.isRequiereSombra());
            sentencia.setNull(10, Types.BOOLEAN);
            sentencia.setNull(11, Types.VARCHAR);
            sentencia.setBoolean(12, interior.estaDisponibleParaIntercambio());

        }else if(planta instanceof PlantaSuculenta suculenta){
            sentencia.setInt(1, PLANTA_SUCULENTA);
            sentencia.setNull(8,Types.VARCHAR);
            sentencia.setNull(9, Types.BOOLEAN);
            sentencia.setBoolean(10, suculenta.isEnFloracion());
            sentencia.setString(11, suculenta.getNivelRiego());
            sentencia.setBoolean(12, suculenta.estaDisponibleParaIntercambio());
        }else{
            throw new SQLException("Tipo de planta fuera del catálogo esperado");
        }
    }
}
