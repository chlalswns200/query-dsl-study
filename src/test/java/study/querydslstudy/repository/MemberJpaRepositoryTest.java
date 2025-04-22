package study.querydslstudy.repository;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import study.querydslstudy.dto.MemberSearchCond;
import study.querydslstudy.dto.MemberTeamDto;
import study.querydslstudy.entity.Member;
import study.querydslstudy.entity.Team;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class MemberJpaRepositoryTest {

    @Autowired
    EntityManager em;
    @Autowired
    MemberJpaRepository memberJpaRepository;

    @BeforeEach
    void setData() {

        Member member1 = new Member("member1", 10);
        memberJpaRepository.save(member1);

        Member member2 = new Member("member2", 10);
        memberJpaRepository.save(member2);

        Member member3 = new Member("member3", 10);
        memberJpaRepository.save(member3);

        Member member4 = new Member("member4", 10);
        memberJpaRepository.save(member4);
    }

    @Test
    void findByUsername() {
        String usernameParam = "member2";
        List<Member> findUsers = memberJpaRepository.findByUsername(usernameParam);
        assertThat(findUsers.size()).isEqualTo(1);

        Member findMember = findUsers.get(0);
        assertThat(findMember.getUsername()).isEqualTo(usernameParam);

    }
    @Test
    void findAll() {
        List<Member> all = memberJpaRepository.findAll();
        assertThat(all).extracting("username")
                .containsExactly("member1", "member2", "member3", "member4");
    }

    @Test
    void findById() {
        Member member = new Member("member5", 50);
        memberJpaRepository.save(member);

        Member findMember = memberJpaRepository.findById(member.getId()).get();
        assertThat(findMember).isEqualTo(member);
    }

    @Test
    void findAll_QueryDsl() {
        List<Member> findMembers = memberJpaRepository.findAll_QueryDsl();

        assertThat(findMembers.size()).isEqualTo(4);
        assertThat(findMembers).extracting("username")
                .containsExactly("member1", "member2", "member3", "member4");
    }

    @Test
    void findByUsername_QueryDsl() {
        String username = "member2";
        List<Member> findMember = memberJpaRepository.findByUsername_QueryDsl(username);

        assertThat(findMember.size()).isEqualTo(1);
        Member member = findMember.get(0);

        assertThat(member.getUsername()).isEqualTo(username);
    }

    @Test
    void findByBuilder() {
        Team team2 = new Team("team2");
        em.persist(team2);

        Member member1 = new Member("member1", 10, team2);
        memberJpaRepository.save(member1);

        MemberSearchCond memberSearchCond = new MemberSearchCond("member1", "team2", 5, 15);

        List<MemberTeamDto> memberTeamDtos = memberJpaRepository.searchByBuilder(memberSearchCond);
        
        assertThat(memberTeamDtos.size()).isEqualTo(1);
        System.out.println("memberTeamDtos.get(0) = " + memberTeamDtos.get(0));
    }

    @Test
    void findByWhere() {

        Team team1 = new Team("team1");
        Team team2 = new Team("team2");
        em.persist(team1);
        em.persist(team2);

        Member member5 = new Member("member5", 20, team1);
        Member member6 = new Member("member6", 30, team2);
        Member member7 = new Member("member7", 40, team1);

        em.persist(member5);
        em.persist(member6);
        em.persist(member7);

        MemberSearchCond condition = new MemberSearchCond("member5", "team1", 10, 40);
        List<MemberTeamDto> search = memberJpaRepository.search(condition);

        assertThat(search).extracting("username")
                .containsExactly("member5");
    }

}