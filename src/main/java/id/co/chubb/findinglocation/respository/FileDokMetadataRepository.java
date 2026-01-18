package id.co.chubb.findinglocation.respository;

import id.co.chubb.findinglocation.model.entity.FileDokMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileDokMetadataRepository extends JpaRepository<FileDokMetadata, Long>, QuerydslPredicateExecutor<FileDokMetadata> {
    public List<FileDokMetadata> findByFileNameIn(List<String> filename);
}
