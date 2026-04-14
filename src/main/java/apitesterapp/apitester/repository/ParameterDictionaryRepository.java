package apitesterapp.apitester.repository;

import apitesterapp.apitester.entity.ParameterDictionary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParameterDictionaryRepository extends JpaRepository<ParameterDictionary, Long> {

    List<ParameterDictionary> findAllByUserIdOrderByNameAsc(Long userId);
}
