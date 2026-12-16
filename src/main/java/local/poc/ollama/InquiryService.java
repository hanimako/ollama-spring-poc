package local.poc.ollama;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import local.poc.ollama.entity.Inquiry;
import local.poc.ollama.repository.InquiryRepository;

@Service
public class InquiryService {

  private final OllamaService ollamaService;
  private final InquiryRepository inquiryRepository;

  public InquiryService(
      OllamaService ollamaService,
      InquiryRepository inquiryRepository) {

    this.ollamaService = ollamaService;
    this.inquiryRepository = inquiryRepository;
  }

  public InquiryResult classify(String inquiry) throws Exception {

    LocalDateTime createdAt = LocalDateTime.now();

    ClassificationResult classification = ollamaService.classify(inquiry);

    String answer = "";
    // 対象外、またはエスカレーションが必要な問い合わせには自動回答しない。
    if (classification.inScope() && !classification.needsEscalation()) {
      answer = ollamaService.generateAnswer(inquiry);
    }

    Inquiry inquiryEntity = new Inquiry(
        inquiry,
        classification.category(),
        classification.priority(),
        classification.inScope(),
        classification.needsEscalation(),
        answer,
        createdAt
    );

    inquiryRepository.save(inquiryEntity);

    return  new InquiryResult(classification, answer);

  }

  public List<Inquiry> findAll() {
    return inquiryRepository.findAllOrderByCreatedAtDesc();
  }
}
