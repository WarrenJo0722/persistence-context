package com.example.project.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
class MemberServiceTest {

    @Autowired
    MemberService memberService;

    // 테스트 메서드에 @Transactional 붙이지 않기
    @Test
    void 조회한_엔티티를_수정하면_UPDATE가_나간다() {
        Long id = memberService.join("홍길동");

        memberService.findAndUpdate(id, "임꺽정");

//        assertThat(memberService.findMember(id).getName()).isEqualTo("임꺽정");
    }

    @Test
    void 저장한_엔티티를_수정하면_UPDATE가_나간다() {
        Long id = memberService.saveAndUpdate("김가영", "제나");

//        assertThat(memberService.findMember(id).getName()).isEqualTo("김철수");
    }
}