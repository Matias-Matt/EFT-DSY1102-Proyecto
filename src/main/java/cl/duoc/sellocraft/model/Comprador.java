package cl.duoc.sellocraft.model;

public class Comprador {
    private int idComprador;
    private String codigo;
    private String nombre;
    private String correo;

    public Comprador() {
    }

    public Comprador(int idComprador, String codigo, String nombre, String correo) throws ValidacionException {
        this.idComprador = idComprador;
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public Comprador(String codigo, String nombre, String correo) throws ValidacionException {
        this(0, codigo, nombre, correo);
    }

    public int getIdComprador() {
        return idComprador;
    }

    public void setIdComprador(int idComprador) {
        this.idComprador = idComprador;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws ValidacionException {
        if (codigo == null || !codigo.trim().matches("^ENT-[0-9]{4}$")) {
            throw new ValidacionException("El código del comprador debe tener el formato ENT-0001.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException("El nombre del comprador no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) throws ValidacionException {
        if (correo == null || !correo.trim().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new ValidacionException("El correo electrónico del comprador no tiene un formato válido.");
        }
        this.correo = correo.trim().toLowerCase();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}