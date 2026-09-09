package local.poc.ollama;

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

    ClassificationResult classification = ollamaService.classify(inquiry);

    String answer = "";
    if (classification.inScope() && !classification.needsEscalation()) {
      answer = ollamaService.generateAnswer(inquiry);
    }

    Inquiry inquiryEntity = new Inquiry(
        inquiry,
        classification.category(),
        classification.priority(),
        classification.inScope(),
        classification.needsEscalation(),
        answer
    );

    inquiryRepository.save(inquiryEntity);

    return  new InquiryResult(classification, answer);

  }

  public List<Inquiry> findAll() {
    return inquiryRepository.findAll();
  }
}
