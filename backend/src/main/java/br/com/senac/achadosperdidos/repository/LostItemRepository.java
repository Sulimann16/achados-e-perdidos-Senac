package br.com.senac.achadosperdidos.repository;

import br.com.senac.achadosperdidos.model.LostItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class LostItemRepository {

    private static final RowMapper<LostItem> MAPPER = (rs, rowNum) -> new LostItem(
        rs.getLong("id"),
        rs.getString("name"),
        rs.getString("description"),
        rs.getString("type"),
        rs.getString("color"),
        rs.getString("location"),
        rs.getString("lost_date"),
        rs.getString("status")
    );

    private final JdbcTemplate jdbcTemplate;

    public LostItemRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public LostItem save(LostItem item) {
        Long id = jdbcTemplate.queryForObject(
            """
            INSERT INTO lost_items
            (name, description, type, color, location, lost_date, status)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            RETURNING id
            """,
            Long.class,
            item.getName(),
            item.getDescription(),
            item.getType(),
            item.getColor(),
            item.getLocation(),
            item.getLostDate(),
            item.getStatus()
        );

        item.setId(id);
        return item;
    }

    public Optional<LostItem> findById(Long id) {
        return jdbcTemplate
            .query("SELECT * FROM lost_items WHERE id = ?", MAPPER, id)
            .stream()
            .findFirst();
    }

    public List<LostItem> findAll(
            String search, String location, String status,
            String type, String color) {

        return jdbcTemplate.query(
            """
            SELECT * FROM lost_items
            WHERE (
                ? IS NULL OR
                LOWER(name) LIKE '%' || LOWER(?) || '%' OR
                LOWER(COALESCE(description, '')) LIKE '%' || LOWER(?) || '%'
            )
            AND (
                ? IS NULL OR
                LOWER(location) LIKE '%' || LOWER(?) || '%'
            )
            AND (
                ? IS NULL OR
                UPPER(status) = UPPER(?)
            )
            AND (
                ? IS NULL OR
                LOWER(type) = LOWER(?)
            )
            AND (
                ? IS NULL OR
                LOWER(color) = LOWER(?)
            )
            ORDER BY id DESC
            """,
            MAPPER,
            search, search, search,
            location, location,
            status, status,
            type, type,
            color, color
        );
    }
}