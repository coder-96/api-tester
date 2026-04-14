package apitesterapp.apitester.repository;

import apitesterapp.apitester.entity.ExcelTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExcelTemplateRepository extends JpaRepository<ExcelTemplate, Long> {
    List<ExcelTemplate> findAllByUserIdOrderByCreatedAtDesc(Long userId);
}
