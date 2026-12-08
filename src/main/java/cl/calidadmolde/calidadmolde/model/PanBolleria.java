package cl.calidadmolde.calidadmolde.model;

public class PanBolleria extends LoteDePan
{
    private String formato;
    private boolean conSesamo;

    public PanBolleria() {
        super();
    }

    public PanBolleria(String id, int cantidadUnidades, int precioUnitario, boolean contieneLactosa,
                       String estadoLote, Proveedor proveedor, String formato, boolean conSesamo) {
        super(id, "PanBolleria", cantidadUnidades, precioUnitario, contieneLactosa, estadoLote, proveedor);
        this.formato = formato;
        this.conSesamo = conSesamo;
    }

    @Override
    public String obtenerDetalleEspecifico() {
        return "Formato: " + formato + " | Sésamo: " + (conSesamo ? "Sí" : "No");
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) {
        this.formato = formato;
    }

    public boolean isConSesamo() {
        return conSesamo;
    }

    public void setConSesamo(boolean conSesamo) {
        this.conSesamo = conSesamo;
    }
}