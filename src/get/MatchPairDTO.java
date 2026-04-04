package get;



public class MatchPairDTO 
{
    private Long id;
    private String statement; // El enunciado (oración o pregunta)
    private String answer;    // La respuesta (término o palabra)

    // Getters y Setters...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getStatement() { return statement; }
    public void setStatement(String statement) { this.statement = statement; }
    
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
}