package cl.duoc.limpioexpress.model;

public interface IFacturable {
    double calcularTotal();
    double calcularTotal(double descuentoPorcentaje);
}