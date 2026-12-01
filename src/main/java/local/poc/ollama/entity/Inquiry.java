package local.poc.ollama.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Inquiry {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String inquiryText;
  private String category;
  private String priority;
  private boolean inScope;
  private boolean needsEscalation;
  private String answer;
  private LocalDateTime createdAt;

  public Inquiry() {
  }

  public Inquiry(String inquiryText, String category, String priority, boolean inScope, boolean needsEscalation, String answer) {
    this(inquiryText, category, priority, inScope, needsEscalation, answer, null);
  }

  public Inquiry(
      String inquiryText,
      String category,
      String priority,
      boolean inScope,
      boolean needsEscalation,
      String answer,
      LocalDateTime createdAt) {
    this.inquiryText = inquiryText;
    this.category = category;
    this.priority = priority;
    this.inScope = inScope;
    this.needsEscalation = needsEscalation;
    this.answer = answer;
    this.createdAt = createdAt;
  }

  public Long getId() {
      return id;
  }

  public String getInquiryText() {
      return inquiryText;
  }

  public String getCategory() {
      return category;
  }

  public String getPriority() {
      return priority;
  }

  public boolean getInScope() {
    return inScope;
  }

  public boolean getNeedsEscalation() {
    return needsEscalation;
  }

  public String getAnswer() {
    return answer;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }
}
