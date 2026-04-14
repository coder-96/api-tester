package apitesterapp.apitester.repository;

import apitesterapp.apitester.entity.ApiCollectionDocumentation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApiCollectionDocumentationRepository extends JpaRepository<ApiCollectionDocumentation, Long> {

    Optional<ApiCollectionDocumentation> findByCollectionId(Long collectionId);
}
