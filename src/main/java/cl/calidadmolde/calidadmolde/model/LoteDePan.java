package cl.calidadmolde.calidadmolde.model;

public abstract class LoteDePan implements Inventariable
{
    private String id;
    private String tipoPan;
    private int cantidadUnidades;
    private int precioUnitario;
    private boolean contieneLactosa;
    private String estadoLote;
    private Proveedor proveedor;

    public LoteDePan() {
    }

    public LoteDePan(String id, String tipoPan, int cantidadUnidades, int precioUnitario,
                     boolean contieneLactosa, String estadoLote, Proveedor proveedor) {
        this.id = id;
        this.tipoPan = tipoPan;
        this.cantidadUnidades = cantidadUnidades;
        this.precioUnitario = precioUnitario;
        this.contieneLactosa = contieneLactosa;
        this.estadoLote = estadoLote;
        this.proveedor = proveedor;
    }

    @Override
    public int calcularValorTotal() {
        return this.cantidadUnidades * this.precioUnitario;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTipoPan() {
        return tipoPan;
    }

    public void setTipoPan(String tipoPan) {
        this.tipoPan = tipoPan;
    }

    public int getCantidadUnidades() {
        return cantidadUnidades;
    }

    public void setCantidadUnidades(int cantidadUnidades) {
        this.cantidadUnidades = cantidadUnidades;
    }

    public int getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(int precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public boolean isContieneLactosa() {
        return contieneLactosa;
    }

    public void setContieneLactosa(boolean contieneLactosa) {
        this.contieneLactosa = contieneLactosa;
    }

    public String getEstadoLote() {
        return estadoLote;
    }

    public void setEstadoLote(String estadoLote) {
        this.estadoLote = estadoLote;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }
}