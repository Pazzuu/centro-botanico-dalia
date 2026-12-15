package cl.duoc.centrobotanicodalia.model;

public class Encargado{
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Encargado(String rut, String nombreCompleto, String telefono, String correo){
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut(){
        return rut;
    }

    public void setRut(String rut){
        if (rut==null || rut.isBlank()){
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        String limpio = rut.trim().toUpperCase();
        if(limpio.length() > 15){
            throw new IllegalArgumentException("El rut no puede superar los 15 carácteres");
        }
        this.rut = limpio;
    }

    public String getNombreCompleto(){
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto){
        if (nombreCompleto == null || nombreCompleto.isBlank()){
            throw new IllegalArgumentException("El nombre completo no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono(){
        return telefono;
    }

    public void setTelefono(String telefono){
        this.telefono = telefono == null ? "":telefono.trim();
    }

    public String getCorreo(){
        return correo;
    }

    public void setCorreo(String correo){
        this.correo = correo == null ? "": correo.trim();
    }
}
