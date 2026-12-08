package cl.duoc.sellocraft.model;

public class SelloManual extends OrdenSello {

    private int caracteres;
    private String material; // "goma" o "polímero"

    public SelloManual(int idOrden, String codigo, String descripcion, int cantidadUnidades, String estado,
                       Comprador comprador, int caracteres, String material) throws ValidacionException {
        super(idOrden, codigo, descripcion, cantidadUnidades, estado, comprador);
        setCaracteres(caracteres);
        setMaterial(material);
    }

    public SelloManual(String codigo, String descripcion, int cantidadUnidades, String estado,
                       Comprador comprador, int caracteres, String material) throws ValidacionException {
        this(0, codigo, descripcion, cantidadUnidades, estado, comprador, caracteres, material);
    }

    public int getCaracteres() {
        return caracteres;
    }

    public void setCaracteres(int caracteres) throws ValidacionException {
        if (caracteres < 1 || caracteres > 500) {
            throw new ValidacionException("La cantidad de caracteres debe estar entre 1 y 500.");
        }
        this.caracteres = caracteres;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) throws ValidacionException {
        if (material == null) {
            throw new ValidacionException("El material es obligatorio.");
        }
        String mat = material.trim().toLowerCase();
        if (!mat.equals("goma") && !mat.equals("polímero")) {
            throw new ValidacionException("Material inválido. Debe ser 'goma' o 'polímero'.");
        }
        this.material = mat;
    }
    @Override
    public int calcularValor() {
        int costoUnitario = 1000 + (caracteres * 20);
        if ("polímero".equals(material)) {
            costoUnitario += 300;
        }
        return costoUnitario * getCantidadUnidades();
    }

    @Override
    public String getTipoSello() {
        return "MANUAL";
    }

    @Override
    public String obtenerResumen() {
        return String.format("[%s] Sello Manual (%s, %d caract.) x%d unid. - Comprador: %s | Estado: %s | Total: $%,d",
                getCodigo(), material, caracteres, getCantidadUnidades(),
                getComprador().getNombre(), getEstado(), calcularValor());
    }
}