package com.example.lentepro.dao;

import com.example.lentepro.bbdd.PersistenciaException;
import com.example.lentepro.model.EquipoAudiovisual;

import java.util.List;

public interface EquipoDAO {

    List<EquipoAudiovisual> obtenerTodos() throws PersistenciaException;

    void insertar(EquipoAudiovisual equipo) throws PersistenciaException;

    void actualizar(EquipoAudiovisual equipo) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}