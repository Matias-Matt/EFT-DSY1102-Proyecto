package cl.duoc.sellocraft.repository;

import cl.duoc.sellocraft.dao.OrdenSelloDAO;
import cl.duoc.sellocraft.dao.OrdenSelloMYSQLDAO;
import cl.duoc.sellocraft.dao.PersistenciaException;
import cl.duoc.sellocraft.model.OrdenSello;
import cl.duoc.sellocraft.model.SelloManual;
import cl.duoc.sellocraft.model.ValidacionException;

import java.util.ArrayList;
import java.util.List;

public class OrdenSelloRepository {

    public static final int MAX_ACTIVAS_MANUAL = 10;
    public static final int MAX_ACTIVAS_AUTOMATICO = 8;

    private final OrdenSelloDAO ordenSelloDAO;

    public OrdenSelloRepository() {
        this.ordenSelloDAO = new OrdenSelloMYSQLDAO();
    }

    public List<OrdenSello> obtenerTodo() throws PersistenciaException {
        return ordenSelloDAO.obtenerTodo();
    }

    public List<OrdenSello> filtrarPorEstado(String estado) throws PersistenciaException {
        if (estado == null || estado.equalsIgnoreCase("Todos")) {
            return obtenerTodo();
        }
        List<OrdenSello> filtradas = new ArrayList<>();
        for (OrdenSello orden : obtenerTodo()) {
            if (estado.equalsIgnoreCase(orden.getEstado())) {
                filtradas.add(orden);
            }
        }
        return filtradas;
    }

    public OrdenSello buscarPorCodigo(String codigo) throws PersistenciaException {
        return ordenSelloDAO.buscarPorCodigo(codigo);
    }

    public int contarActivasPorTipo(String tipoSello) throws PersistenciaException {
        return ordenSelloDAO.contarActivasPorTipo(tipoSello);
    }

    public void guardar(OrdenSello orden) throws PersistenciaException, ValidacionException {
        if (orden == null) {
            throw new ValidacionException("Error, no se puede guardar. La orden no puede ser nula.");
        }
        validarFormatoCodigo(orden.getCodigo());
        if (buscarPorCodigo(orden.getCodigo()) != null) {
            throw new ValidacionException("Ya existe una orden con el código " + orden.getCodigo() + ".");
        }
        validarCupoR3(orden);
        ordenSelloDAO.insertar(orden);
    }

    public void actualizar(OrdenSello orden, boolean pasaDeFinalizadaAActiva) throws PersistenciaException, ValidacionException {
        if (orden == null) {
            throw new ValidacionException("Error, no se puede actualizar.La orden no puede ser nula.");
        }
        validarFormatoCodigo(orden.getCodigo());
        if (pasaDeFinalizadaAActiva) {
            validarCupoR3(orden);
        }
        ordenSelloDAO.actualizar(orden);
    }

    public void eliminar(int idOrden) throws PersistenciaException {
        ordenSelloDAO.eliminar(idOrden);
    }

    private void validarFormatoCodigo(String codigo) throws ValidacionException {
        if (codigo == null || !codigo.matches("^SEL-\\d{4}$")) {
            throw new ValidacionException("El codigo no cumple con el formato (SEL-XXXX).");
        }
    }

    private void validarCupoR3(OrdenSello orden) throws PersistenciaException, ValidacionException {
        if ("Finalizada".equalsIgnoreCase(orden.getEstado())) {
            return;
        }
        boolean esManual = (orden instanceof SelloManual);
        String tipo = esManual ? "MANUAL" : "AUTOMATICO";
        int activasActuales = contarActivasPorTipo(tipo);

        if (esManual && activasActuales >= MAX_ACTIVAS_MANUAL) {
            throw new ValidacionException("Cupo R3 alcanzado: máximo " + MAX_ACTIVAS_MANUAL + " órdenes MANUALES activas.");
        }
        if (!esManual && activasActuales >= MAX_ACTIVAS_AUTOMATICO) {
            throw new ValidacionException("Cupo R3 alcanzado: máximo " + MAX_ACTIVAS_AUTOMATICO + " órdenes AUTOMÁTICAS activas.");
        }
    }
}