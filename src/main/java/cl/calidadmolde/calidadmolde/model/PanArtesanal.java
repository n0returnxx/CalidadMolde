package cl.calidadmolde.calidadmolde.model;

public class PanArtesanal extends LoteDePan
{
    private int gramajePieza;
    private String tipoCorteza;

    public PanArtesanal() {
        super();
    }

    public PanArtesanal(String id, int cantidadUnidades, int precioUnitario, boolean contieneLactosa,
                        String estadoLote, Proveedor proveedor, int gramajePieza, String tipoCorteza) {
        super(id, "PanArtesanal", cantidadUnidades, precioUnitario, contieneLactosa, estadoLote, proveedor);
        this.gramajePieza = gramajePieza;
        this.tipoCorteza = tipoCorteza;
    }

    @Override
    public String obtenerDetalleEspecifico() {
        return "Gramaje: " + gramajePieza + "g | Corteza: " + tipoCorteza;
    }

    public int getGramajePieza() {
        return gramajePieza;
    }

    public void setGramajePieza(int gramajePieza) {
        this.gramajePieza = gramajePieza;
    }

    public String getTipoCorteza() {
        return tipoCorteza;
    }

    public void setTipoCorteza(String tipoCorteza) {
        this.tipoCorteza = tipoCorteza;
    }
}