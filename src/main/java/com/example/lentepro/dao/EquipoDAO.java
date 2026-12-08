package com.example.lentepro.dao;

import com.example.lentepro.bbdd.PersistenciaException;
import com.example.lentepro.model.EquipoAudiovisual;

import java.util.List;

/** Contrato de acceso a datos: QUÉ se puede hacer con los equipos (no CÓMO). */
public interface EquipoDAO {

    /** @return todos los equipos, cada uno como Camara, Iluminacion o Audio, con su id, estado y cliente. */
    List<EquipoAudiovisual> obtenerTodos() throws PersistenciaException;

    void insertar(EquipoAudiovisual equipo) throws PersistenciaException;

    /** Regla R1: no modifica un equipo que ya está Cerrado. */
    void actualizar(EquipoAudiovisual equipo) throws PersistenciaException;

    /** Regla R1: no elimina un equipo que ya está Cerrado. */
    void eliminar(int id) throws PersistenciaException;
}