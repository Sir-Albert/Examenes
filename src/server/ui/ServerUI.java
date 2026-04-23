package server.ui;

import server.*;
import data.exam.ExamDTO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.concurrent.Exchanger;
// Importaciones adicionales necesarias
import java.io.File;
import javax.swing.filechooser.FileNameExtensionFilter;
public class ServerUI extends JFrame {

    private JTable tablaClientes;
    private DefaultTableModel modelo;
    private List<ExamDTO> examenesDisponibles;
    private Exchanger<String> exchanger;
	private JComboBox<String> comboExamenes; // Lo hacemos global para actualizarlo

    public ServerUI(String titulo, List<ExamDTO> examenes) {
        super(titulo);
        this.examenesDisponibles = examenes;
        
        setSize(900, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- CONFIGURACIÓN DEL MENU BAR ---
        JMenuBar menuBar = new JMenuBar();
        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem itemCargar = new JMenuItem("Cargar Exámenes...");
        
        itemCargar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirExploradorArchivos();
            }
        });

        menuArchivo.add(itemCargar);
        menuBar.add(menuArchivo);
        setJMenuBar(menuBar);

        // --- CONFIGURACIÓN DE LA TABLA ---
        String[] columnas = {"IP","Matrícula", "Nombre", "Examen", "Acción", "Cliente"};
        
        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3 || column == 4;
            }
        };

        tablaClientes = new JTable(modelo);
        tablaClientes.setRowHeight(30);

        // Inicializar el ComboBox de la columna "Examen"
        TableColumn columnaExamen = tablaClientes.getColumnModel().getColumn(3);
        comboExamenes = new JComboBox<>();
        actualizarComboBox(); // Poblar inicialmente
        columnaExamen.setCellEditor(new DefaultCellEditor(comboExamenes));

        // Renderizador y editor del botón
        tablaClientes.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        tablaClientes.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox()));
		
        TableColumn columnaCliente = tablaClientes.getColumnModel().getColumn(5);
        tablaClientes.getColumnModel().removeColumn(columnaCliente);
		
        JScrollPane scrollPane = new JScrollPane(tablaClientes);
        add(scrollPane, BorderLayout.CENTER);
        
        setVisible(true);
    }

    /**
     * Abre un JFileChooser para seleccionar archivos de examen.
     */
    private void abrirExploradorArchivos() {
		String ruta = "exams/current";
        File directorioInicial = new File(ruta);

        // Opcional: Crear la carpeta si no existe (usando lo que aprendimos)
        if (!directorioInicial.exists()) {
            directorioInicial.mkdirs();
        }

        // 2. Crear el JFileChooser
        JFileChooser fileChooser = new JFileChooser();
		fileChooser.setCurrentDirectory(directorioInicial);
        fileChooser.setDialogTitle("Seleccionar Archivos de Examen");
        fileChooser.setMultiSelectionEnabled(true);
        
        // Filtro opcional para tipos de archivos (ej. .dat, .txt, .xml)
        fileChooser.setFileFilter(new FileNameExtensionFilter("Archivos de Examen", "json", "txt"));

        int seleccion = fileChooser.showOpenDialog(this);

        if (seleccion == JFileChooser.APPROVE_OPTION) {
            File[] files = fileChooser.getSelectedFiles();
            for (File file : files)
			{
				ExamDTO temp = new ExamDTO(file.getAbsoluteFile().toString());
				if (temp!=null)
					examenesDisponibles.add(temp); 
            }
            actualizarComboBox();
            JOptionPane.showMessageDialog(this, "Se han cargado " + files.length + " examen(es).");
        }
    }

    /**
     * Refresca los ítems del JComboBox con los datos de examenesDisponibles.
     */
    private void actualizarComboBox() {
        if (comboExamenes != null) {
            comboExamenes.removeAllItems();
            for (ExamDTO exam : examenesDisponibles) {
                comboExamenes.addItem(exam.getId() + " - " + exam.getTitle());
            }
        }
    }
    public void actualizarTabla(List<ClientHandler> clientes) {
        modelo.setRowCount(0); 
       
		for (ClientHandler cliente : clientes) {
            Object[] fila = {
                new String(cliente.getSocket().getInetAddress().getHostAddress()+" , "+cliente.getIp()),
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