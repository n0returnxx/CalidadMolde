package cl.calidadmolde.calidadmolde.model;

public class Proveedor
{
    private String rutEmpresa;
    private String nombreMarca;
    private String telefono;

    public Proveedor() {
    }

    public Proveedor(String rutEmpresa, String nombreMarca, String telefono) {
        this.rutEmpresa = rutEmpresa;
        this.nombreMarca = nombreMarca;
        this.telefono = telefono;
    }

    public String getRutEmpresa() {
        return rutEmpresa;
    }

    public void setRutEmpresa(String rutEmpresa) {
        this.rutEmpresa = rutEmpresa;
    }

    public String getNombreMarca() {
        return nombreMarca;
    }

    public void setNombreMarca(String nombreMarca) {
        this.nombreMarca = nombreMarca;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return nombreMarca + " (" + rutEmpresa + ")";
    }
}


