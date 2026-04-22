package cliente.ui;
import data.exam.*;
import data.submission.*;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections; // Importante para revolver las respuestas
import java.util.Vector;
import java.awt.event.*;
import javax.swing.event.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.util.Map; // ¡NUEVO!
import java.util.HashMap; // ¡NUEVO!
import java.util.Base64; // ¡NUEVO! Necesario para decodificar la imagen

import java.util.concurrent.*;

//REVISAR
/*
	addActionListener
	y addDocumentListener
*/


public class UIQuestion extends JPanel implements ActionListener, FocusListener
{
    private App app;
    private Font fontTitle;
    private Font fontOptions;
    private JLabel question_text;
    private GridBagConstraints gbc;
	private AnswerDTO answer;
	private QuestionType type;
    private Long id;
	
    private int estado = 0; // 0 = Default, 1 = Marcado, 2 = Completado
	private JButton btn;
	
	// Componentes Dinámicos
	private JScrollPane scrollPane;
	private JTextArea textArea;
	private ButtonGroup buttonGroup;
	// Para guardar los ComboBoxes si en el futuro necesitas validar las respuestas
	private List<JComboBox<String>> matchingComboBoxes; 
	
	
	private Map<Long, JRadioButton> radioButtonsMap;
    private Map<Long, JComboBox<String>> matchingComboBoxesMap;
	
    // BOTONES INFERIORES
    private JButton btnAnterior;
    private JButton btnMarcar;
    private JButton btnCompleta;
    private JButton btnSiguiente;
	private Exchanger<String> exchanger;
	private javax.swing.Timer inactivityTimer;
	
