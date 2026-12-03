package com.example.project.service;

import com.example.project.domain.Member;
import com.example.project.repository.MemberRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransactionAService {

    private final MemberRepository memberRepository;
    private final EntityManager entityManager;
    private final JdbcTemplate jdbcTemplate;

    @Transactional
    public void execute() throws InterruptedException {
        Member member = new Member("홍길동");

        memberRepository.save(member);

        entityManager.flush();

        System.out.println("A: Flush 완료");

        // 대기
        Thread.sleep(20000);

        System.out.println("A: Commit");
    }


    /// 트랜잭션 안에서 실제 DB에 SELECT SQL을 실행해서 Flush한 데이터를 조회할 수 있다.

    // 1. 일반적인 Repository 조회
    /*@Transactional
    public void execute() {

        Member member = new Member("홍길동");

        memberRepository.save(member);

        entityManager.flush();

        Member found = memberRepository.findById(member.getId())
                .orElseThrow();
    }*/

    // 2. 실제 DB에 SELECT를 실행하기
    /*@Transactional
    public void execute() throws InterruptedException {

        Member member = new Member("홍길동");

        memberRepository.save(member);

        entityManager.flush();

        System.out.println("A: Flush 완료");

        Long count = entityManager.createQuery(
                        "SELECT COUNT(m) FROM Member m WHERE m.name = :name",
                        Long.class
                )
                .setParameter("name", "홍길동")
                .getSingleResult();

        System.out.println("A 조회 결과: " + count);

        // 커밋 전 대기: 이 동안 B 조회와 H2 콘솔 확인
        Thread.sleep(20000);

        System.out.println("A: Commit 직전");
    }*/

    // 3. 영속성 컨텍스트를 거치지 않고 JDBC로 직접 조회하기
    /*@Transactional
    public void execute() throws InterruptedException {

        Member member = new Member("홍길동");

        memberRepository.save(member);

        entityManager.flush();
        System.out.println("A: Flush 완료");

        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM MEMBER WHERE NAME = ?",
                Long.class,
                "홍길동"
        );

        System.out.println("JDBC 조회 결과: " + count);

        // 커밋 전 대기: 이 동안 B 조회와 H2 콘솔 확인
        Thread.sleep(20000);

        System.out.println("A: Commit 직전");
    }*/
}