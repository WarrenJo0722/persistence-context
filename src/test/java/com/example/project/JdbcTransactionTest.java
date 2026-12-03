package com.example.project;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 예시: @Transactional 과 JPA 없이, 순수 JDBC로 트랜잭션을 직접 다뤄본다.
 *
 * @Transactional 이 해주는 일을 JDBC로 풀어 쓰면
 *   메서드 시작   → conn.setAutoCommit(false)  (트랜잭션 시작)
 *   flush        → INSERT/UPDATE SQL 실행      (DB로 보냄, 아직 확정 아님)
 *   메서드 끝     → conn.commit()              (확정)
 *   예외         → conn.rollback()            (취소)
 *
 * 영속성 컨텍스트(1차 캐시, 변경 감지, 쓰기 지연)는 JPA의 기능이라 여기엔 없다.
 * 트랜잭션은 DB의 기능이라 JDBC에도 그대로 있다.
 */
@SpringBootTest
class JdbcTransactionTest {

    @Autowired
    DataSource dataSource;

    @Test
    void 커밋_전에는_다른_커넥션에서_안_보인다() throws SQLException {
        try (Connection connA = dataSource.getConnection();   // 트랜잭션 A용 커넥션
             Connection connB = dataSource.getConnection()) { // 다른 트랜잭션(B)용 커넥션

            // 1. 트랜잭션 시작 (= @Transactional 메서드 진입)
            connA.setAutoCommit(false);

            // 2. INSERT 실행 (= flush: SQL은 DB로 갔지만 아직 커밋 전)
            try (PreparedStatement insert = connA.prepareStatement(
                    "INSERT INTO member (name) VALUES (?)")) {
                insert.setString(1, "JDBC회원");
                insert.executeUpdate();
            }
            System.out.println("A: INSERT 실행 (커밋 전)");

            // 3. 같은 커넥션(A)에서 조회 → 자기가 넣은 건 보인다
            long countInA = countByName(connA, "JDBC회원");
            System.out.println("A 자신의 조회 결과: " + countInA);

            // 4. 다른 커넥션(B)에서 조회 → 커밋 전이라 안 보인다
            long countInBBefore = countByName(connB, "JDBC회원");
            System.out.println("B 조회 결과 (커밋 전): " + countInBBefore);

            // 5. 커밋 (= @Transactional 메서드 정상 종료)
            connA.commit();
            System.out.println("A: COMMIT");

            // 6. 다시 B에서 조회 → 이제 보인다
            long countInBAfter = countByName(connB, "JDBC회원");
            System.out.println("B 조회 결과 (커밋 후): " + countInBAfter);

            assertThat(countInA).isEqualTo(1);
            assertThat(countInBBefore).isZero();
            assertThat(countInBAfter).isEqualTo(1);

            // 정리: 다음 실행에 영향이 없도록 지우고 커밋
            try (PreparedStatement delete = connA.prepareStatement(
                    "DELETE FROM member WHERE name = ?")) {
                delete.setString(1, "JDBC회원");
                delete.executeUpdate();
            }
            connA.commit();
        }
    }

    private long countByName(Connection conn, String name) throws SQLException {
        try (PreparedStatement select = conn.prepareStatement(
                "SELECT COUNT(*) FROM member WHERE name = ?")) {
            select.setString(1, name);
            try (ResultSet rs = select.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }
}
