package cl.calidadmolde.calidadmolde.model;

public class PanMolde extends LoteDePan {
    private String tipoHarina;
    private boolean masaMadre;

    public PanMolde() {
        super();
    }

    public PanMolde(String id, int cantidadUnidades, int precioUnitario, boolean contieneLactosa,
                    String estadoLote, Proveedor proveedor, String tipoHarina, boolean masaMadre) {
        super(id, "PanMolde", cantidadUnidades, precioUnitario, contieneLactosa, estadoLote, proveedor);
        this.tipoHarina = tipoHarina;
        this.masaMadre = masaMadre;
    }

    @Override
    public String obtenerDetalleEspecifico() {
        return "Harina: " + tipoHarina + " | Masa madre: " + (masaMadre ? "Sí" : "No");
    }

    public String getTipoHarina() {
        return tipoHarina;
    }

    public void setTipoHarina(String tipoHarina) {
        this.tipoHarina = tipoHarina;
    }

    public boolean isMasaMadre() {
        return masaMadre;
    }

    public void setMasaMadre(boolean masaMadre) {
        this.masaMadre = masaMadre;
    }
}