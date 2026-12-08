package br.com.senac.achadosperdidos.repository;

import br.com.senac.achadosperdidos.dto.ReturnRequestResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ReturnRequestRepository {

    private final JdbcTemplate jdbcTemplate;

    public ReturnRequestRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public ReturnRequestResponse save(
            Long itemId, String name, String contact, String message) {

        return jdbcTemplate.queryForObject(
            """
            INSERT INTO return_requests
            (item_id, requester_name, requester_contact, message, status)
            VALUES (?, ?, ?, ?, 'PENDING')
            RETURNING id, status, created_at
            """,
            (rs, rowNum) -> new ReturnRequestResponse(
                rs.getLong("id"),
                itemId,
                rs.getString("status"),
                rs.getString("created_at")
            ),
            itemId, name, contact, message
        );
    }

    public long countByItemId(Long itemId) {
        Long count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM return_requests WHERE item_id = ?",
            Long.class,
            itemId
        );
        return count == null ? 0 : count;
    }
}