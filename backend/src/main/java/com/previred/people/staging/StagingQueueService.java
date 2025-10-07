package com.previred.people.staging;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@ConditionalOnProperty(value = "staging.enabled", havingValue = "true")
@Service
public class StagingQueueService {

  private final JdbcTemplate jdbc;
  private final ObjectMapper om = new ObjectMapper();

  public StagingQueueService(@Qualifier("stagingJdbcTemplate") JdbcTemplate jdbc) {
    this.jdbc = jdbc;
    initTable();
  }

  private void initTable() {
    jdbc.execute("""
      CREATE TABLE IF NOT EXISTS staging_event (
        id BIGSERIAL PRIMARY KEY,
        type VARCHAR(100) NOT NULL,
        payload CLOB NOT NULL,
        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
        retry_count INT NOT NULL DEFAULT 0
      )
    """);
  }

  public void enqueue(String type, Object payload) {
    try {
      String json = om.writeValueAsString(payload);
      jdbc.update("INSERT INTO staging_event(type, payload) VALUES (?,?)", type, json);
    } catch (JsonProcessingException e) {
      throw new RuntimeException("No se pudo serializar payload de staging", e);
    }
  }

  public List<Map<String, Object>> fetchOldest(int limit) {
    return jdbc.queryForList("""
      SELECT id, type, payload, created_at, retry_count
      FROM staging_event
      ORDER BY created_at ASC
      LIMIT ?
    """, limit);
  }

  public void markProcessed(long id) {
    jdbc.update("DELETE FROM staging_event WHERE id = ?", id);
  }

  public void bumpRetry(long id) {
    jdbc.update("UPDATE staging_event SET retry_count = retry_count + 1 WHERE id = ?", id);
  }
}