    public UIQuestion(App app, QuestionDTO questionDTO,Exchanger<String> exchanger)
    {
        super();
        this.app = app;
		this.exchanger = exchanger;
        setLayout(new GridBagLayout());
        gbc = new GridBagConstraints();

		// ¡INICIALIZAR RESPUESTA!
		this.id = questionDTO.getId();
        this.answer = new AnswerDTO();
        this.answer.setQuestionId(questionDTO.getId()); // Asumiendo que existe getId()
		this.type = questionDTO.getType();

        // Configuración base de GridBagConstraints
        gbc.insets = new Insets(5, 5, 5, 5); // Márgenes
        fontTitle = new Font("Nuevo", Font.BOLD, 24);
        fontOptions = new Font("Nuevo", Font.PLAIN, 18);
        // ==========================================
		// 0. PUNTAJE DE LA PREGUNTA (Superior Derecha)
		// ==========================================
		gbc.gridy = 0; 
		gbc.gridx = 0; 
		gbc.gridwidth = 1; 
		gbc.weightx = 1.0; 
		gbc.anchor = GridBagConstraints.NORTHWEST; // Anclar a la esquina superior derecha
		gbc.fill = GridBagConstraints.NONE;

		// Obtener los puntos (si es nulo, mostrar 0)
		Double pts = questionDTO.getPoints();
		JLabel pointsLabel = new JLabel("Puntos: " + (pts != null ? pts : 0));
		pointsLabel.setFont(new Font("SansSerif", Font.ITALIC, 16));
		pointsLabel.setBorder(new EmptyBorder(5, 15, 5, 15));
		pointsLabel.setForeground(Color.GRAY);
		if(this.type != QuestionType.INFO)
			add(pointsLabel, gbc);

		// ==========================================
		// 1. TEXTO DE LA PREGUNTA
		// ==========================================
		gbc.gridy = 1; // Bajamos a la siguiente fila para el texto
		gbc.gridx = 0; 
		gbc.anchor = GridBagConstraints.NORTHWEST; 
		gbc.fill = GridBagConstraints.HORIZONTAL;

		question_text = new JLabel("<html>" + questionDTO.getText() + "</html>");
		question_text.setFont(fontTitle);
		add(question_text, gbc);
        // ==========================================
        // ¡NUEVO! IMAGEN DE LA PREGUNTA (Si existe)
        // ==========================================
        String base64Img = questionDTO.getBase64Image();
        if (base64Img != null && !base64Img.trim().isEmpty()) 
        {
			/*
			try {
                // Si el base64 viene de un origen web, a veces trae el prefijo "data:image/png;base64,"
                // Necesitamos quitarlo antes de decodificar.
                if (base64Img.contains(",")) {
                    base64Img = base64Img.split(",")[1];
                }
                
                // Decodificamos el string a un arreglo de bytes
                byte[] imageBytes = Base64.getDecoder().decode(base64Img);
                
                // 1. Creamos el ícono original a partir de los bytes
                ImageIcon originalIcon = new ImageIcon(imageBytes);
                
                // 2. Calculamos el 50% de sus dimensiones originales
                int newWidth = originalIcon.getIconWidth() / 2;
                int newHeight = originalIcon.getIconHeight() / 2;
                
                // 3. Escalamos la imagen (usando SCALE_SMOOTH para no perder tanta calidad)
                Image scaledImage = originalIcon.getImage().getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
                
                // 4. Creamos el nuevo ImageIcon con la imagen escalada y lo metemos en el JLabel
                ImageIcon scaledIcon = new ImageIcon(scaledImage);
                JLabel imageLabel = new JLabel(scaledIcon);
                
                // Movemos una fila hacia abajo y lo agregamos
                gbc.gridy++; 
                add(imageLabel, gbc);
                
            } 
			catch (Exception ex) 
			{
                System.out.println("Error decodificando y escalando la imagen Base64: " + ex.getMessage());
            }*/
			try 
			{
                // Quitar el prefijo de web si existe
                if (base64Img.contains(",")) {
                    base64Img = base64Img.split(",")[1];
                }
                
                // Decodificamos el string a un arreglo de bytes
                byte[] imageBytes = Base64.getDecoder().decode(base64Img);
                
                // 1. Creamos el ícono original y obtenemos la imagen base
                ImageIcon originalIcon = new ImageIcon(imageBytes);
                Image originalImage = originalIcon.getImage();
                
                // 2. Creamos un JLabel vacío por ahora (se llenará cuando el panel tome su tamaño)
                JLabel imageLabel = new JLabel();
                
                // 3. Agregamos un ComponentListener a la clase actual (UIQuestion)
                this.addComponentListener(new java.awt.event.ComponentAdapter() {
                    @Override
                    public void componentResized(java.awt.event.ComponentEvent evt) {
                        // Obtenemos la altura actual del UIQuestion
                        int panelHeight = UIQuestion.this.getHeight();
                        
                        // Solo escalamos si el panel ya tiene un tamaño válido (mayor a 0)
                        if (panelHeight > 0) {
                            // Calculamos el 30% de la altura del panel
							int targetHeight = (int) (panelHeight * 0.30);
							if(questionDTO.getRatio()!=null)
								targetHeight = (int) (panelHeight * questionDTO.getRatio());
                            
                            int originalWidth = originalIcon.getIconWidth();
                            int originalHeight = originalIcon.getIconHeight();
                            
                            // Validar que la imagen original tenga altura para evitar dividir entre cero
                            if (originalHeight > 0 && targetHeight > 0) {
                                // Calculamos el nuevo ancho manteniendo la proporción (aspect ratio)
                                int targetWidth = (originalWidth * targetHeight) / originalHeight;
                                
                                // Escalamos usando la imagen original siempre (para no perder calidad)
                                Image scaledImage = originalImage.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
                                imageLabel.setIcon(new ImageIcon(scaledImage));
                            }
                        }
                    }
                });
                
                // Movemos una fila hacia abajo y agregamos el JLabel al layout
                gbc.gridy++; 
                add(imageLabel, gbc);
                
            } catch (Exception ex) {
                System.out.println("Error decodificando y escalando la imagen Base64: " + ex.getMessage());
            }
        }
        
        // ==========================================
        // 2. CONTENIDO DINÁMICO SEGÚN EL TIPO
        // ==========================================
        gbc.gridy++;
		
        
        if (questionDTO.getType() == QuestionType.OPEN_ENDED) 
		{
			// Configurar el Timer: 5000ms = 5 segundos
			inactivityTimer = new javax.swing.Timer(2500, e -> {
				//System.out.println("El usuario no ha editado por 5 segundos. Guardando estado...");
				// Aquí puedes llamar a tu lógica de guardado o validación
				actualizarRespuestaAbierta(); 
				
			});
			inactivityTimer.setRepeats(false); // Importante: que solo se ejecute una vez al expirar
            // --- PREGUNTA ABIERTA ---
            textArea = new JTextArea(10, 30); 
            textArea.setFont(fontOptions);
			textArea.setTabSize(4);
            textArea.setLineWrap(true);       
            textArea.setWrapStyleWord(true);  
			
			// ¡NUEVO! Escuchar cada vez que el usuario teclea algo
            textArea.getDocument().addDocumentListener(new DocumentListener() {
                public void changedUpdate(DocumentEvent e) { reiniciarTimer(); }
                public void removeUpdate(DocumentEvent e) { reiniciarTimer(); }
                public void insertUpdate(DocumentEvent e) { reiniciarTimer(); }
				
				private void reiniciarTimer() {
					if (inactivityTimer.isRunning()) {
						inactivityTimer.restart(); // Si ya estaba contando, vuelve a empezar
					} else {
						inactivityTimer.start(); // Si estaba detenido, inicia el conteo
					}
				}
            });
            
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
			Collections.shuffle(options); // Revolver respuestas
			
			radioButtonsMap = new HashMap<>(); // ¡NUEVO! Inicializar mapa
            
            gbc.weighty = 0.0; 
            
            if (options != null) {
				int i = 0;
                for (OptionDTO option : options) {
                    JRadioButton rb = new JRadioButton(Character.toString(i+'a')+". "+option.getText());
                    rb.setFont(fontOptions);
					rb.setFocusPainted(false);
					
					rb.addMouseListener(new java.awt.event.MouseAdapter() {
						public void mouseExited(java.awt.event.MouseEvent evt) { rb.setBackground(UIManager.getColor("RadioButton.background")); }	
						public void mouseEntered(java.awt.event.MouseEvent evt) { rb.setBackground(new Color(230,230,230)); }	
					});				
					// ¡NUEVO! Escuchar cuando se selecciona esta opción
                    rb.addActionListener(e -> {
                        answer.setSelectedOptionId(option.getId()); // Asumiendo que OptionDTO tiene getId()
                        //System.out.println(answer.toString());						
						sendAnswer(answer.toString());
                    });
                    buttonGroup.add(rb); 
                    add(rb, gbc);   
					radioButtonsMap.put(option.getId(), rb); // ¡NUEVO! Guardar en el mapa     
                    gbc.gridy++; 
					i++;
                }
            }
            
            gbc.weighty = 1.0; 
            add(new JPanel(), gbc);
            
        } 
		else if (questionDTO.getType() == QuestionType.MATCHING) 
		{
            // --- RELACIÓN DE COLUMNAS (MATCHING) ---
            List<MatchPairDTO> matchPairs = questionDTO.getMatchPairs();
            // ¡NUEVO! Obtener las respuestas desvinculadas directamente del DTO
            List<String> possibleAnswers = questionDTO.getPossibleAnswers(); 
            
            matchingComboBoxes = new ArrayList<>();
			matchingComboBoxesMap = new HashMap<>();
            answer.setMatchingResponses(new HashMap<>());
            
            if (matchPairs != null && !matchPairs.isEmpty() && possibleAnswers != null) 
			{
                // 1. Preparar las opciones del ComboBox
                Vector<String> opcionesComboBox = new Vector<>();
                opcionesComboBox.add("Seleccione una opción...");
                
                // Opcional: Revolver las respuestas en el cliente si el backend no lo hizo
                List<String> respuestasTemporales = new ArrayList<>(possibleAnswers);
                Collections.shuffle(respuestasTemporales); 
                opcionesComboBox.addAll(respuestasTemporales);
                
                // 2. Crear el panel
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
                    gbcCol.weightx = 0.7; 
                    JLabel lblStatement = new JLabel("<html>"+Character.toString(i+'a')+". " + pair.getStatement() + "</html>");
                    lblStatement.setFont(fontOptions);
                    pnlColumnas.add(lblStatement, gbcCol);
                    
                    // Columna 2: Respuestas (ComboBox)
                    gbcCol.gridx = 1;
                    gbcCol.gridy = i;
                    gbcCol.weightx = 0.3; 
                    JComboBox<String> comboBox = new JComboBox<>(opcionesComboBox);
                    comboBox.setFont(fontOptions);
					
                    comboBox.addActionListener(e -> {
                        String seleccion = (String) comboBox.getSelectedItem();
                        
                        if (seleccion != null && !seleccion.equals("Seleccione una opción...")) {
                            answer.getMatchingResponses().put(pair.getId(), seleccion); 
                        } else {
                            answer.getMatchingResponses().remove(pair.getId()); 
                        }
						sendAnswer(answer.toString());
                    });
					
                    pnlColumnas.add(comboBox, gbcCol);
                    matchingComboBoxes.add(comboBox);
					matchingComboBoxesMap.put(pair.getId(), comboBox); 
                }
                gbc.weighty = 0.0;
                add(pnlColumnas, gbc);
            }
            
            gbc.gridy++;
            gbc.weighty = 1.0; 
            add(new JPanel(), gbc);
        }
		else if (questionDTO.getType() == QuestionType.INFO) 
		{
            // --- TIPO INFORMATIVO ---
            // No agregamos componentes de interacción.
            // Ponemos un panel invisible con peso para que el texto/imagen se queden arriba.
            gbc.weighty = 1.0;
            add(new JPanel(), gbc);
        }		
	}
	
	

	private void actualizarRespuestaAbierta() {
		answer.setTextResponse(textArea.getText());
		//System.out.println(answer.toString());					
		sendAnswer(answer.toString());
	}
	
	public void deshabilitarUI()
	{
		if(btn!=null)
			btn.setEnabled(false);
		if(matchingComboBoxes!=null)
		{
			for(JComboBox comboBox:matchingComboBoxes)
			{
				comboBox.setEnabled(false);
			}
		}
		if(radioButtonsMap!=null)
		{
			for(JRadioButton rb: radioButtonsMap.values())
				rb.setEnabled(false);
		}
		if(textArea!=null)
			textArea.setEnabled(false);
			
	}
	
	
	private void sendAnswer(String ans)
	{		
		try 
		{
			//INTERCAMBIAR BUFFER VACIO POR BUFFER CON ALGO.
			ans = new String("ANSWER,"+ans);
			String blank = exchanger.exchange(ans);
		} 
		catch(InterruptedException exc) {
			System.out.println(exc);
		}		
	}
	
	public void cargarRespuesta(AnswerDTO respuestaGuardada) 
    {
        if (respuestaGuardada == null) return;

        // Validación de seguridad: Asegurarnos de que el DTO corresponde a esta pregunta
        if (!this.answer.getQuestionId().equals(respuestaGuardada.getQuestionId())) return;

        // Actualizar el DTO interno de esta clase
        this.answer = respuestaGuardada;

        // Restaurar estado visual según el tipo de pregunta
        if (type == QuestionType.OPEN_ENDED) 
        {
            if (textArea != null && respuestaGuardada.getTextResponse() != null) {
                textArea.setText(respuestaGuardada.getTextResponse());
            }
        } 
        else if (type == QuestionType.MULTIPLE_CHOICE) 
        {
            Long selectedId = respuestaGuardada.getSelectedOptionId();
            if (selectedId != null && radioButtonsMap != null && radioButtonsMap.containsKey(selectedId)) {
                // Selecciona visualmente el JRadioButton correspondiente
                radioButtonsMap.get(selectedId).setSelected(true);
            }
        } 
        else if (type == QuestionType.MATCHING) 
        {
            Map<Long, String> savedMatching = respuestaGuardada.getMatchingResponses();
            if (savedMatching != null && matchingComboBoxesMap != null) {
                
                // Iterar sobre las respuestas guardadas e inyectarlas en sus ComboBox correspondientes
                for (Map.Entry<Long, String> entry : savedMatching.entrySet()) {
                    Long matchPairId = entry.getKey();
                    String seleccionTexto = entry.getValue();

                    if (matchingComboBoxesMap.containsKey(matchPairId)) {
                        matchingComboBoxesMap.get(matchPairId).setSelectedItem(seleccionTexto);
                    }
                }
            }
        }
    }
	
    public QuestionType getType() { return type; }
	public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
	public void setButton(JButton btn){ this.btn = btn; }
    public JButton getButton(){ return btn; }
    
    // ==========================================
    // ¡NUEVOS MÉTODOS PÚBLICOS PARA EL ESTADO!
    // ==========================================
    public void alternarMarcar() 
	{
        if (estado == 1) { estado = 0; } else { estado = 1; }
        actualizarColorBotonIzquierdo();
    }

    public void alternarCompletar() 
	{
        if (estado == 2) { estado = 0; } else { estado = 2; }
        actualizarColorBotonIzquierdo();
    }
    
    // ==========================================
    // ACTUALIZAR ESTADO DEL BOTÓN
    // ==========================================
    private void actualizarColorBotonIzquierdo() 
    {
        if (this.btn != null && this.btn instanceof CustomButton) 
        {
            CustomButton customBtn = (CustomButton) this.btn;
            
            if (estado == 2) {
                customBtn.setColors( new Color(70, 255, 70), new Color(57, 204, 57), new Color(170, 200, 170));
            } else if (estado == 1) {
                customBtn.setColors(new Color(255, 255, 70), new Color(224, 224, 62), new Color(255, 255, 170));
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

