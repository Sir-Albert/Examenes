package ui;

import net.ClientHandler;
import get.ExamDTO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.concurrent.Exchanger;

public class ServerUI extends JFrame {

    private JTable tablaClientes;
    private DefaultTableModel modelo;
    private List<ExamDTO> examenesDisponibles;
    private Exchanger<String> exchanger;

    public ServerUI(String titulo, List<ExamDTO> examenes) {
        super(titulo);
        this.examenesDisponibles = examenes;
        
        setSize(900, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 1. Agregamos la columna "Examen" antes de "Acción"
        String[] columnas = {"IP", "Matrícula", "Nombre", "Examen", "Acción","Cliente"};

        
        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // Ahora las columnas 3 (Combo) y 4 (Botón) son editables
                return column == 3 || column == 4;
            }
        };

        tablaClientes = new JTable(modelo);
        tablaClientes.setRowHeight(30);

        // 2. Configurar el ComboBox en la columna "Examen" (índice 3)
        TableColumn columnaExamen = tablaClientes.getColumnModel().getColumn(3);
        JComboBox<String> comboExamenes = new JComboBox<>();
        for (ExamDTO exam : examenesDisponibles) {
            // Agregamos el ID o Título del examen al combo
            comboExamenes.addItem(exam.getId() + " - " + exam.getTitle());
        }
        columnaExamen.setCellEditor(new DefaultCellEditor(comboExamenes));

        // 3. Configurar el renderizador y editor del botón (ahora en la columna 4)
        tablaClientes.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        tablaClientes.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox()));
		
		TableColumn columnaCliente = tablaClientes.getColumnModel().getColumn(5);
		tablaClientes.getColumnModel().removeColumn(columnaCliente);
		
        JScrollPane scrollPane = new JScrollPane(tablaClientes);
        add(scrollPane, BorderLayout.CENTER);
        
        setVisible(true);
    }

    public void actualizarTabla(List<ClientHandler> clientes) {
        modelo.setRowCount(0); 
       
		for (ClientHandler cliente : clientes) {
            Object[] fila = {
                cliente.getSocket().getInetAddress().getHostAddress(),
                cliente.getMatricula(),
                cliente.getNombre(),
                examenesDisponibles.isEmpty() ? "" : examenesDisponibles.get(0).getId() + " - " + examenesDisponibles.get(0).getTitle(), // Valor inicial
                "Enviar Examen",
				cliente
            };
			modelo.addRow(fila);
        }
    }

    // --- RENDERIZADOR DEL BOTÓN ---
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() { setOpaque(true); }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "Enviar Examen" : value.toString());
            return this;
        }
    }

    // --- EDITOR DEL BOTÓN ---
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = (value == null) ? "Enviar Examen" : value.toString();
            button.setText(label);
            isPushed = true;
            currentRow = row;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                // 4. Lógica: Obtener el examen seleccionado de la columna 3
                Object examenSeleccionado = modelo.getValueAt(currentRow, 3);
                String nombreCliente = modelo.getValueAt(currentRow, 2).toString();
				
				
				ClientHandler clienteDestino = (ClientHandler) modelo.getValueAt(currentRow, 5);
                if (clienteDestino != null && examenSeleccionado != null) {
					System.out.println("Enviando a: " + clienteDestino.getNombre());
					
					// Usar el exchanger que definimos antes en un hilo separado
					new Thread(() -> {
						try {
							clienteDestino.getExchanger().exchange(examenSeleccionado.toString().split("-")[0].strip());
						} catch (InterruptedException e) {
							e.printStackTrace();
						}
					}).start();
				}
            }
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }

    // Getters y Setters
    public Exchanger<String> getExchanger() { return exchanger; }
    public void setExchanger(Exchanger<String> exchanger) { this.exchanger = exchanger; }
}