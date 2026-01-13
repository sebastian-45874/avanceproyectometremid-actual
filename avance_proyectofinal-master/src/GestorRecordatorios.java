import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GestorRecordatorios {

    private List<Recordatorio> listaRecordatorios;

    public GestorRecordatorios() {
        listaRecordatorios = new ArrayList<Recordatorio>();
    }

    public void generarDesdeTratamientos(List<Tratamiento> tratamientosActivos, String fechaInicio, String hora) {
        listaRecordatorios.clear();

        LocalDate base = LocalDate.parse(fechaInicio);

        for (Tratamiento t : tratamientosActivos) {

            String texto = "Paciente " + t.getCedulaPaciente()
                    + " Medicamento: " + t.getMedicamento()
                    + " Dosis: " + t.getDosis()
                    + " Cada " + t.getCadaHoras() + " horas";

            boolean tieneRango = t.getFechaInicio() != null && !t.getFechaInicio().isEmpty()
                    && t.getFechaFin() != null && !t.getFechaFin().isEmpty();

            boolean tieneDias = t.getDiasSemana() != null && !t.getDiasSemana().isEmpty();

            if (tieneRango) {
                LocalDate desde = LocalDate.parse(t.getFechaInicio());
                LocalDate hasta = LocalDate.parse(t.getFechaFin());

                LocalDate d = desde;
                while (!d.isAfter(hasta)) {
                    int diaSemana = d.getDayOfWeek().getValue(); // 1=Lun..7=Dom
                    if (!tieneDias || contieneDia(t.getDiasSemana(), diaSemana)) {
                        listaRecordatorios.add(new Recordatorio(t.getCedulaPaciente(), texto, "PENDIENTE", d.toString(), hora));
                    }
                    d = d.plusDays(1);
                }

            } else {
                for (int i = 0; i < 7; i++) {
                    LocalDate d = base.plusDays(i);
                    int diaSemana = d.getDayOfWeek().getValue();
                    if (!tieneDias || contieneDia(t.getDiasSemana(), diaSemana)) {
                        listaRecordatorios.add(new Recordatorio(t.getCedulaPaciente(), texto, "PENDIENTE", d.toString(), hora));
                    }
                }
            }
        }
    }

    private boolean contieneDia(String diasSemana, int dia) {
        String[] partes = diasSemana.split(",");
        for (String s : partes) {
            String x = s.trim();
            if (x.isEmpty()) continue;
            try {
                int n = Integer.parseInt(x);
                if (n == dia) return true;
            } catch (Exception ignored) {}
        }
        return false;
    }

    public List<Recordatorio> getPorCedula(String cedulaPaciente) {
        List<Recordatorio> resultado = new ArrayList<Recordatorio>();
        for (Recordatorio r : listaRecordatorios) {
            if (r.getCedulaPaciente().equals(cedulaPaciente)) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    private int obtenerIndiceReal(String cedulaPaciente, int indiceFiltrado) {
        int contador = 0;
        for (int i = 0; i < listaRecordatorios.size(); i++) {
            Recordatorio r = listaRecordatorios.get(i);
            if (r.getCedulaPaciente().equals(cedulaPaciente)) {
                if (contador == indiceFiltrado) return i;
                contador++;
            }
        }
        return -1;
    }

    public void eliminar(String cedulaPaciente, int indiceFiltrado) {
        int indiceReal = obtenerIndiceReal(cedulaPaciente, indiceFiltrado);
        if (indiceReal != -1) {
            listaRecordatorios.remove(indiceReal);
        }
    }

    public void editar(String cedulaPaciente, int indiceFiltrado, String nuevoMedicamento) {
        int real = obtenerIndiceReal(cedulaPaciente, indiceFiltrado);
        if (real == -1) return;

        Recordatorio r = listaRecordatorios.get(real);
        String desc = r.getDescripcion();

        String buscar1 = "Medicamento:";
        String buscar2 = " Dosis:";

        int i1 = desc.indexOf(buscar1);
        int i2 = desc.indexOf(buscar2);

        if (i1 != -1 && i2 != -1 && i2 > i1) {
            String antes = desc.substring(0, i1 + buscar1.length());
            String despues = desc.substring(i2);
            r.setDescripcion(antes + " " + nuevoMedicamento + despues);
        } else {
            r.setDescripcion(nuevoMedicamento);
        }
    }

    public void registrarEstado(String cedulaPaciente, int indiceFiltrado, String nuevoEstado) {
        int real = obtenerIndiceReal(cedulaPaciente, indiceFiltrado);
        if (real != -1) {
            listaRecordatorios.get(real).setEstado(nuevoEstado);
        }
    }

    public void editarHora(String cedulaPaciente, int indiceFiltrado, String nuevaHora) {
        int real = obtenerIndiceReal(cedulaPaciente, indiceFiltrado);
        if (real != -1) {
            listaRecordatorios.get(real).setHora(nuevaHora);
        }
    }

    public void editarFecha(String cedulaPaciente, int indiceFiltrado, String nuevaFecha) {
        int real = obtenerIndiceReal(cedulaPaciente, indiceFiltrado);
        if (real != -1) {
            listaRecordatorios.get(real).setFecha(nuevaFecha);
        }
    }

    public List<Recordatorio> getAgendaDiaria(String cedula, String fecha) {
        List<Recordatorio> out = new ArrayList<Recordatorio>();
        for (Recordatorio r : listaRecordatorios) {
            if (r.getCedulaPaciente().equals(cedula) && fecha.equals(r.getFecha())) {
                out.add(r);
            }
        }
        return out;
    }

    public List<Recordatorio> getAgendaSemanal(String cedula, String fechaInicio) {
        List<Recordatorio> out = new ArrayList<Recordatorio>();

        LocalDate inicio = LocalDate.parse(fechaInicio);
        LocalDate fin = inicio.plusDays(6);

        for (Recordatorio r : listaRecordatorios) {
            if (!r.getCedulaPaciente().equals(cedula)) continue;
            if (r.getFecha() == null || r.getFecha().isEmpty()) continue;

            LocalDate f = LocalDate.parse(r.getFecha());
            if (!f.isBefore(inicio) && !f.isAfter(fin)) {
                out.add(r);
            }
        }
        return out;
    }

    // ===== KPIs =====
    public List<Recordatorio> getHistorialPorCedulaYRango(String cedula, String desde, String hasta) {
        List<Recordatorio> out = new ArrayList<Recordatorio>();

        LocalDate fDesde = LocalDate.parse(desde);
        LocalDate fHasta = LocalDate.parse(hasta);

        for (Recordatorio r : listaRecordatorios) {
            if (!r.getCedulaPaciente().equals(cedula)) continue;
            if (r.getFecha() == null || r.getFecha().isEmpty()) continue;

            LocalDate f = LocalDate.parse(r.getFecha());
            if (!f.isBefore(fDesde) && !f.isAfter(fHasta)) {
                out.add(r);
            }
        }
        return out;
    }

    public int contarEstadoPorCedulaYRango(String cedula, String desde, String hasta, String estado) {
        int c = 0;
        List<Recordatorio> lista = getHistorialPorCedulaYRango(cedula, desde, hasta);
        for (Recordatorio r : lista) {
            if (r.getEstado() != null && r.getEstado().equalsIgnoreCase(estado)) c++;
        }
        return c;
    }

    public int calcularDiasPerfectos(String cedula, String desde, String hasta) {
        List<Recordatorio> lista = getHistorialPorCedulaYRango(cedula, desde, hasta);

        List<String> dias = new ArrayList<String>();
        for (Recordatorio r : lista) {
            if (r.getFecha() == null || r.getFecha().isEmpty()) continue;
            if (!dias.contains(r.getFecha())) dias.add(r.getFecha());
        }

        int perfectos = 0;
        for (String dia : dias) {
            boolean todosTomados = true;
            boolean tieneAlguno = false;

            for (Recordatorio r : lista) {
                if (dia.equals(r.getFecha())) {
                    tieneAlguno = true;
                    if (r.getEstado() == null || !r.getEstado().equalsIgnoreCase("TOMADO")) {
                        todosTomados = false;
                        break;
                    }
                }
            }

            if (tieneAlguno && todosTomados) perfectos++;
        }
        return perfectos;
    }
}
