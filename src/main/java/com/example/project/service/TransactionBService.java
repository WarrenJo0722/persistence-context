package com.example.project.service;

import com.example.project.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransactionBService {

    private final MemberRepository memberRepository;

    @Transactional(
        isolation = Isolation.READ_COMMITTED, // 격리 수준 : READ_UNCOMMITTED, READ_COMMITTED(기본값), REPEATABLE_READ(기본값 MySQL), SERIALIZABLE
        propagation = Propagation.REQUIRES_NEW, // 트랜잭션 전파 옵션 : REQUIRED(기본값), REQUIRES_NEW
        readOnly = true // 조회 전용: 엔티티 값을 바꿔도 UPDATE가 나가지 않는다 (영속성 컨텍스트 스냅샷을 안 만들고 flush도 안 함)
    )
    public void execute() {

        long count = memberRepository.countByName("홍길동");

        System.out.println("B 조회 결과: " + count);
    }
}