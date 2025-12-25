package org.example.animaladopt.pojo;

public class EvaluationImage {
    private Long id;
    private Long evaluationId;
    private String url;

    public EvaluationImage() {}
    public EvaluationImage(Long id, Long evaluationId, String url) { this.id = id; this.evaluationId = evaluationId; this.url = url; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEvaluationId() { return evaluationId; }
    public void setEvaluationId(Long evaluationId) { this.evaluationId = evaluationId; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    @Override public String toString() { return "EvaluationImage{"+"id="+id+"}"; }
}

