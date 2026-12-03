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
}
