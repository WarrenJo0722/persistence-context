package com.example.project.service;

import com.example.project.domain.Member;
import com.example.project.repository.MemberRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final EntityManager em;

    @Transactional
    public Long join(String name) {
        Member member = memberRepository.save(new Member(name));
        return member.getId();
    }

    // save()의 정체: 내부에서 em.persist()를 호출한다
    @Transactional
    public Long joinWithPersist(String name) {
        Member member = new Member(name);   // 비영속 (transient)
        em.persist(member);                 // 영속 (managed)
        return member.getId();
    }

    @Transactional(readOnly = true)
    public Member findMember(Long id) {
        return memberRepository.findById(id).orElseThrow();
    }

    /// 영속성 컨텍스트가 해주는 일 알아보기

    // A: 조회 → 수정 (save 없음)
    @Transactional
    public void findAndUpdate(Long id, String newName) {
        Member member = memberRepository.findById(id).orElseThrow();
        member.changeName(newName); // 원래는 memberRepository.save()를 해야 저장되지만 영속성 컨텍스트에서 관리하므로 자동으로 업데이트 해준다.
        System.out.println("=== 수정 완료 (조회 후) ===");
    }

    // B: 저장 → 수정 (두 번째 save 없음)
    @Transactional
    public Long saveAndUpdate(String name, String newName) {
        Member member = memberRepository.save(new Member(name));
        member.changeName(newName); // 원래는 memberRepository.save()를 해야 저장되지만 영속성 컨텍스트에서 관리하므로 자동으로 업데이트 해준다.
        System.out.println("=== 수정 완료 (저장 후) ===");
        return member.getId();
    }

    // 2. 여러 엔티티를 수정해도 UPDATE는 커밋 때 한 번에 나간다
    @Transactional
    public void updateEach(Long id1, Long id2, Long id3) {
        Member member1 = memberRepository.findById(id1).orElseThrow();
        Member member2 = memberRepository.findById(id2).orElseThrow();
        Member member3 = memberRepository.findById(id3).orElseThrow();

        member1.changeName("변경1");
        memberRepository.save(member1);
        System.out.println("=== 회원1 수정 ===");

        member2.changeName("변경2");
        memberRepository.save(member2);
        System.out.println("=== 회원2 수정 ===");

        member3.changeName("변경3");
        memberRepository.save(member3);
        System.out.println("=== 회원3 수정 ===");
    }

    // 2. 한 엔티티를 여러 번 수정해도 UPDATE는 커밋 때 1번만 나간다
    @Transactional
    public void updateManyTimes(Long id) {
        Member member = memberRepository.findById(id).orElseThrow();

        member.changeName("이름1");
        memberRepository.save(member);
        System.out.println("=== 첫 번째 수정 ===");

        member.changeName("이름2");
        memberRepository.save(member);
        System.out.println("=== 두 번째 수정 ===");

        member.changeName("이름3");
        memberRepository.save(member);
        System.out.println("=== 세 번째 수정 ===");
    }

    /// 2-1. 1차 캐시와 동일성 보장: 읽기도 아낀다

    // 같은 트랜잭션에서 같은 id로 두 번 조회 → SELECT는 1번, 같은 객체
    @Transactional
    public void findTwice(Long id) {
        Member find1 = memberRepository.findById(id).orElseThrow();
        System.out.println("=== 첫 번째 조회 완료 ===");

        Member find2 = memberRepository.findById(id).orElseThrow(); // 1차 캐시에서 꺼냄 (SELECT 없음)
        System.out.println("=== 두 번째 조회 완료 ===");

        System.out.println("find1 == find2 : " + (find1 == find2));
        System.out.println("find1 참조 : " + System.identityHashCode(find1));
        System.out.println("find2 참조 : " + System.identityHashCode(find2));

        // 같은 객체라서 find1만 바꿔도 find2에서 바뀐 값이 보인다
        find1.changeName("바뀐이름");
        System.out.println("find2.getName() : " + find2.getName());
    }
}
