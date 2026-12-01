package local.poc.ollama.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import local.poc.ollama.entity.Inquiry;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

  @Query("SELECT i FROM Inquiry i ORDER BY i.createdAt DESC, i.id DESC")
  List<Inquiry> findAllOrderByCreatedAtDesc();
}
