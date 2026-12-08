package com.example.lentepro.dao;

import com.example.lentepro.bbdd.ConexionBD;
import com.example.lentepro.bbdd.ErroresBD;
import com.example.lentepro.bbdd.PersistenciaException;
import com.example.lentepro.model.Audio;
import com.example.lentepro.model.Camara;
import com.example.lentepro.model.CategoriaCliente;
import com.example.lentepro.model.Cliente;
import com.example.lentepro.model.Conectividad;
import com.example.lentepro.model.EquipoAudiovisual;
import com.example.lentepro.model.EstadoArriendo;
import com.example.lentepro.model.Iluminacion;
import com.example.lentepro.model.ResolucionCamara;
import com.example.lentepro.model.TemperaturaColor;
import com.example.lentepro.model.TipoMicrofono;
import com.example.lentepro.model.TipoSensor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class EquipoDAOImpl implements EquipoDAO {

    // Valores de la tabla tipo_equipo (datos iniciales del script)
    private static final int TIPO_CAMARA = 1;
    private static final int TIPO_ILUMINACION = 2;
    private static final int TIPO_AUDIO = 3;

    private static final String MENSAJE_CERRADO_BD =
            "El equipo está Cerrado (o ya no existe): un registro Cerrado no puede modificarse ni eliminarse.";

    @Override
    public List<EquipoAudiovisual> obtenerTodos() throws PersistenciaException {
        List<EquipoAudiovisual> equipos = new ArrayList<>();

        String sql = "SELECT e.id, e.codigo, e.id_tipo, e.id_estado, e.marca, e.modelo, e.dias_arriendo, " +
                "e.valor_comercial, e.resolucion, e.sensor, e.potencia_watts, e.temperatura_color, " +
                "e.tipo_microfono, e.conectividad, " +
                "c.id AS id_cliente, c.rut, c.nombre_razon_social, c.telefono, c.id_categoria " +
                "FROM equipo e " +
                "INNER JOIN cliente c ON c.id = e.id_cliente " +
                "ORDER BY e.id";

        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql);
                ResultSet resultSet = preparedStatement.executeQuery()
        ) {
            while (resultSet.next()) {
                Cliente cliente = new Cliente(
                        resultSet.getString("rut"),
                        resultSet.getString("nombre_razon_social"),
                        resultSet.getString("telefono"),
                        CategoriaCliente.desdeId(resultSet.getInt("id_categoria"))
                );
                cliente.setId(resultSet.getInt("id_cliente"));

                String codigo = resultSet.getString("codigo");
                String marca = resultSet.getString("marca");
                String modelo = resultSet.getString("modelo");
                int dias = resultSet.getInt("dias_arriendo");
                int valor = resultSet.getInt("valor_comercial");

                EquipoAudiovisual equipo;
                // Según id_tipo se crea el objeto de la clase que corresponde (herencia)
                switch (resultSet.getInt("id_tipo")) {
                    case TIPO_CAMARA -> equipo = new Camara(codigo, cliente, marca, modelo, dias, valor,
                            ResolucionCamara.valueOf(resultSet.getString("resolucion")),
                            TipoSensor.valueOf(resultSet.getString("sensor")));
                    case TIPO_ILUMINACION -> equipo = new Iluminacion(codigo, cliente, marca, modelo, dias, valor,
                            resultSet.getInt("potencia_watts"),
                            TemperaturaColor.valueOf(resultSet.getString("temperatura_color")));
                    case TIPO_AUDIO -> equipo = new Audio(codigo, cliente, marca, modelo, dias, valor,
                            TipoMicrofono.valueOf(resultSet.getString("tipo_microfono")),
                            Conectividad.valueOf(resultSet.getString("conectividad")));
                    default -> throw new PersistenciaException(
                            "El equipo " + codigo + " tiene un tipo desconocido en la base de datos.");
                }
                equipo.setId(resultSet.getInt("id"));
                equipo.setEstado(EstadoArriendo.desdeId(resultSet.getInt("id_estado")));
                equipos.add(equipo);
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "listar los equipos", null);
        }
        return equipos;
    }

    @Override
    public void insertar(EquipoAudiovisual equipo) throws PersistenciaException {
        String sql = "INSERT INTO equipo (id_cliente, id_tipo, id_estado, codigo, marca, modelo, dias_arriendo, " +
                "valor_comercial, resolucion, sensor, potencia_watts, temperatura_color, tipo_microfono, " +
                "conectividad) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, equipo.getCliente().getId());
            preparedStatement.setInt(2, obtenerIdTipo(equipo));
            preparedStatement.setInt(3, equipo.getEstado().getId());
            preparedStatement.setString(4, equipo.getCodigoInventario());
            preparedStatement.setString(5, equipo.getMarca());
            preparedStatement.setString(6, equipo.getModelo());
            preparedStatement.setInt(7, equipo.getDiasArriendo());
            preparedStatement.setInt(8, equipo.getValorComercial());
            asignarDatosDelTipo(preparedStatement, equipo, 9); // parámetros 9 al 14
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "registrar el equipo",
                    "Ya existe un equipo con el código de inventario " + equipo.getCodigoInventario() + ".");
        }
    }

    @Override
    public void actualizar(EquipoAudiovisual equipo) throws PersistenciaException {
        // R1: "AND id_estado <> ?" impide modificar un registro que ya está Cerrado
        String sql = "UPDATE equipo SET id_estado = ?, marca = ?, modelo = ?, dias_arriendo = ?, " +
                "valor_comercial = ?, resolucion = ?, sensor = ?, potencia_watts = ?, " +
                "temperatura_color = ?, tipo_microfono = ?, conectividad = ? " +
                "WHERE id = ? AND id_estado <> ?";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, equipo.getEstado().getId());
            preparedStatement.setString(2, equipo.getMarca());
            preparedStatement.setString(3, equipo.getModelo());
            preparedStatement.setInt(4, equipo.getDiasArriendo());
            preparedStatement.setInt(5, equipo.getValorComercial());
            asignarDatosDelTipo(preparedStatement, equipo, 6); // parámetros 6 al 11
            preparedStatement.setInt(12, equipo.getId());
            preparedStatement.setInt(13, EstadoArriendo.CERRADO.getId());
            if (preparedStatement.executeUpdate() == 0) {
                throw new PersistenciaException(MENSAJE_CERRADO_BD);
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "actualizar el equipo", null);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        // R1: un equipo Cerrado no se elimina
        String sql = "DELETE FROM equipo WHERE id = ? AND id_estado <> ?";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, id);
            preparedStatement.setInt(2, EstadoArriendo.CERRADO.getId());
            if (preparedStatement.executeUpdate() == 0) {
                throw new PersistenciaException(MENSAJE_CERRADO_BD);
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "eliminar el equipo", null);
        }
    }

    // Apoyo: asigna 6 parámetros seguidos (resolución, sensor, potencia, temperatura, micrófono, conectividad).
    // Lo que no corresponde al tipo del equipo queda en NULL.
    private void asignarDatosDelTipo(PreparedStatement ps, EquipoAudiovisual equipo, int inicio) throws SQLException {
        ps.setNull(inicio, Types.VARCHAR);
        ps.setNull(inicio + 1, Types.VARCHAR);
        ps.setNull(inicio + 2, Types.INTEGER);
        ps.setNull(inicio + 3, Types.VARCHAR);
        ps.setNull(inicio + 4, Types.VARCHAR);
        ps.setNull(inicio + 5, Types.VARCHAR);

        if (equipo instanceof Camara camara) {
            ps.setString(inicio, camara.getResolucion().name());
            ps.setString(inicio + 1, camara.getSensor().name());
        } else if (equipo instanceof Iluminacion iluminacion) {
            ps.setInt(inicio + 2, iluminacion.getPotenciaWatts());
            ps.setString(inicio + 3, iluminacion.getTemperaturaColor().name());
        } else if (equipo instanceof Audio audio) {
            ps.setString(inicio + 4, audio.getTipoMicrofono().name());
            ps.setString(inicio + 5, audio.getConectividad().name());
        }
    }

    // Apoyo: traduce el tipo del objeto al id_tipo de la tabla tipo_equipo
    private int obtenerIdTipo(EquipoAudiovisual equipo) {
        if (equipo instanceof Camara) {
            return TIPO_CAMARA;
        }
        if (equipo instanceof Iluminacion) {
            return TIPO_ILUMINACION;
        }
        return TIPO_AUDIO;
    }
}
