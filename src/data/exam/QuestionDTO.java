package data.exam;

import java.util.List;

public class QuestionDTO 
{
    private Long id;
    private Double points; // Atributo para el valor de la pregunta
    private String text; 
    private QuestionType type; 
    
    private String urlImage;
    private String base64Image;
    private Double ratio;
    
    private List<OptionDTO> options; 
    private List<MatchPairDTO> matchPairs; 
	
	// ¡NUEVO! Lista independiente para las respuestas de relacionar
    private List<String> possibleAnswers;


	public List<String> getPossibleAnswers() { return possibleAnswers; }
    public void setPossibleAnswers(List<String> possibleAnswers) { this.possibleAnswers = possibleAnswers; }
    // Getters y Setters actualizados
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
	
    public Double getPoints() { return points; }
    public void setPoints(Double points) { this.points = points; }
    
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    
    public QuestionType getType() { return type; }
    public void setType(QuestionType type) { this.type = type; }
    
    public List<OptionDTO> getOptions() { return options; }
    public void setOptions(List<OptionDTO> options) { this.options = options; }
    
    public List<MatchPairDTO> getMatchPairs() { return matchPairs; }
    public void setMatchPairs(List<MatchPairDTO> matchPairs) { this.matchPairs = matchPairs; }
	
    public String getBase64Image() { return base64Image; }
    public void setBase64Image(String base64Image) { this.base64Image = base64Image; }
	
    public String getUrlImage() { return urlImage; }
    public void setUrlImage(String urlImage) { this.urlImage = urlImage; }
    public Double getRatio() { return ratio; }
    public void setRatio(Double ratio) { this.ratio = ratio; }
}