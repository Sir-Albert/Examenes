
package post;

public class AnswerDTO {
    private Long questionId;
    
    // Se usa si la pregunta era MULTIPLE_CHOICE (puede ser null)
    private Long selectedOptionId; 
    
    // Se usa si la pregunta era OPEN_ENDED (puede ser null)
    private String textResponse;   

    // Getters y Setters...
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    
    public Long getSelectedOptionId() { return selectedOptionId; }
    public void setSelectedOptionId(Long selectedOptionId) { this.selectedOptionId = selectedOptionId; }
    
    public String getTextResponse() { return textResponse; }
    public void setTextResponse(String textResponse) { this.textResponse = textResponse; }
}