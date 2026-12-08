package cl.duoc.sellocraft.dao;

import cl.duoc.sellocraft.model.Comprador;

import java.util.List;

public interface CompradorDAO {

    List<Comprador> obtenerTodos() throws PersistenciaException;

    Comprador buscarPorCodigo(String codigo) throws PersistenciaException;

    void insertar(Comprador comprador) throws PersistenciaException;
}
