
package get;

import java.util.List;



public class QuestionDTO 
{
    private Long id;
	private Long points;
    private String text;
    private QuestionType type; // Agregamos el tipo de pregunta
    private List<OptionDTO> options; // Irá vacío si es OPEN_ENDED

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
}