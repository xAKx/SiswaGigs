package com.siswagigs.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

final class ProfileSkills {
    private static final String FIND_USER_SKILLS = "SELECT s.SKILL_ID, s.SKILL_NAME "
            + "FROM STUDENT_SKILL ss JOIN SKILL s ON s.SKILL_ID = ss.SKILL_ID "
            + "WHERE ss.USER_ID = ? ORDER BY s.SKILL_NAME, s.SKILL_ID";

    private ProfileSkills() {
    }

    static Map<Integer, String> load(Connection connection, int userId) throws SQLException {
        Map<Integer, String> skills = new LinkedHashMap<>();
        try (PreparedStatement statement = connection.prepareStatement(FIND_USER_SKILLS)) {
            statement.setInt(1, userId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    skills.put(rows.getInt("SKILL_ID"), rows.getString("SKILL_NAME"));
                }
            }
        }
        return skills;
    }

    static void save(Connection connection, int userId, Map<String, String> requested)
            throws SQLException {
        Map<Integer, String> current = load(connection, userId);
        Map<String, String> additions = new LinkedHashMap<>(requested);
        try (PreparedStatement remove = connection.prepareStatement(
                "DELETE FROM STUDENT_SKILL WHERE USER_ID = ? AND SKILL_ID = ?")) {
            for (Map.Entry<Integer, String> skill : current.entrySet()) {
                String key = key(skill.getValue());
                if (requested.containsKey(key)) {
                    additions.remove(key);
                } else {
                    remove.setInt(1, userId);
                    remove.setInt(2, skill.getKey());
                    remove.addBatch();
                }
            }
            remove.executeBatch();
        }
        if (additions.isEmpty()) {
            return;
        }

        // The shared catalog has no unique name constraint. Serialize new catalog entries.
        try (Statement lock = connection.createStatement()) {
            lock.executeUpdate("LOCK TABLE SKILL IN EXCLUSIVE MODE");
        }
        try (PreparedStatement find = connection.prepareStatement(
                "SELECT SKILL_ID FROM SKILL WHERE LOWER(TRIM(SKILL_NAME)) = ? "
                        + "ORDER BY SKILL_ID FETCH FIRST ROW ONLY");
                PreparedStatement create = connection.prepareStatement(
                        "INSERT INTO SKILL (SKILL_NAME) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
                PreparedStatement add = connection.prepareStatement(
                        "INSERT INTO STUDENT_SKILL (USER_ID, SKILL_ID) VALUES (?, ?)")) {
            for (Map.Entry<String, String> addition : additions.entrySet()) {
                find.setString(1, addition.getKey());
                int skillId;
                try (ResultSet match = find.executeQuery()) {
                    skillId = match.next() ? match.getInt("SKILL_ID") : 0;
                }
                if (skillId == 0) {
                    create.setString(1, addition.getValue());
                    create.executeUpdate();
                    try (ResultSet keys = create.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Derby did not return a skill ID.");
                        }
                        skillId = keys.getInt(1);
                    }
                }
                add.setInt(1, userId);
                add.setInt(2, skillId);
                add.addBatch();
            }
            add.executeBatch();
        }
    }

    static String key(String skill) {
        return skill.trim().toLowerCase(Locale.ROOT);
    }
}
