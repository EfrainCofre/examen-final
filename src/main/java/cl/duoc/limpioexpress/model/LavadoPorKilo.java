package cl.duoc.limpioexpress.model;

public class LavadoPorKilo extends Lavado {
    private double kilos;
    private static final double PRECIO_POR_KILO = 2500.0;

    public LavadoPorKilo(String codigo, String descripcion, Cliente cliente, double kilos) {
        super(codigo, descripcion, cliente);
        this.kilos = kilos;
    }

    @Override
    public String getTipoServicio() {
        return "Por Kilo";
    }

    @Override
    public double calcularTotal() {
        return kilos * PRECIO_POR_KILO;
    }

    public double getKilos() { return kilos; }
    public void setKilos(double kilos) { this.kilos = kilos; }
}