package cl.duoc.sellocraft.dao;

import cl.duoc.sellocraft.model.OrdenSello;

import java.util.List;

public interface OrdenSelloDAO {

    List<OrdenSello> obtenerTodo() throws PersistenciaException;

    OrdenSello buscarPorCodigo(String codigo) throws PersistenciaException;

    void insertar(OrdenSello orden) throws PersistenciaException;

    void actualizar(OrdenSello orden) throws  PersistenciaException;

    void eliminar(int idOrden) throws PersistenciaException;

    int contarActivasPorTipo(String tipoSello) throws PersistenciaException;
}
