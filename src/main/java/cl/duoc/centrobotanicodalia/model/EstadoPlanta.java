package cl.duoc.centrobotanicodalia.model;

public enum EstadoPlanta{
    INGRESADA("Ingresada"),
    EN_EVALUACION("En evaluación"),
    EN_CUIDADO("En cuidado"),
    LISTA_RETIRO("Lista para retiro");

    private final String etiqueta;

    EstadoPlanta(String etiqueta){
        this.etiqueta = etiqueta;
    }

    @Override
    public String toString(){
        return etiqueta;
    }
}
