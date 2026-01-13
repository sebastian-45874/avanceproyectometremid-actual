import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;

public class kVentana {

    private JPanel panel1;
    private JTabbedPane tabbedPane1;

    // ====== TAB 1: PACIENTE ======
    private JTextField txtNombrePaciente;
    private JTextField txtCedulaPaciente;
    private JTextField txtEdadPaciente;
    private JTextField txtContactoPaciente;
    private JComboBox<String> cboAlertaPaciente;
    private JButton btnRegistrarPaciente;

    // ====== TAB 1: CUIDADOR ======
    private JTextField txtNombreCuidador;
    private JTextField txtCedulaCuidador;
    private JTextField txtContactoCuidador;
    private JTextField txtCedulaDelPacienteCuidado;
    private JButton btnRegistrarCuidador;

    // ====== TAB 2: TRATAMIENTOS ======
    private JTextField txtCedulaCrearTratamiento;
    private JComboBox<String> comboBox2;
    private JButton btnAgregarMedicamento;
    private JButton btnReactivarTratamiento;
    private JButton btnFinalizarTratamiento;
    private JList lstGestion_Tratamientos;
    private JList lstReactivar;

    // ====== TAB 3: AGENDA ======
    private JList lstAgenda_Recordatorios;
    private JButton btnGenerarRecordatoriosAutomaticos;
    private JButton btnVisualizarAgendaDiariaSemanal;
    private JComboBox<String> cboRegistrarEstadoRecordatorio;
    private JTextField txtIngresarCedulaPaciente;
    private JButton btnRegistrarEstadoDeRecordatorio;

    // ====== TAB 4: EDITAR/ELIMINAR ======
    private JList lstEditarOEliminarRecordatorios;
    private JTextField txtIngresoCedulaPacienteBuscarOEliminar;
    private JButton btnEliminarRecordatorio;

    private JTextField txtIngresoEditarRecordatorio; // hora
    private JButton btnEditarRecordatorio;

    private JTextField txtEditarMedicamento;
    private JButton btnEditarMedicamento;


    private JTextField txtFechaInicioEditar;
    private JTextField txtFechaFinEditar;
    private JButton btnFechaInicioEditar;
    private JButton btnFechaFinEditar;

    // ====== TAB 5: KPIs ======
    private JTextField txtKpiCedula;
    private JTextField txtKpiFechaInicio;
    private JTextField txtKpiFechaFin;
    private JButton btnConsultarHistorial;
    private JButton btnCalcularKPIs;
    private JList lstHistorial;

    private JLabel lblPorcentajeCumplimiento;
    private JLabel lblTomasOmitidas;
    private JLabel lblDiasPerfectos;


    private JPanel panelGraficoKPIsContainer;

    // ====== GESTORES ======
    private GestorPacientes gestorPacientes = new GestorPacientes();
    private GestorTratamientos gestorTratamientos = new GestorTratamientos();
    private GestorRecordatorios gestorRecordatorios = new GestorRecordatorios();

    private PanelGraficoKPIs panelGraficoKPIs = new PanelGraficoKPIs();

