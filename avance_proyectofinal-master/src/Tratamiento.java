public class Tratamiento {

    private String cedulaPaciente;
    private String medicamento;
    private String dosis;
    private int cadaHoras;
    private int activo;

    private String diasSemana;   // "1,2,3,4,5"
    private String fechaInicio;  // "AAAA-MM-DD"
    private String fechaFin;     // "AAAA-MM-DD"

    public Tratamiento(String cedulaPaciente, String medicamento, String dosis, int cadaHoras, int activo) {
        this.cedulaPaciente = cedulaPaciente;
        this.medicamento = medicamento;
        this.dosis = dosis;
        this.cadaHoras = cadaHoras;
        this.activo = activo;

        this.diasSemana = "";
        this.fechaInicio = "";
        this.fechaFin = "";
    }

    public Tratamiento(String cedulaPaciente, String medicamento, String dosis, int cadaHoras, int activo,
                       String diasSemana, String fechaInicio, String fechaFin) {
        this.cedulaPaciente = cedulaPaciente;
        this.medicamento = medicamento;
        this.dosis = dosis;
        this.cadaHoras = cadaHoras;
        this.activo = activo;
        this.diasSemana = diasSemana;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public String getCedulaPaciente() { return cedulaPaciente; }
    public String getMedicamento() { return medicamento; }
    public String getDosis() { return dosis; }
    public int getCadaHoras() { return cadaHoras; }
    public int getActivo() { return activo; }
    public void setActivo(int activo) { this.activo = activo; }

    public String getDiasSemana() { return diasSemana; }
    public String getFechaInicio() { return fechaInicio; }
    public String getFechaFin() { return fechaFin; }

    public void setDiasSemana(String diasSemana) { this.diasSemana = diasSemana; }
    public void setFechaInicio(String fechaInicio) { this.fechaInicio = fechaInicio; }
    public void setFechaFin(String fechaFin) { this.fechaFin = fechaFin; }

    public String toString() {
        String estado = (activo == 1) ? "ACTIVO" : "INACTIVO";

        String base = "Medicamento: " + medicamento +
                " Dosis: " + dosis +
                " Cada: " + cadaHoras + " Horas" +
                " Estado: " + estado;

        if (diasSemana != null && !diasSemana.isEmpty()) {
            base += " | Días(1-7): " + diasSemana;
        }
        if (fechaInicio != null && !fechaInicio.isEmpty()) {
            base += " | Desde: " + fechaInicio;
        }
        if (fechaFin != null && !fechaFin.isEmpty()) {
            base += " | Hasta: " + fechaFin;
        }
        return base;
    }
}
