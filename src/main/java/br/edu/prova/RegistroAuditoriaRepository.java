package br.edu.prova;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroAuditoriaRepository extends JpaRepository<RegistroAuditoria, UUID> {
    List<RegistroAuditoria> findByAvaliacaoIdOrderByTimestampAsc(UUID avaliacaoId);
}
