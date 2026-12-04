package com.example.project.service;

import com.example.project.domain.Member;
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

    @Test
    void 여러_엔티티를_수정하면_UPDATE가_커밋때_한번에_나간다() {
        Long id1 = memberService.join("회원1");
        Long id2 = memberService.join("회원2");
        Long id3 = memberService.join("회원3");

        System.out.println("========== 수정 시작 ==========");
        memberService.updateEach(id1, id2, id3);
        System.out.println("========== 수정 끝 ==========");
    }

    @Test
    void 한_엔티티를_여러번_수정해도_UPDATE는_한번만_나간다() {
        Long id = memberService.join("홍길동");

        System.out.println("========== 수정 시작 ==========");
        memberService.updateManyTimes(id);
        System.out.println("========== 수정 끝 ==========");

        assertThat(memberService.findMember(id).getName()).isEqualTo("이름3");
    }

    /// 2-1. 1차 캐시와 동일성 보장

    @Test
    void 같은_트랜잭션에서_두번_조회하면_SELECT는_한번이고_같은_객체다() {
        Long id = memberService.join("홍길동");

        System.out.println("========== 조회 시작 ==========");
        memberService.findTwice(id);
        System.out.println("========== 조회 끝 ==========");
    }

    @Test
    void 다른_트랜잭션에서_조회하면_SELECT가_두번이고_다른_객체다() {
        Long id = memberService.join("홍길동");

        System.out.println("========== 조회 시작 ==========");
        Member find1 = memberService.findMember(id); // 트랜잭션 1
        Member find2 = memberService.findMember(id); // 트랜잭션 2 (1차 캐시는 트랜잭션이 끝나면 사라진다)
        System.out.println("========== 조회 끝 ==========");

        System.out.println("find1 == find2 : " + (find1 == find2));
        assertThat(find1 == find2).isFalse();
    }
}
