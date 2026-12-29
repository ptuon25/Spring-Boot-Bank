package com.tuon.tbank.repository.transaction;

import com.tuon.tbank.entity.transaction.PixKey;
import com.tuon.tbank.enums.transaction.PixKeyType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing PixKey entities.
 *
 * <p>This interface extends JpaRepository to provide CRUD operations and custom query methods
 * for PixKey entities. It includes methods to check the existence of Pix keys based on client
 * or company ownership, as well as methods to retrieve Pix keys by type and key value.</p>
 */
public interface PixKeyRepository extends JpaRepository<PixKey, Long> {

    /**
     * Checks if a Pix key exists for a given client owner ID and Pix key type.
     *
     * @param clientOwnerId the ID of the client owner
     * @param type          the type of the Pix key
     * @return true if a Pix key exists for the specified client owner ID and type, false otherwise
     */
    boolean existsByClientOwnerIdAndType(Long clientOwnerId, PixKeyType type);

    /**
     * Checks if a Pix key exists for a given company owner ID and Pix key type.
     *
     * @param companyOwnerId the ID of the company owner
     * @param type           the type of the Pix key
     * @return true if a Pix key exists for the specified company owner ID and type, false otherwise
     */
    boolean existsByCompanyOwnerIdAndType(Long companyOwnerId, PixKeyType type);

    /**
     * Checks if a Pix key exists for a given key value.
     *
     * @param keyValue the value of the Pix key
     * @return true if a Pix key exists for the specified key value, false otherwise
     */
    boolean existsByKeyValue(String keyValue);

    /**
     * Finds a Pix key by its type and key value, including related entities.
     *
     * @param type     the type of the Pix key
     * @param keyValue the value of the Pix key
     * @return an Optional containing the PixKey if found, or an empty Optional if not found
     */
    @EntityGraph(attributePaths = {"destinationAccount", "clientOwner", "companyOwner"})
    Optional<PixKey> findByTypeAndKeyValue(PixKeyType type, String keyValue);

    /**
     * Finds all Pix keys associated with a given client owner ID.
     *
     * @param clientOwnerId the ID of the client owner
     * @return a list of PixKey entities associated with the specified client owner ID
     */
    List<PixKey> findAllByClientOwnerId(Long clientOwnerId);

    /**
     * Finds all Pix keys associated with a given company owner ID.
     *
     * @param companyOwnerId the ID of the company owner
     * @return a list of PixKey entities associated with the specified company owner ID
     */
    List<PixKey> findAllByCompanyOwnerId(Long companyOwnerId);

    /**
     * Finds all Pix keys associated with a given destination account ID.
     *
     * @param destinationAccountId the ID of the destination account
     * @return a list of PixKey entities associated with the specified destination account ID
     */
    List<PixKey> findAllByDestinationAccountId(Long destinationAccountId);
}