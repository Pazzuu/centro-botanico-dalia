package cl.duoc.centrobotanicodalia.model;

public class PlantaInterior extends Planta implements Intercambiable{

    public static final String TIPO = "Planta Interior";
    private static final double COSTO_BASE = 8000;
    private static final double RECARGO_SOMBRA = 3500;

    private String especie;
    private boolean requiereSombra;
    private boolean disponibleIntercambio;

    public PlantaInterior(String codigoUnico, String nombre, int edadMeses, double alturaCm, EstadoPlanta estado, Encargado encargado, String especie, boolean requiereSombra, boolean disponibleIntercambio){
        super(codigoUnico, nombre, edadMeses, alturaCm, estado, encargado);
        if (!getCodigoUnico().startsWith("INT-")) {
            throw new IllegalArgumentException("El código único de una Planta Interior debe comenzar con INT- (ej. INT-0001).");
        }
        setEspecie(especie);
        this.requiereSombra = requiereSombra;
        this.disponibleIntercambio = disponibleIntercambio;
    }

    public String getEspecie(){
        return especie;
    }

    public void setEspecie(String especie){
        if (especie == null || especie.isBlank()){
            throw new IllegalArgumentException("La especie no puede estar vacía.");
        }
        this.especie = especie.trim();
    }

    public boolean isRequiereSombra(){
        return requiereSombra;
    }

    public void setRequiereSombra(boolean requiereSombra){
        this.requiereSombra = requiereSombra;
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
        if (requiereSombra){
            costo += RECARGO_SOMBRA;
        }
        return costo;
    }

}
