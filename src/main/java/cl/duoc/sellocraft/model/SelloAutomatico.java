package cl.duoc.sellocraft.model;

public class SelloAutomatico extends OrdenSello {

    private String tamano; // "pequeño" o "grande"
    private String tinta;  // "negra" o "color"

    public SelloAutomatico(int idOrden, String codigo, String descripcion, int cantidadUnidades, String estado,
                           Comprador comprador, String tamano, String tinta) throws ValidacionException {
        super(idOrden, codigo, descripcion, cantidadUnidades, estado, comprador);
        setTamano(tamano);
        setTinta(tinta);
    }

    public SelloAutomatico(String codigo, String descripcion, int cantidadUnidades, String estado,
                           Comprador comprador, String tamano, String tinta) throws ValidacionException {
        this(0, codigo, descripcion, cantidadUnidades, estado, comprador, tamano, tinta);
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) throws ValidacionException {
        if (tamano == null) {
            throw new ValidacionException("El tamaño es obligatorio.");
        }
        String tam = tamano.trim().toLowerCase();
        if (tam.equals("pequeño") || tam.equals("grande")) {
            this.tamano = tam;
        } else {
            throw new ValidacionException("Tamaño inválido. Debe ser 'pequeño' o 'grande'.");
        }
    }

    public String getTinta() {
        return tinta;
    }

    public void setTinta(String tinta) throws ValidacionException {
        if (tinta == null) {
            throw new ValidacionException("El tipo de tinta es obligatorio.");
        }
        String tin = tinta.trim().toLowerCase();
        if (!tin.equals("negra") && !tin.equals("color")) {
            throw new ValidacionException("Tinta inválida. Debe ser 'negra' o 'color'.");
        }
        this.tinta = tin;
    }

    @Override
    public int calcularValor() {
        int tarifa = 2000;              // pequeño
        if ("grande".equals(tamano)) {
            tarifa = 3500;
        }
        int recargo = 0;                // negra
        if ("color".equals(tinta)) {
            recargo = 500;
        }
        return getCantidadUnidades() * (tarifa + recargo);
    }

    @Override
    public String getTipoSello() {
        return "AUTOMATICO";
    }

    @Override
    public String obtenerResumen() {
        return "Orden " + getCodigo() + " - Sello Automático (" + tamano + ", tinta " + tinta + ")"
                + " | Cantidad: " + getCantidadUnidades()
                + " | Comprador: " + getComprador().getNombre()
                + " | Estado: " + getEstado()
                + " | Total: $" + calcularValor();
    }
}