package get;

import java.util.List;

public class QuestionDTO 
{
    private Long id;
    private Long points;
    private String text; // Para MATCHING, esto puede ser la instrucción (Ej. "Relaciona las siguientes columnas")
    private QuestionType type; 
    
	
	private String urlImage;
	private String base64Image;
	
    private List<OptionDTO> options; // Irá vacío si es OPEN_ENDED o MATCHING
    private List<MatchPairDTO> matchPairs; // NUEVO: Lista de pares para MATCHING

    // Getters y Setters...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
	
    public Long getPoints() { return points; }
    public void setPoints(Long points) { this.points = points; }
    
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    
    public QuestionType getType() { return type; }
    public void setType(QuestionType type) { this.type = type; }
    
    public List<OptionDTO> getOptions() { return options; }
    public void setOptions(List<OptionDTO> options) { this.options = options; }
    
    // NUEVOS GETTERS Y SETTERS
    public List<MatchPairDTO> getMatchPairs() { return matchPairs; }
    public void setMatchPairs(List<MatchPairDTO> matchPairs) { this.matchPairs = matchPairs; }
	
	// ¡NUEVOS GETTERS Y SETTERS PARA LA IMAGEN!
    public String getBase64Image() { return base64Image; }
    public void setBase64Image(String base64Image) { this.base64Image = base64Image; }
	
	
	// ¡NUEVOS GETTERS Y SETTERS PARA LA IMAGEN!
    public String getUrlImage() { return urlImage; }
    public void setUrlImage(String urlImage) { this.urlImage = urlImage; }
}