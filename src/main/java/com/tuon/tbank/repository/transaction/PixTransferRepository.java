package com.tuon.tbank.repository.transaction;

import com.tuon.tbank.entity.transaction.PixTransfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Provides the data access operations for the {@link PixTransfer} entity, providing persistence operations
 * and database queries.
 *
 * <p>Extends {@link JpaRepository}, inheriting standard CRUD operations.</p>
 */
public interface PixTransferRepository extends JpaRepository<PixTransfer, Long> {

    /**
     * Finds all Pix transfers by the destination PIX key.
     *
     * @param destinationPixKey the destination PIX key
     * @return a list of Pix transfers
     */
    List<PixTransfer> findPixTransfersByDestinationPixKey(String destinationPixKey);

    /**
     * Finds a Pix transfer by its end-to-end ID.
     *
     * @param endToEndId the end-to-end ID
     * @return an Optional containing the Pix transfer, or empty if not found
     */
    Optional<PixTransfer> findPixTransferByEndToEndId(String endToEndId);

    /**
     * Finds all Pix transfers that occurred between the specified timestamps and have the specified destination PIX key.
     *
     * @param timestampAfter    the start timestamp
     * @param timestampBefore   the end timestamp
     * @param destinationPixKey the destination PIX key
     * @return a list of Pix transfers
     */
    List<PixTransfer> findPixTransfersByTimestampBetweenAndDestinationPixKey(LocalDateTime timestampAfter, LocalDateTime timestampBefore, String destinationPixKey);

    /**
     * Checks if a Pix transfer exists with the specified end-to-end ID.
     *
     * @param endToEndId the end-to-end ID
     * @return true if a Pix transfer exists with the specified end-to-end ID, false otherwise
     */
    boolean existsPixTransferByEndToEndId(String endToEndId);
}