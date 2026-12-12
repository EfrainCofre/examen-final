package cl.duoc.limpioexpress.model;

public class LavadoEnSeco extends Lavado {
    private int cantidadPrendas;
    private boolean esDelicada;
    private static final double PRECIO_POR_PRENDA = 4000.0;
    private static final double RECARGO_DELICADA = 1500.0;

    public LavadoEnSeco(String codigo, String descripcion, Cliente cliente, int cantidadPrendas, boolean esDelicada) {
        super(codigo, descripcion, cliente);
        this.cantidadPrendas = cantidadPrendas;
        this.esDelicada = esDelicada;
    }

    @Override
    public String getTipoServicio() {
        return "En Seco";
    }

    @Override
    public double calcularTotal() {
        double base = cantidadPrendas * PRECIO_POR_PRENDA;
        return esDelicada ? base + (cantidadPrendas * RECARGO_DELICADA) : base;
    }

    public int getCantidadPrendas() { return cantidadPrendas; }
    public void setCantidadPrendas(int cantidadPrendas) { this.cantidadPrendas = cantidadPrendas; }

    public boolean isEsDelicada() { return esDelicada; }
    public void setEsDelicada(boolean esDelicada) { this.esDelicada = esDelicada; }
}