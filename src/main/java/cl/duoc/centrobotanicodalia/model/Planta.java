package cl.duoc.centrobotanicodalia.model;

public abstract class Planta{
    private int id;
    private String codigoUnico;
    private String nombre;
    private int edadMeses;
    private double alturaCm;
    private EstadoPlanta estado;
    private Encargado encargado;

    protected Planta(String codigoUnico, String nombre, int edadMeses, double alturaCm, EstadoPlanta estado, Encargado encargado){
        setCodigoUnico(codigoUnico);
        setNombre(nombre);
        setEdadMeses(edadMeses);
        setAlturaCm(alturaCm);
        setEstado(estado);
        setEncargado(encargado);
    }

    public int getId(){
        return id;
    }

    public void setId(int id){
        if (id < 0){
            throw new IllegalArgumentException("El identificador no puede ser negativo..");
        }
        this.id = id;
    }

    public String getCodigoUnico(){
        return codigoUnico;
    }

    public void setCodigoUnico(String codigoUnico){
        if (codigoUnico == null || codigoUnico.isBlank()){
            throw new IllegalArgumentException("El código único no puede estar vacío.");
        }
        String limpio = codigoUnico.trim().toUpperCase();
        if(!limpio.matches("[A-Z]{3}-\\d{4}")){
            throw new IllegalArgumentException("El código unico debe tener el formato AAA-0000.");
        }
        this.codigoUnico = limpio;
    }
    public String getNombre(){
        return nombre;
    }

    public void setNombre(String nombre){
        if (nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("El nombre no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public int getEdadMeses(){
        return edadMeses;
    }

    public void setEdadMeses(int edadMeses){
        if (edadMeses < 1 || edadMeses > 600){
            throw new IllegalArgumentException("La edad de la planta debe estar entre 1 a 600 meses.");
        }
        this.edadMeses = edadMeses;
    }

    public double getAlturaCm(){
        return alturaCm;
    }

    public void setAlturaCm(double alturaCm){
        if (alturaCm <= 0){
            throw new IllegalArgumentException("La altura debe ser mayor que cero centímetros");
        }
        this.alturaCm = alturaCm;
    }

    public EstadoPlanta getEstado(){

        return estado;
    }

    public void setEstado(EstadoPlanta estado){
        if (estado == null){
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    public Encargado getEncargado(){
        return encargado;
    }

    public void setEncargado(Encargado encargado){
        this.encargado = encargado;
    }
    public abstract String getTipo();
    public abstract double calcularCostoMantenimiento();

    public double calcularCostoMantenimiento(int meses) {
        if (meses <= 0) {
            throw new IllegalArgumentException("La cantidad de meses debe ser mayor que cero.");
        }
        return calcularCostoMantenimiento() * meses;
    }
}
