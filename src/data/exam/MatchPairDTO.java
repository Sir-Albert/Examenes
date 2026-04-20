package data.exam;



public class MatchPairDTO 
{
    private Long id;
    private String statement; // El enunciado (oración o pregunta)

    // Getters y Setters...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getStatement() { return statement; }
    public void setStatement(String statement) { this.statement = statement; }
    
}