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
        this(new CompradorMYSQLDAO());
    }

    public CompradorRepository(CompradorDAO compradorDAO) {
        this.compradorDAO = compradorDAO;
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
        if (buscarPorCodigo(comprador.getCodigo()) != null) {
            throw new ValidacionException("Ya existe un comprador registrado con el código " + comprador.getCodigo() + ".");
        }
        compradorDAO.insertar(comprador);
    }
}