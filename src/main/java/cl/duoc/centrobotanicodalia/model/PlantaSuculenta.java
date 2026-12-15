package cl.duoc.centrobotanicodalia.model;

public class PlantaSuculenta extends Planta implements Intercambiable{

    public static final String TIPO = "Planta Suculenta";
    private static final double COSTO_BASE = 5000;
    private static final double RECARGO_FLORACION = 2500;

    private boolean enFloracion;
    private String nivelRiego;
    private boolean disponibleIntercambio;

    public PlantaSuculenta(String codigoUnico, String nombre, int edadMeses, double alturaCm, EstadoPlanta estado, Encargado encargado, boolean enFloracion, String nivelRiego, boolean disponibleIntercambio){
        super(codigoUnico, nombre,edadMeses, alturaCm, estado,encargado);
        if (!getCodigoUnico().startsWith("SUC-")) {
            throw new IllegalArgumentException("El código único de una Planta Suculenta debe comenzar con SUC- (ej. SUC-0001).");
        }
        this.enFloracion = enFloracion;
        setNivelRiego(nivelRiego);
        this.disponibleIntercambio = disponibleIntercambio;
    }

    public boolean isEnFloracion(){
        return enFloracion;
    }

    public void setEnFloracion(boolean enFloracion){
        this.enFloracion = enFloracion;
    }

    public String getNivelRiego(){
        return nivelRiego;
    }

    public void setNivelRiego(String nivelRiego){
        if (nivelRiego == null || nivelRiego.isBlank()){
            throw new IllegalArgumentException("El nivel de riego no puede estar vacío.");
        }
        String limpio = nivelRiego.trim();
        if (!limpio.equalsIgnoreCase("Escaso") && !limpio.equalsIgnoreCase("Moderado")){
            throw new IllegalArgumentException("El nivel de riego debe ser Escaso o Moderado.");
        }
        this.nivelRiego = limpio.equalsIgnoreCase("Escaso") ? "Escaso" : "Moderado";
    }

    @Override
    public boolean estaDisponibleParaIntercambio(){
        return disponibleIntercambio;
    }

    @Override
    public void marcarDisponibleParaIntercambio(boolean disponible){
        this.disponibleIntercambio = disponible;
    }

    @Override
    public String getTipo(){
        return TIPO;
    }

    @Override
    public double calcularCostoMantenimiento(){
        double costo = COSTO_BASE;
        if (enFloracion){
            costo += RECARGO_FLORACION;
        }
        return costo;
    }

}