    // ==========================
    // ===== VALIDACIONES =======
    // ==========================
    private boolean esNumero(String texto) {
        if (texto == null || texto.length() == 0) return false;
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    private boolean fechaValidaAAAA_MM_DD(String f) {
        try {
            LocalDate.parse(f);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ==========================
    // ===== ACTUALIZAR LISTAS ==
    // ==========================
    private void actualizarListaTratamientos(String cedula) {
        if (!esNumero(cedula)) return;

        DefaultListModel modeloActivos = new DefaultListModel();
        DefaultListModel modeloInactivos = new DefaultListModel();

        List<Tratamiento> activos = gestorTratamientos.obtenerPorEstado(cedula, "SI");
        for (Tratamiento t : activos) modeloActivos.addElement(t.toString());

        List<Tratamiento> inactivos = gestorTratamientos.obtenerPorEstado(cedula, "NO");
        for (Tratamiento t : inactivos) modeloInactivos.addElement(t.toString());

        lstGestion_Tratamientos.setModel(modeloActivos);
        lstReactivar.setModel(modeloInactivos);
    }


    private void mostrarTratamientosComoVistaPreviaEnAgenda(String cedula) {
        DefaultListModel modelo = new DefaultListModel();

        List<Tratamiento> activos = gestorTratamientos.obtenerPorEstado(cedula, "SI");
        if (activos.isEmpty()) {
            modelo.addElement("No hay tratamientos activos para esta cédula.");
        } else {
            modelo.addElement("Tratamientos activos (aún sin generar recordatorios):");
            for (Tratamiento t : activos) {
                modelo.addElement("• " + t.toString());
            }
            modelo.addElement("Presione: GENERAR RECORDATORIOS AUTOMATICOS POR (HORA/FECHA)");
        }

        lstAgenda_Recordatorios.setModel(modelo);
    }


    private void actualizarListaAgendaPorCedula(String cedula) {
        if (!esNumero(cedula)) return;

        List<Recordatorio> lista = gestorRecordatorios.getPorCedula(cedula);
        DefaultListModel modelo = new DefaultListModel();

        if (lista.isEmpty()) {
            mostrarTratamientosComoVistaPreviaEnAgenda(cedula);
            return;
        }

        for (Recordatorio r : lista) modelo.addElement(r.toString());
        lstAgenda_Recordatorios.setModel(modelo);
    }

    private void actualizarListaEditar(String cedula) {
        if (!esNumero(cedula)) return;

        List<Recordatorio> lista = gestorRecordatorios.getPorCedula(cedula);
        DefaultListModel modelo = new DefaultListModel();
        for (Recordatorio r : lista) modelo.addElement(r.toString());
        lstEditarOEliminarRecordatorios.setModel(modelo);
    }

    private void actualizarHistorial(String cedula, String desde, String hasta) {
        List<Recordatorio> lista = gestorRecordatorios.getHistorialPorCedulaYRango(cedula, desde, hasta);
        DefaultListModel modelo = new DefaultListModel();
        if (lista.isEmpty()) {
            modelo.addElement("No existen registros en el rango seleccionado.");
        } else {
            for (Recordatorio r : lista) modelo.addElement(r.toString());
        }
        lstHistorial.setModel(modelo);
    }

    // ==========================
    // ✅ NUEVO: si no existen recordatorios en el rango, generarlos desde tratamientos
    // ==========================
    private void asegurarRecordatoriosParaRango(String cedula, String desde, String hasta) {

        List<Recordatorio> ya = gestorRecordatorios.getHistorialPorCedulaYRango(cedula, desde, hasta);
        if (ya != null && !ya.isEmpty()) return;

        List<Tratamiento> activos = gestorTratamientos.obtenerPorEstado(cedula, "SI");
        if (activos == null || activos.isEmpty()) return;

        // genera con hora por defecto (sin pedir input extra)
        gestorRecordatorios.generarDesdeTratamientos(activos, desde, "08:00");

        // refresca listas
        actualizarListaAgendaPorCedula(cedula);
        actualizarListaEditar(cedula);
    }

    // ==========================
    // ===== PANEL GRÁFICO ======
    // ==========================
    private void inicializarModulo4Grafico() {
        if (panelGraficoKPIsContainer == null) return;
        panelGraficoKPIsContainer.setLayout(new BorderLayout());
        panelGraficoKPIsContainer.removeAll();
        panelGraficoKPIsContainer.add(panelGraficoKPIs, BorderLayout.CENTER);
        panelGraficoKPIsContainer.revalidate();
        panelGraficoKPIsContainer.repaint();
    }

    // ==========================
    // ===== DATOS PRUEBA =======
    // ==========================
    private void cargarDatosEjemplo() {

        if (cboAlertaPaciente != null && cboAlertaPaciente.getItemCount() == 0) {
            cboAlertaPaciente.addItem("ROJA");
            cboAlertaPaciente.addItem("AMARILLA");
            cboAlertaPaciente.addItem("VERDE");
        }

        if (comboBox2 != null && comboBox2.getItemCount() == 0) {
            comboBox2.addItem("SI");
            comboBox2.addItem("NO");
        }

        if (cboRegistrarEstadoRecordatorio != null && cboRegistrarEstadoRecordatorio.getItemCount() == 0) {
            cboRegistrarEstadoRecordatorio.addItem("TOMADO");
            cboRegistrarEstadoRecordatorio.addItem("OMITIDO");
            cboRegistrarEstadoRecordatorio.addItem("POSPUESTO");
        }

        // Paciente ejemplo
        Paciente p = new Paciente("1111", "Ana Perez", 30, "099111111", "ROJA");
        gestorPacientes.agregarPaciente(p);
        p.asignarCuidador("2222", "Carlos Lopez", "099222222");

        // Tratamientos ejemplo con días y rango
        gestorTratamientos.agregarTratamiento(new Tratamiento(
                "1111", "Paracetamol", "500mg", 8, 1,
                "1,2,3,4,5,6,7", "2026-01-08", "2026-01-12"
        ));
        gestorTratamientos.agregarTratamiento(new Tratamiento(
                "1111", "Enalapril", "10mg", 12, 1,
                "1,2,3,4,5", "2026-01-08", "2026-01-12"
        ));

        // Set campos iniciales
        if (txtCedulaCrearTratamiento != null) txtCedulaCrearTratamiento.setText("1111");
        if (txtIngresarCedulaPaciente != null) txtIngresarCedulaPaciente.setText("1111");
        if (txtIngresoCedulaPacienteBuscarOEliminar != null) txtIngresoCedulaPacienteBuscarOEliminar.setText("1111");

        if (txtKpiCedula != null) txtKpiCedula.setText("1111");
        if (txtKpiFechaInicio != null) txtKpiFechaInicio.setText("2026-01-08");
        if (txtKpiFechaFin != null) txtKpiFechaFin.setText("2026-01-12");

        actualizarListaTratamientos("1111");


        List<Tratamiento> activos = gestorTratamientos.obtenerPorEstado("1111", "SI");
        gestorRecordatorios.generarDesdeTratamientos(activos, "2026-01-08", "08:00");
        gestorRecordatorios.registrarEstado("1111", 0, "TOMADO");
        gestorRecordatorios.registrarEstado("1111", 1, "OMITIDO");
        gestorRecordatorios.registrarEstado("1111", 2, "POSPUESTO");
        gestorRecordatorios.registrarEstado("1111", 3, "TOMADO");

        actualizarListaAgendaPorCedula("1111");
        actualizarListaEditar("1111");
    }

    public Ventana() {

        cargarDatosEjemplo();
        inicializarModulo4Grafico();

        // ==================== BOTÓN AGREGAR MEDICAMENTO ====================
        btnAgregarMedicamento.addActionListener(e -> {

            String cedula = txtCedulaCrearTratamiento.getText();

            if (!esNumero(cedula)) {
                JOptionPane.showMessageDialog(panel1, "Ingrese cédula válida");
                return;
            }

            Paciente p = gestorPacientes.buscarPorCedula(cedula);
            if (p == null) {
                JOptionPane.showMessageDialog(panel1, "Paciente no encontrado");
                return;
            }

            String med = JOptionPane.showInputDialog(panel1, "Medicamento:");
            if (med == null || med.trim().isEmpty()) return;

            String dosis = JOptionPane.showInputDialog(panel1, "Dosis:");
            if (dosis == null || dosis.trim().isEmpty()) return;

            String cada = JOptionPane.showInputDialog(panel1, "Cada cuántas horas:");
            if (cada == null || cada.trim().isEmpty()) return;

            if (!esNumero(cada.trim())) {
                JOptionPane.showMessageDialog(panel1, "Las horas deben ser numéricas");
                return;
            }

            String dias = JOptionPane.showInputDialog(panel1,
                    "Días de toma (1=Lun ... 7=Dom) separados por coma.\nEj: 1,2,3,4,5");
            if (dias == null || dias.trim().isEmpty()) return;

            String[] parts = dias.split(",");
            for (String s : parts) {
                String t = s.trim();
                if (t.isEmpty() || !esNumero(t)) {
                    JOptionPane.showMessageDialog(panel1, "Días inválidos. Use 1-7 separados por coma.");
                    return;
                }
                int d = Integer.parseInt(t);
                if (d < 1 || d > 7) {
                    JOptionPane.showMessageDialog(panel1, "Días inválidos. Use números entre 1 y 7.");
                    return;
                }
            }

            String desde = JOptionPane.showInputDialog(panel1, "Desde (AAAA-MM-DD):");
            if (desde == null || desde.trim().isEmpty()) return;

            String hasta = JOptionPane.showInputDialog(panel1, "Hasta (AAAA-MM-DD):");
            if (hasta == null || hasta.trim().isEmpty()) return;

            desde = desde.trim();
            hasta = hasta.trim();

            if (!fechaValidaAAAA_MM_DD(desde) || !fechaValidaAAAA_MM_DD(hasta)) {
                JOptionPane.showMessageDialog(panel1, "Fechas inválidas (use AAAA-MM-DD)");
                return;
            }

            LocalDate f1 = LocalDate.parse(desde);
            LocalDate f2 = LocalDate.parse(hasta);

            if (f2.isBefore(f1)) {
                JOptionPane.showMessageDialog(panel1, "Hasta no puede ser menor que Desde");
                return;
            }

            int horas = Integer.parseInt(cada.trim());

            gestorTratamientos.agregarTratamiento(
                    new Tratamiento(cedula, med.trim(), dosis.trim(), horas, 1, dias.trim(), desde, hasta));

            actualizarListaTratamientos(cedula);


            if (txtIngresarCedulaPaciente != null) {
                String cedAgenda = txtIngresarCedulaPaciente.getText();
                if (cedAgenda != null && cedAgenda.equals(cedula)) {
                    actualizarListaAgendaPorCedula(cedula);
                }
            }


            if (txtIngresoCedulaPacienteBuscarOEliminar != null) {
                String cedEdit = txtIngresoCedulaPacienteBuscarOEliminar.getText();
                if (cedEdit != null && cedEdit.equals(cedula)) {
                    actualizarListaEditar(cedula);
                }
            }

            JOptionPane.showMessageDialog(panel1, "Medicamento agregado (con días y rango)");
        });

        // ==================== FINALIZAR / REACTIVAR ====================
        btnFinalizarTratamiento.addActionListener(e -> {
            String cedula = txtCedulaCrearTratamiento.getText();
            if (!esNumero(cedula)) return;

            int idx = lstGestion_Tratamientos.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un tratamiento activo");
                return;
            }
            gestorTratamientos.cambiarEstado(cedula, "SI", idx, 0);
            actualizarListaTratamientos(cedula);
            JOptionPane.showMessageDialog(panel1, "Tratamiento finalizado");
        });

        btnReactivarTratamiento.addActionListener(e -> {
            String cedula = txtCedulaCrearTratamiento.getText();
            if (!esNumero(cedula)) return;

            int idx = lstReactivar.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un tratamiento inactivo");
                return;
            }
            gestorTratamientos.cambiarEstado(cedula, "NO", idx, 1);
            actualizarListaTratamientos(cedula);
            JOptionPane.showMessageDialog(panel1, "Tratamiento reactivado");
        });

        // ==================== GENERAR RECORDATORIOS ====================
        btnGenerarRecordatoriosAutomaticos.addActionListener(e -> {
            String cedula = txtIngresarCedulaPaciente.getText();
            if (!esNumero(cedula)) {
                JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                return;
            }

            List<Tratamiento> activos = gestorTratamientos.obtenerPorEstado(cedula, "SI");
            if (activos.isEmpty()) {
                JOptionPane.showMessageDialog(panel1, "El paciente no tiene tratamientos activos");
                return;
            }

            String fechaInicio = JOptionPane.showInputDialog(panel1, "Ingrese fecha de inicio (AAAA-MM-DD):");
            if (fechaInicio == null || fechaInicio.trim().isEmpty()) return;
            fechaInicio = fechaInicio.trim();
            if (!fechaValidaAAAA_MM_DD(fechaInicio)) {
                JOptionPane.showMessageDialog(panel1, "Fecha inválida (use AAAA-MM-DD)");
                return;
            }

            String hora = JOptionPane.showInputDialog(panel1, "Ingrese hora (HH:MM):");
            if (hora == null || hora.trim().isEmpty()) return;
            hora = hora.trim();

            gestorRecordatorios.generarDesdeTratamientos(activos, fechaInicio, hora);

            actualizarListaAgendaPorCedula(cedula);
            actualizarListaEditar(cedula);

            JOptionPane.showMessageDialog(panel1, "Recordatorios generados");
        });

        // ==================== AGENDA DIARIA / SEMANAL ====================
        btnVisualizarAgendaDiariaSemanal.addActionListener(e -> {
            String cedula = txtIngresarCedulaPaciente.getText();
            if (!esNumero(cedula)) {
                JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                return;
            }

            String[] opciones = {"DIARIA", "SEMANAL"};
            String tipo = (String) JOptionPane.showInputDialog(panel1, "Seleccione tipo de agenda:", "Agenda", JOptionPane.QUESTION_MESSAGE, null, opciones, "DIARIA");
            if (tipo == null) return;

            String fecha = JOptionPane.showInputDialog(panel1, "Ingrese fecha (AAAA-MM-DD):");
            if (fecha == null || fecha.trim().isEmpty()) return;
            fecha = fecha.trim();
            if (!fechaValidaAAAA_MM_DD(fecha)) {
                JOptionPane.showMessageDialog(panel1, "Fecha inválida (use AAAA-MM-DD)");
                return;
            }

            List<Recordatorio> lista;
            if (tipo.equals("DIARIA")) lista = gestorRecordatorios.getAgendaDiaria(cedula, fecha);
            else lista = gestorRecordatorios.getAgendaSemanal(cedula, fecha);

            DefaultListModel modelo = new DefaultListModel();
            if (lista.isEmpty()) modelo.addElement("No hay recordatorios para el filtro seleccionado.");
            else for (Recordatorio r : lista) modelo.addElement(r.toString());

            lstAgenda_Recordatorios.setModel(modelo);
        });

        // ==================== REGISTRAR ESTADO ====================
        btnRegistrarEstadoDeRecordatorio.addActionListener(e -> {
            String ced = txtIngresarCedulaPaciente.getText();
            if (!esNumero(ced)) {
                JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                return;
            }

            int idx = lstAgenda_Recordatorios.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un recordatorio");
                return;
            }

            String estado = (String) cboRegistrarEstadoRecordatorio.getSelectedItem();
            gestorRecordatorios.registrarEstado(ced, idx, estado);

            actualizarListaAgendaPorCedula(ced);
            actualizarListaEditar(ced);

            JOptionPane.showMessageDialog(panel1, "Estado actualizado");
        });

        // ==================== ACTUALIZAR EDITAR/ELIMINAR ====================
        txtIngresoCedulaPacienteBuscarOEliminar.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String ced = txtIngresoCedulaPacienteBuscarOEliminar.getText();
                if (!esNumero(ced)) return;
                actualizarListaEditar(ced);
            }
        });

        // ==================== ELIMINAR ====================
        btnEliminarRecordatorio.addActionListener(e -> {
            String ced = txtIngresoCedulaPacienteBuscarOEliminar.getText();
            if (!esNumero(ced)) return;

            int idx = lstEditarOEliminarRecordatorios.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un recordatorio");
                return;
            }

            gestorRecordatorios.eliminar(ced, idx);
            actualizarListaEditar(ced);
            actualizarListaAgendaPorCedula(ced);

            JOptionPane.showMessageDialog(panel1, "Recordatorio eliminado");
        });

        // ==================== EDITAR HORA ====================
        btnEditarRecordatorio.addActionListener(e -> {
            String ced = txtIngresoCedulaPacienteBuscarOEliminar.getText();
            if (!esNumero(ced)) return;

            int idx = lstEditarOEliminarRecordatorios.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un recordatorio");
                return;
            }

            String nuevaHora = txtIngresoEditarRecordatorio.getText();
            if (nuevaHora == null || nuevaHora.isEmpty()) {
                JOptionPane.showMessageDialog(panel1, "Ingrese la nueva hora");
                return;
            }

            gestorRecordatorios.editarHora(ced, idx, nuevaHora);
            actualizarListaEditar(ced);
            actualizarListaAgendaPorCedula(ced);

            JOptionPane.showMessageDialog(panel1, "Hora actualizada");
        });

        // ==================== EDITAR MEDICAMENTO ====================
        btnEditarMedicamento.addActionListener(e -> {
            String ced = txtIngresoCedulaPacienteBuscarOEliminar.getText();
            if (!esNumero(ced)) return;

            int idx = lstEditarOEliminarRecordatorios.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un recordatorio");
                return;
            }

            String nuevoMed = txtEditarMedicamento.getText();
            if (nuevoMed == null || nuevoMed.isEmpty()) {
                JOptionPane.showMessageDialog(panel1, "Ingrese el medicamento");
                return;
            }

            gestorRecordatorios.editar(ced, idx, nuevoMed);
            actualizarListaEditar(ced);
            actualizarListaAgendaPorCedula(ced);

            JOptionPane.showMessageDialog(panel1, "Medicamento actualizado");
        });

        // ==================== EDITAR FECHAS ====================
        btnFechaInicioEditar.addActionListener(e -> {
            String ced = txtIngresoCedulaPacienteBuscarOEliminar.getText();
            if (!esNumero(ced)) return;

            int idx = lstEditarOEliminarRecordatorios.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un recordatorio");
                return;
            }

            String nuevaFecha = txtFechaInicioEditar.getText();
            if (nuevaFecha == null || nuevaFecha.isEmpty()) {
                JOptionPane.showMessageDialog(panel1, "Ingrese la fecha (AAAA-MM-DD)");
                return;
            }
            if (!fechaValidaAAAA_MM_DD(nuevaFecha)) {
                JOptionPane.showMessageDialog(panel1, "Fecha inválida (AAAA-MM-DD)");
                return;
            }

            gestorRecordatorios.editarFecha(ced, idx, nuevaFecha);
            actualizarListaEditar(ced);
            actualizarListaAgendaPorCedula(ced);

            JOptionPane.showMessageDialog(panel1, "Fecha actualizada");
        });

        btnFechaFinEditar.addActionListener(e -> {
            String ced = txtIngresoCedulaPacienteBuscarOEliminar.getText();
            if (!esNumero(ced)) return;

            int idx = lstEditarOEliminarRecordatorios.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(panel1, "Seleccione un recordatorio");
                return;
            }

            String nuevaFecha = txtFechaFinEditar.getText();
            if (nuevaFecha == null || nuevaFecha.isEmpty()) {
                JOptionPane.showMessageDialog(panel1, "Ingrese la fecha (AAAA-MM-DD)");
                return;
            }
            if (!fechaValidaAAAA_MM_DD(nuevaFecha)) {
                JOptionPane.showMessageDialog(panel1, "Fecha inválida (AAAA-MM-DD)");
                return;
            }

            gestorRecordatorios.editarFecha(ced, idx, nuevaFecha);
            actualizarListaEditar(ced);
            actualizarListaAgendaPorCedula(ced);

            JOptionPane.showMessageDialog(panel1, "Fecha actualizada");
        });

        // ==================== MÓDULO 4: HISTORIAL  ====================
        btnConsultarHistorial.addActionListener(e -> {
            String ced = txtKpiCedula.getText();
            String desde = txtKpiFechaInicio.getText();
            String hasta = txtKpiFechaFin.getText();

            if (!esNumero(ced)) {
                JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                return;
            }
            if (!fechaValidaAAAA_MM_DD(desde) || !fechaValidaAAAA_MM_DD(hasta)) {
                JOptionPane.showMessageDialog(panel1, "Fechas inválidas (AAAA-MM-DD)");
                return;
            }

            // ✅ si aún no hay recordatorios, generarlos desde tratamientos
            asegurarRecordatoriosParaRango(ced, desde, hasta);

            actualizarHistorial(ced, desde, hasta);
        });

        // ==================== MÓDULO 4: KPIs  ====================
        btnCalcularKPIs.addActionListener(e -> {
            String ced = txtKpiCedula.getText();
            String desde = txtKpiFechaInicio.getText();
            String hasta = txtKpiFechaFin.getText();

            if (!esNumero(ced)) {
                JOptionPane.showMessageDialog(panel1, "Cédula inválida");
                return;
            }
            if (!fechaValidaAAAA_MM_DD(desde) || !fechaValidaAAAA_MM_DD(hasta)) {
                JOptionPane.showMessageDialog(panel1, "Fechas inválidas (AAAA-MM-DD)");
                return;
            }


            asegurarRecordatoriosParaRango(ced, desde, hasta);

            int tomados = gestorRecordatorios.contarEstadoPorCedulaYRango(ced, desde, hasta, "TOMADO");
            int omitidos = gestorRecordatorios.contarEstadoPorCedulaYRango(ced, desde, hasta, "OMITIDO");
            int posp = gestorRecordatorios.contarEstadoPorCedulaYRango(ced, desde, hasta, "POSPUESTO");

            int total = tomados + omitidos + posp;
            double porcentaje = (total == 0) ? 0.0 : (tomados * 100.0 / total);

            int diasPerfectos = gestorRecordatorios.calcularDiasPerfectos(ced, desde, hasta);

            lblPorcentajeCumplimiento.setText(String.format("%.2f", porcentaje) + "%");
            lblTomasOmitidas.setText(String.valueOf(omitidos));
            lblDiasPerfectos.setText(String.valueOf(diasPerfectos));

            panelGraficoKPIs.setDatos(tomados, omitidos, posp);

            actualizarHistorial(ced, desde, hasta);
        });

        // ====================  AUTO-CARGA AGENDA ====================
        txtIngresarCedulaPaciente.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String ced = txtIngresarCedulaPaciente.getText();
                if (esNumero(ced)) {
                    actualizarListaAgendaPorCedula(ced);
                } else {
                    lstAgenda_Recordatorios.setModel(new DefaultListModel());
                }
            }
        });

        tabbedPane1.addChangeListener(e -> {
            int idx = tabbedPane1.getSelectedIndex();
            String titulo = tabbedPane1.getTitleAt(idx);
            if (titulo != null && titulo.toLowerCase().contains("agenda")) {
                String ced = txtIngresarCedulaPaciente.getText();
                if (esNumero(ced)) actualizarListaAgendaPorCedula(ced);
            }
        });
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Sistema de Medicamentos");
        frame.setContentPane(new Ventana().panel1);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
