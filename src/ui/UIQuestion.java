package ui;

import get.*;
import java.util.List;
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
	
    //private boolean[] estados;
	// Reemplaza 'private boolean[] estados;' por esto:
    private int estado = 0; // 0 = Default, 1 = Marcado, 2 = Completado
	private JButton btn;
	//OPEN_ENDED
	private JScrollPane scrollPane;
	private JTextArea textArea;
	//MULTIPLE_CHOICE
	private ButtonGroup buttonGroup;
	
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
        // 1. TEXTO DE LA PREGUNTA (Común para ambas)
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
        
        if (questionDTO.getType() == QuestionType.OPEN_ENDED) {
            
            // --- PREGUNTA ABIERTA ---
            textArea = new JTextArea(10, 30); 
            textArea.setFont(fontOptions);
            textArea.setLineWrap(true);       
            textArea.setWrapStyleWord(true);  
            
            scrollPane = new JScrollPane(textArea);
            
            gbc.weighty = 1.0; 
            gbc.fill = GridBagConstraints.BOTH; 
            
            add(scrollPane, gbc);
            
        } else if (questionDTO.getType() == QuestionType.MULTIPLE_CHOICE) {
            
            // --- OPCIÓN MÚLTIPLE ---
            buttonGroup = new ButtonGroup(); 
            List<OptionDTO> options = questionDTO.getOptions();
            
            gbc.weighty = 0.0; 
            
            if (options != null) {
                for (OptionDTO option : options) {
                    JRadioButton rb = new JRadioButton(option.getText());
                    rb.setFont(fontOptions);
					
					rb.setFocusPainted(false);
					
					rb.addMouseListener(new java.awt.event.MouseAdapter() 
					{
						public void mouseExited(java.awt.event.MouseEvent evt) {
							rb.setBackground(UIManager.getColor("RadioButton.background")); 
						}	
						public void mouseEntered(java.awt.event.MouseEvent evt) {
							rb.setBackground(new Color(230,230,230)); 
						}	
					});				
					
                    buttonGroup.add(rb); 
                    add(rb, gbc);        
                    
                    gbc.gridy++; 
                }
            }
            
            // Truco visual para empujar las opciones hacia arriba
            gbc.weighty = 1.0; 
            add(new JPanel(), gbc);
        }

        // ==========================================
        // 3. BARRA DE BOTONES INFERIOR (Modificado)
        // ==========================================
        gbc.gridy++; 
        gbc.weighty = 0.0; 
        // Es vital que el panel inferior pueda estirarse a lo ancho
        gbc.fill = GridBagConstraints.HORIZONTAL; 
        
        // Usamos BorderLayout para posicionar en extremos y centro
        JPanel panelBotonesInferiores = new JPanel(new BorderLayout());
        
        btnAnterior = new CustomButton("Anterior",new Font("Arial", Font.BOLD, 20),new Color(223,151,23),new Color(223,178,104),new Color(221,191,108));
        btnMarcar = new CustomButton("Marcar",new Font("Arial", Font.BOLD, 20),new Color(223,151,23),new Color(223,178,104),new Color(221,191,108));
        btnCompleta = new CustomButton("Completar",new Font("Arial", Font.BOLD, 20),new Color(223,151,23),new Color(223,178,104),new Color(221,191,108));
        btnSiguiente = new CustomButton("Siguiente",new Font("Arial", Font.BOLD, 20),new Color(223,151,23),new Color(223,178,104),new Color(221,191,108));
        
		
		/*
		// ... (código donde inicializas btnAnterior, btnMarcar, etc.) ...
        btnAnterior = new CustomButton("Anterior", new Font("Arial", Font.BOLD, 16), new Color(0, 114, 62), new Color(0, 150, 80), new Color(0, 80, 40));
        btnMarcar = new CustomButton("Marcar", new Font("Arial", Font.BOLD, 16), new Color(223, 151, 23), new Color(255, 180, 50), new Color(180, 120, 10));
        btnCompleta = new CustomButton("Completa", new Font("Arial", Font.BOLD, 16), new Color(0, 114, 62), new Color(0, 150, 80), new Color(0, 80, 40));
        btnSiguiente = new CustomButton("Siguiente", new Font("Arial", Font.BOLD, 16), new Color(0, 114, 62), new Color(0, 150, 80), new Color(0, 80, 40));
		*/
		// ==========================================
        // NUEVA LÓGICA DE ESTADOS (Con Entero)
        // ==========================================
        
        btnMarcar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Si ya estaba marcado (1), lo regresamos a default (0). Si no, lo marcamos (1).
                if (estado == 1) {
                    estado = 0;
                } else {
                    estado = 1;
                }
                actualizarColorBotonIzquierdo();
            }
        });

        btnCompleta.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Si ya estaba completado (2), lo regresamos a default (0). Si no, lo completamos (2).
                if (estado == 2) {
                    estado = 0;
                } else {
                    estado = 2;
                }
                actualizarColorBotonIzquierdo();
            }
        });
		
		
		
        // Sub-panel para mantener unidos a los dos botones del medio
        JPanel panelCentro = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        panelCentro.add(btnMarcar);
        panelCentro.add(btnCompleta);
        
        // Asignamos las posiciones cardinales
        panelBotonesInferiores.add(btnAnterior, BorderLayout.WEST);   // Extremo Izquierdo
        panelBotonesInferiores.add(panelCentro, BorderLayout.CENTER); // Medio / Centrado
        panelBotonesInferiores.add(btnSiguiente, BorderLayout.EAST);  // Extremo Derecho
        
        add(panelBotonesInferiores, gbc);
    }
	
	public void setButton(JButton btn){	this.btn = btn;}
	public JButton getButton(){	return btn;}
	
    public JButton getBtnAnterior() { return btnAnterior; }
    public JButton getBtnMarcar() { return btnMarcar; }
    public JButton getBtnCompleta() { return btnCompleta; }
    public JButton getBtnSiguiente() { return btnSiguiente; }
    
    public void defaultFocus()
    {
        setVisible(false);
        setVisible(true);	
    }	
   
    @Override
    public void actionPerformed(ActionEvent e) {}
    
    public void focusGained(FocusEvent e) {}
    
    public void focusLost(FocusEvent e) {}
	
	// ==========================================
    // MÉTODO PARA ACTUALIZAR EL BOTÓN DEL PANEL IZQUIERDO
    // ==========================================
    private void actualizarColorBotonIzquierdo() 
    {
        // Nos aseguramos de que el botón exista y sea un CustomButton
        if (this.btn != null && this.btn instanceof CustomButton) 
        {
            CustomButton customBtn = (CustomButton) this.btn;
            
            // Estado 2: Completado (Verde)
            if (estado == 2) {
                customBtn.setColors(Color.GREEN, new Color(150, 255, 150), new Color(0, 200, 0));
            } 
            // Estado 1: Marcado (Amarillo)
            else if (estado == 1) {
                customBtn.setColors(Color.YELLOW, new Color(255, 255, 150), new Color(255, 200, 0));
            } 
            // Estado 0: Default (Restaura a su color original)
            else {
                customBtn.restoreColors();
            }
            
            customBtn.setOpaque(true);
            customBtn.repaint();
        }
    }
}

class MyCircleIcon implements Icon 
{
    private int size;
    public MyCircleIcon(int size) { this.size = size; }
    
    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2d = (Graphics2D) g;
		g2d.setColor(Color.BLACK);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.drawOval(x, y, size, size); // Draw the custom-sized circle
    }
    @Override
    public int getIconWidth() { return size; }
    @Override
    public int getIconHeight() { return size; }
}