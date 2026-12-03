package com.example.project.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT
)
public class FlushAndCommitTest {
    @Autowired
    TransactionAService transactionAService;

    @Autowired
    TransactionBService transactionBService;

    @Test
    void testMvcc() throws Exception {

        // Thread A: 트랜잭션 시작
        Thread threadA = new Thread(() -> {
            try {
                transactionAService.execute();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        threadA.start();

        // A가 Flush할 시간을 줌
        Thread.sleep(10000);

        // Thread B: 별도 트랜잭션에서 조회
        transactionBService.execute();

        // Thread A 커밋 완료 후 다시 조회
        Thread.sleep(20000);
        transactionBService.execute();

        // 종료 전에 h2 콘솔에서 확인
        Thread.sleep(20000);
        threadA.join();
    }
}
