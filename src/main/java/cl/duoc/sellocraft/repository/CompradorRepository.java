package cl.duoc.sellocraft.repository;

import cl.duoc.sellocraft.dao.CompradorDAO;
import cl.duoc.sellocraft.dao.CompradorMYSQLDAO;
import cl.duoc.sellocraft.dao.PersistenciaException;
import cl.duoc.sellocraft.model.Comprador;
import cl.duoc.sellocraft.model.ValidacionException;

import java.util.List;

public class CompradorRepository {

    private final CompradorDAO compradorDAO;

    public CompradorRepository() {
        this.compradorDAO = new CompradorMYSQLDAO();
    }

    public List<Comprador> obtenerTodos() throws PersistenciaException {
        return compradorDAO.obtenerTodos();
    }

    public Comprador buscarPorCodigo(String codigo) throws PersistenciaException {
        return compradorDAO.buscarPorCodigo(codigo);
    }

    public void guardar(Comprador comprador) throws PersistenciaException, ValidacionException {
        if (comprador == null || comprador.getNombre() == null || comprador.getNombre().isBlank()) {
            throw new ValidacionException("El nombre del comprador es obligatorio.");
        }
        compradorDAO.insertar(comprador);
    }
}