

package get;
import java.util.List;

// Objeto principal que representa el examen
public class ExamDTO 
{
    private Long id;
    private String title;
    private String description;
    private List<QuestionDTO> questions;

    // Constructores, Getters y Setters
    public ExamDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public List<QuestionDTO> getQuestions() { return questions; }
    public void setQuestions(List<QuestionDTO> questions) { this.questions = questions; }
}