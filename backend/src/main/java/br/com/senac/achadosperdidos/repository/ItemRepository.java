package br.com.senac.achadosperdidos.repository;

import br.com.senac.achadosperdidos.model.Item;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ItemRepository {

    private static final RowMapper<Item> MAPPER = (rs, rowNum) -> new Item(
        rs.getLong("id"),
        rs.getString("name"),
        rs.getString("description"),
        rs.getString("type"),
        rs.getString("color"),
        rs.getString("location"),
        rs.getString("found_date"),
        rs.getString("status")
    );

    private final JdbcTemplate jdbcTemplate;

    public ItemRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Item save(Item item) {
        Long id = jdbcTemplate.queryForObject(
            """
            INSERT INTO items
            (name, description, type, color, location, found_date, status)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            RETURNING id
            """,
            Long.class,
            item.getName(),
            item.getDescription(),
            item.getType(),
            item.getColor(),
            item.getLocation(),
            item.getFoundDate(),
            item.getStatus()
        );

        item.setId(id);
        return item;
    }

    public Optional<Item> findById(Long id) {
        return jdbcTemplate
            .query("SELECT * FROM items WHERE id = ?", MAPPER, id)
            .stream()
            .findFirst();
    }

    public boolean updateStatus(Long id, String status) {
        return jdbcTemplate.update(
            "UPDATE items SET status = ? WHERE id = ?", status, id
        ) > 0;
    }

    public List<Item> findAll(
            String search, String location, String status,
            String type, String color) {

        return jdbcTemplate.query(
            """
            SELECT * FROM items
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
