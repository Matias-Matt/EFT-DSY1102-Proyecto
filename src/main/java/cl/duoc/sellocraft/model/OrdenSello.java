package cl.duoc.sellocraft.model;

import java.util.List;

public abstract class OrdenSello implements Resumible {

    public static final List<String> ESTADOS_VALIDOS = List.of("Pendiente", "En proceso", "Finalizada");

    private int idOrden;
    private String codigo;
    private String descripcion;
    private int cantidadUnidades;
    private String estado;
    private Comprador comprador;

    protected OrdenSello(int idOrden, String codigo, String descripcion, int cantidadUnidades, String estado, Comprador comprador)
            throws ValidacionException {
        this.idOrden = idOrden;
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadUnidades(cantidadUnidades);
        setEstado(estado);
        setComprador(comprador);
    }

    public abstract int calcularValor();

    public abstract String getTipoSello();

    public int getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws ValidacionException {
        if (codigo == null || !codigo.trim().matches("^SEL-[0-9]{4}$")) {
            throw new ValidacionException("El código de la orden debe tener el formato SEL-0001.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) throws ValidacionException {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new ValidacionException("La descripción de la orden no puede estar vacía.");
        }
        if (descripcion.trim().length() > 255) {
            throw new ValidacionException("La descripción no puede superar los 255 caracteres.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadUnidades() {
        return cantidadUnidades;
    }

    public void setCantidadUnidades(int cantidadUnidades) throws ValidacionException {
        if (cantidadUnidades < 1 || cantidadUnidades > 100) {
            throw new ValidacionException("La cantidad de unidades debe estar entre 1 y 100.");
        }
        this.cantidadUnidades = cantidadUnidades;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) throws ValidacionException {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado.trim())) {
            throw new ValidacionException("Estado inválido. Valores permitidos: Pendiente, En proceso, Finalizada.");
        }
        this.estado = estado.trim();
    }

    public Comprador getComprador() {
        return comprador;
    }

    public void setComprador(Comprador comprador) throws ValidacionException {
        if (comprador == null) {
            throw new ValidacionException("Debe asociar un comprador válido a la orden.");
        }
        this.comprador = comprador;
    }
    public boolean coincideCon(String texto, String estado) {
        String textoEncontrar = texto == null ? "" : texto.trim().toLowerCase();
        boolean porTexto = textoEncontrar.isEmpty()
                || codigo.toLowerCase().contains(textoEncontrar)
                || comprador.getNombre().toLowerCase().contains(textoEncontrar);
        boolean porEstado = estado == null || "Todos".equals(estado) || estado.equalsIgnoreCase(this.estado);
        return porTexto && porEstado;
    }
}