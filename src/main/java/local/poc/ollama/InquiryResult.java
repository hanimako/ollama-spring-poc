package local.poc.ollama;

public record InquiryResult(
    ClassificationResult classification,
    String answer
) {
}