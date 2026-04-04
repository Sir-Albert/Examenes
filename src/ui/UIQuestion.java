package ui;

import get.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections; // Importante para revolver las respuestas
import java.util.Vector;
import java.awt.event.*;
import javax.swing.event.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;

public class UIQuestion extends JPanel implements ActionListener, FocusListener
{
    private App app;
    private Font fontTitle;
    private Font fontOptions;
    private JLabel question_text;
    private GridBagConstraints gbc;
	
    private int estado = 0; // 0 = Default, 1 = Marcado, 2 = Completado
	private JButton btn;
	
	// Componentes Dinámicos
	private JScrollPane scrollPane;
	private JTextArea textArea;
	private ButtonGroup buttonGroup;
	// Para guardar los ComboBoxes si en el futuro necesitas validar las respuestas
	private List<JComboBox<String>> matchingComboBoxes; 
	
    // BOTONES INFERIORES
    private JButton btnAnterior;
    private JButton btnMarcar;
    private JButton btnCompleta;
    private JButton btnSiguiente;
	
    public UIQuestion(App app, QuestionDTO questionDTO)
    {
        super();
        this.app = app;
        setLayout(new GridBagLayout());
        gbc = new GridBagConstraints();

        // Configuración base de GridBagConstraints
        gbc.insets = new Insets(10, 10, 10, 10); // Márgenes
        fontTitle = new Font("Nuevo", Font.BOLD, 24);
        fontOptions = new Font("Nuevo", Font.PLAIN, 18);
        
        // ==========================================
        // 1. TEXTO DE LA PREGUNTA (Instrucción General)
        // ==========================================
        gbc.gridy = 0; 
        gbc.gridx = 0; 
        gbc.gridwidth = 1; 
        gbc.weightx = 1.0; 
        gbc.anchor = GridBagConstraints.NORTHWEST; 
        gbc.fill = GridBagConstraints.HORIZONTAL;

        question_text = new JLabel("<html>" + questionDTO.getText() + "</html>");
        question_text.setFont(fontTitle);
        add(question_text, gbc);
        
        // ==========================================
        // 2. CONTENIDO DINÁMICO SEGÚN EL TIPO
        // ==========================================
        gbc.gridy++; 
        
        if (questionDTO.getType() == QuestionType.OPEN_ENDED) 
		{
            
            // --- PREGUNTA ABIERTA ---
            textArea = new JTextArea(10, 30); 
            textArea.setFont(fontOptions);
            textArea.setLineWrap(true);       
            textArea.setWrapStyleWord(true);  
            
            scrollPane = new JScrollPane(textArea);
            
            gbc.weighty = 1.0; 
            gbc.fill = GridBagConstraints.BOTH; 
            add(scrollPane, gbc);
            
        } 
		else if (questionDTO.getType() == QuestionType.MULTIPLE_CHOICE) 
		{
            
            // --- OPCIÓN MÚLTIPLE ---
            buttonGroup = new ButtonGroup(); 
            List<OptionDTO> options = questionDTO.getOptions();
            
            gbc.weighty = 0.0; 
            
            if (options != null) {
                for (OptionDTO option : options) {
                    JRadioButton rb = new JRadioButton(option.getText());
                    rb.setFont(fontOptions);
					rb.setFocusPainted(false);
					
					rb.addMouseListener(new java.awt.event.MouseAdapter() {
						public void mouseExited(java.awt.event.MouseEvent evt) { rb.setBackground(UIManager.getColor("RadioButton.background")); }	
						public void mouseEntered(java.awt.event.MouseEvent evt) { rb.setBackground(new Color(230,230,230)); }	
					});				
					
                    buttonGroup.add(rb); 
                    add(rb, gbc);        
                    gbc.gridy++; 
                }
            }
            
            gbc.weighty = 1.0; 
            add(new JPanel(), gbc);
            
        } 
		else if (questionDTO.getType() == QuestionType.MATCHING) 
		{
            
            // --- RELACIÓN DE COLUMNAS (MATCHING) ---
            List<MatchPairDTO> matchPairs = questionDTO.getMatchPairs();
            matchingComboBoxes = new ArrayList<>();
            
            if (matchPairs != null && !matchPairs.isEmpty()) 
			{
                // 1. Recolectar todas las respuestas y desordenarlas
                Vector<String> respuestasDesordenadas = new Vector<>();
                respuestasDesordenadas.add("Seleccione una opción..."); // Opción nula por defecto
                
                List<String> respuestasTemporales = new ArrayList<>();
                for (MatchPairDTO pair : matchPairs) {
                    respuestasTemporales.add(pair.getAnswer());
                }
                Collections.shuffle(respuestasTemporales); // Revolver respuestas
                respuestasDesordenadas.addAll(respuestasTemporales);
                
                // 2. Crear un sub-panel para poner las dos columnas alineadas
                JPanel pnlColumnas = new JPanel(new GridBagLayout());
                GridBagConstraints gbcCol = new GridBagConstraints();
                gbcCol.insets = new Insets(10, 10, 10, 10);
                gbcCol.fill = GridBagConstraints.HORIZONTAL;
                gbcCol.anchor = GridBagConstraints.WEST;
                
                for (int i = 0; i < matchPairs.size(); i++) {
                    MatchPairDTO pair = matchPairs.get(i);
                    
                    // Columna 1: Enunciado (Statement)
                    gbcCol.gridx = 0;
                    gbcCol.gridy = i;
                    gbcCol.weightx = 0.7; // Ocupa el 50% del ancho
                    JLabel lblStatement = new JLabel("<html>"+Integer.toString(i+1)+". " + pair.getStatement() + "</html>");
                    lblStatement.setFont(fontOptions);
                    pnlColumnas.add(lblStatement, gbcCol);
                    
                    // Columna 2: Respuestas (ComboBox)
                    gbcCol.gridx = 1;
                    gbcCol.gridy = i;
                    gbcCol.weightx = 0.3; // Ocupa el otro 50%
                    JComboBox<String> comboBox = new JComboBox<>(respuestasDesordenadas);
                    comboBox.setFont(fontOptions);
                    pnlColumnas.add(comboBox, gbcCol);
                    
                    // Guardamos la referencia por si ocupas evaluar la respuesta luego
                    matchingComboBoxes.add(comboBox);
                }
                
                // Agregamos el subpanel al diseño principal
                gbc.weighty = 0.0;
                add(pnlColumnas, gbc);
            }
            
            // Truco visual para empujar todo hacia arriba
            gbc.gridy++;
            gbc.weighty = 1.0; 
            add(new JPanel(), gbc);
        }

        // ==========================================
        // 3. BARRA DE BOTONES INFERIOR
        // ==========================================
        gbc.gridy++; 
        gbc.weighty = 0.0; 
        gbc.fill = GridBagConstraints.HORIZONTAL; 
        
        JPanel panelBotonesInferiores = new JPanel(new BorderLayout());
        
        btnAnterior = new CustomButton("Anterior", new Font("Arial", Font.BOLD, 16), new Color(223, 151, 23), new Color(255, 180, 50), new Color(180, 120, 10));
        btnMarcar = new CustomButton("Marcar", new Font("Arial", Font.BOLD, 16), new Color(223, 151, 23), new Color(255, 180, 50), new Color(180, 120, 10));
        btnCompleta = new CustomButton("Completa", new Font("Arial", Font.BOLD, 16), new Color(223, 151, 23), new Color(255, 180, 50), new Color(180, 120, 10));
        btnSiguiente = new CustomButton("Siguiente", new Font("Arial", Font.BOLD, 16), new Color(223, 151, 23), new Color(255, 180, 50), new Color(180, 120, 10));
        
        // Lógica de estados para Marcar y Completar
        btnMarcar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (estado == 1) { estado = 0; } else { estado = 1; }
                actualizarColorBotonIzquierdo();
            }
        });

        btnCompleta.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (estado == 2) { estado = 0; } else { estado = 2; }
                actualizarColorBotonIzquierdo();
            }
        });

        JPanel panelCentro = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        panelCentro.add(btnMarcar);
        panelCentro.add(btnCompleta);
        
        panelBotonesInferiores.add(btnAnterior, BorderLayout.WEST);   
        panelBotonesInferiores.add(panelCentro, BorderLayout.CENTER); 
        panelBotonesInferiores.add(btnSiguiente, BorderLayout.EAST);  
        
        add(panelBotonesInferiores, gbc);
    }
	
	public void setButton(JButton btn){	this.btn = btn;}
	public JButton getButton(){	return btn;}
	
    public JButton getBtnAnterior() { return btnAnterior; }
    public JButton getBtnMarcar() { return btnMarcar; }
    public JButton getBtnCompleta() { return btnCompleta; }
    public JButton getBtnSiguiente() { return btnSiguiente; }
    
    // ==========================================
    // ACTUALIZAR ESTADO DEL BOTÓN
    // ==========================================
    private void actualizarColorBotonIzquierdo() 
    {
        if (this.btn != null && this.btn instanceof CustomButton) 
        {
            CustomButton customBtn = (CustomButton) this.btn;
            
            if (estado == 2) {
                customBtn.setColors(Color.GREEN, new Color(150, 255, 150), new Color(0, 200, 0));
            } else if (estado == 1) {
                customBtn.setColors(Color.YELLOW, new Color(255, 255, 150), new Color(255, 200, 0));
            } else {
                customBtn.restoreColors();
            }
            
            customBtn.setOpaque(true);
            customBtn.repaint();
        }
    }

    public void defaultFocus()
    {
        setVisible(false);
        setVisible(true);	
    }	
   
    @Override
    public void actionPerformed(ActionEvent e) {}
    public void focusGained(FocusEvent e) {}
    public void focusLost(FocusEvent e) {}
}

