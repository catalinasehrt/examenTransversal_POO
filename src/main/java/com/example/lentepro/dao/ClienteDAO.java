package com.example.lentepro.dao;

import com.example.lentepro.bbdd.PersistenciaException;
import com.example.lentepro.model.Cliente;

import java.util.List;

/** Contrato de acceso a datos: QUÉ se puede hacer con los clientes (no CÓMO). */
public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;

    void actualizar(Cliente cliente) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
