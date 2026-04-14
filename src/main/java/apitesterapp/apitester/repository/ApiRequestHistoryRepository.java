package apitesterapp.apitester.repository;

import apitesterapp.apitester.entity.ApiRequestHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiRequestHistoryRepository extends JpaRepository<ApiRequestHistory, Long> {
}
