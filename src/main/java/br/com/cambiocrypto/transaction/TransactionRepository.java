package br.com.cambiocrypto.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repositório de acesso a dados das transações.
 *
 * <p>Ao estender {@link JpaRepository}, herda automaticamente as operações de
 * CRUD e paginação ({@code save}, {@code findById}, {@code findAll(Pageable)},
 * {@code delete}, etc.) sem precisar de implementação manual.
 */
@Repository
public interface TransactionRepository extends JpaRepository<ExchangeTransaction, UUID> {
}
