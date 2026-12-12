package cl.duoc.limpioexpress.model;

public abstract class Lavado implements IFacturable {
    protected String codigo;
    protected String descripcion;
    protected Cliente cliente;
    protected String estado;

    public Lavado(String codigo, String descripcion, Cliente cliente) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cliente = cliente;
        this.estado = "Pendiente";
    }

    public abstract String getTipoServicio();

    @Override
    public double calcularTotal(double descuentoPorcentaje) {
        double total = calcularTotal();
        return total - (total * (descuentoPorcentaje / 100.0));
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}