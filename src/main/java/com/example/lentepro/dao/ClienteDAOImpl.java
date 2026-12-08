package com.example.lentepro.dao;

import com.example.lentepro.bbdd.ConexionBD;
import com.example.lentepro.bbdd.ErroresBD;
import com.example.lentepro.bbdd.PersistenciaException;
import com.example.lentepro.model.CategoriaCliente;
import com.example.lentepro.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();

        String sql = "SELECT id, rut, nombre_razon_social, telefono, id_categoria " +
                "FROM cliente " +
                "ORDER BY id";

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
                cliente.setId(resultSet.getInt("id"));
                clientes.add(cliente);
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "listar los clientes", null);
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (rut, nombre_razon_social, telefono, id_categoria) " +
                "VALUES (?, ?, ?, ?)";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, cliente.getRut());
            preparedStatement.setString(2, cliente.getNombreRazonSocial());
            preparedStatement.setString(3, cliente.getTelefono());
            preparedStatement.setInt(4, cliente.getCategoria().getId());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "registrar el cliente",
                    "Ya existe un cliente con el RUT " + cliente.getRut() + ".");
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        String sql = "UPDATE cliente SET rut = ?, nombre_razon_social = ?, telefono = ?, id_categoria = ? " +
                "WHERE id = ?";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, cliente.getRut());
            preparedStatement.setString(2, cliente.getNombreRazonSocial());
            preparedStatement.setString(3, cliente.getTelefono());
            preparedStatement.setInt(4, cliente.getCategoria().getId());
            preparedStatement.setInt(5, cliente.getId());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "actualizar el cliente",
                    "Ya existe un cliente con el RUT " + cliente.getRut() + ".");
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE id = ?";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            // Si el cliente tiene equipos arrendados, la clave foránea lo impide (ErroresBD lo explica)
            throw ErroresBD.traducir(e, "eliminar el cliente (primero elimine sus arriendos)", null);
        }
    }
}
