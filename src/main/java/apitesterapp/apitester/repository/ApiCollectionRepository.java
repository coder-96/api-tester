package apitesterapp.apitester.repository;

import apitesterapp.apitester.entity.ApiCollection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApiCollectionRepository extends JpaRepository<ApiCollection, Long> {

    List<ApiCollection> findAllByUserIdOrderByUpdatedAtDesc(Long userId);
}
