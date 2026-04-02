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
	
	
	private JButton btn;
	//OPEN_ENDED
	private JScrollPane scrollPane;
	private JTextArea textArea;
	//MULTIPLE_CHOICE
	private ButtonGroup buttonGroup;
	
	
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
        gbc.gridy = 0; // Fila 0
        gbc.gridx = 0; // Columna 0
        gbc.gridwidth = 1; 
        gbc.weightx = 1.0; // Ocupar todo el ancho disponible
        gbc.anchor = GridBagConstraints.NORTHWEST; // Alinear arriba a la izquierda
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Usamos etiquetas HTML para que el texto haga salto de línea si es muy largo
        question_text = new JLabel("<html>" + questionDTO.getText() + "</html>");
		//question_text.setBackground(Color.GRAY);
		//question_text.setOpaque(true);
        question_text.setFont(fontTitle);
        add(question_text, gbc);
        
        // ==========================================
        // 2. CONTENIDO DINÁMICO SEGÚN EL TIPO
        // ==========================================
        gbc.gridy++; // Pasamos a la siguiente fila debajo de la pregunta
        
        if (questionDTO.getType() == QuestionType.OPEN_ENDED) {
            
            // --- PREGUNTA ABIERTA ---
            textArea = new JTextArea(10, 30); // 10 filas visibles de altura sugerida
            textArea.setFont(fontOptions);
            textArea.setLineWrap(true);       // Salto de línea automático
            textArea.setWrapStyleWord(true);  // No cortar palabras a la mitad
            
            scrollPane = new JScrollPane(textArea);
            
            // Queremos que el área de texto ocupe todo el espacio sobrante hacia abajo
            gbc.weighty = 1.0; 
            gbc.fill = GridBagConstraints.BOTH; 
            
            add(scrollPane, gbc);
            
        } else if (questionDTO.getType() == QuestionType.MULTIPLE_CHOICE) {
            
            // --- OPCIÓN MÚLTIPLE ---
            buttonGroup = new ButtonGroup(); // Garantiza que solo 1 se seleccione
            List<OptionDTO> options = questionDTO.getOptions();
            
            gbc.weighty = 0.0; // Los radio buttons no deben estirarse verticalmente
            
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
							rb.setBackground(new Color(226,226,226)); 
						}	
					});
					
					
					
					//rb.setIcon(new MyCircleIcon(50));
                    
                    buttonGroup.add(rb); // Añadir al grupo lógico
                    add(rb, gbc);        // Añadir a la interfaz visual
                    
                    gbc.gridy++; // Bajar una fila para el siguiente radio button
                }
            }
            
            // Truco visual: Añadir un panel invisible al final para empujar las opciones hacia arriba
            gbc.weighty = 1.0;
            add(new JPanel(), gbc);
        }
    }
	
	public void setButton(JButton btn){	this.btn = btn;}
	public JButton getButton(){	return btn;}
	
    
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