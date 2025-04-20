package study.querydslstudy;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;
import study.querydslstudy.dto.MemberDto;
import study.querydslstudy.dto.QMemberDto;
import study.querydslstudy.entity.Member;
import study.querydslstudy.entity.QMember;
import study.querydslstudy.entity.Team;

import java.util.List;

import static study.querydslstudy.entity.QMember.member;

@SpringBootTest
@Transactional
@Rollback(value = false)
public class QuerydslIntTest {
    @PersistenceContext
    EntityManager entityManager;

    JPAQueryFactory jpaQueryFactory;

    @BeforeEach
    public void before() {
        jpaQueryFactory = new JPAQueryFactory(entityManager);
        Team teamA = new Team("teamA");
        Team teamB = new Team("teamB");

        entityManager.persist(teamA);
        entityManager.persist(teamB);

        Member member1 = new Member("member1", 10, teamA);
        Member member2 = new Member("member2", 20, teamA);
        Member member3 = new Member("member3", 30, teamB);
        Member member4 = new Member("member4", 40, teamB);

        entityManager.persist(member1);
        entityManager.persist(member2);
        entityManager.persist(member3);
        entityManager.persist(member4);
    }

    @Test
    public void projectOne() {
        List<String> fetch = jpaQueryFactory
                .select(member.username)
                .from(member)
                .fetch();
        System.out.println("fetch = " + fetch);
    }

    @Test
    public void projectTuple() {
        List<Tuple> fetch = jpaQueryFactory
                .select(member.username, member.age)
                .from(member)
                .fetch();

        for (Tuple tuple : fetch) {
            System.out.println("tuple = " + tuple);
        }
    }

    @Test
    public void projectDtoByPureJpql() {
        String qlString =
                "select new study.querydslstudy.dto.MemberDto(m.username, m.age)" +
                        "from Member m";

        List<MemberDto> resultList = entityManager.createQuery(qlString, MemberDto.class)
                .getResultList();

        Assertions.assertThat(resultList)
                .extracting("username")
                .containsExactly("member1", "member2", "member3", "member4");
    }

    @Test
    public void projectDtoByQuerydsl1() {
        List<MemberDto> fetch = jpaQueryFactory
                .select(Projections.bean(MemberDto.class,
                        member.username,
                        member.age
                ))
                .from(member)
                .fetch();

        for (MemberDto memberDto : fetch) {
            System.out.println("memberDto = " + memberDto);
        }
    }

    @Test
    public void projectDtoByQuerydsl2() {
        List<MemberDto> fetch = jpaQueryFactory
                .select(Projections.fields(MemberDto.class,
                        member.username,
                        member.age
                ))
                .from(member)
                .fetch();

        for (MemberDto memberDto : fetch) {
            System.out.println("memberDto = " + memberDto);
        }
    }

    @Test
    public void projectDtoByQuerydsl3() {
        QMember memberSub = new QMember("memberSub");
        List<MemberDto> fetch = jpaQueryFactory
                .select(Projections
                        .constructor(MemberDto.class,
                                member.username,
                                member.age)
                )
                .from(member)
                .where(member.age.eq(
                        JPAExpressions.select(memberSub.age.max())
                                .from(memberSub)
                ))
                .fetch();

        System.out.println(fetch);
    }

    @Test
    public void projectByDtoAnnotation() {
        List<MemberDto> fetch = jpaQueryFactory
                .select(new QMemberDto(member.username, member.age))
                .from(member)
                .fetch();

        for (MemberDto memberDto : fetch) {
            System.out.println("memberDto = " + memberDto);
        }
    }

    @Test
    public void dynamicQueryBooleanBuilder() {
        String usernameParam = "member1";
        Integer ageParam = 10;
        List<MemberDto> memberDtos = searchMember1(usernameParam, ageParam);

        Assertions.assertThat(memberDtos.size()).isEqualTo(1);

        for (MemberDto memberDto : memberDtos) {
            System.out.println("memberDto = " + memberDto);
        }
    }

    public List<MemberDto> searchMember1(String usernameParam, Integer ageParam) {
        BooleanBuilder builder = new BooleanBuilder();
        if (usernameParam != null) {
            builder.and(member.username.eq(usernameParam));
        }
        if (ageParam != null) {
            builder.and(member.age.eq(ageParam));
        }

        return jpaQueryFactory
                .select(new QMemberDto(member.username, member.age))
                .from(member)
                .where(builder)
                .fetch();
    }

    @Test
    public void dynamicQueryWhereParam() {
//        String usernameParam = "member1";
        String usernameParam = null;
        Integer ageParam = 10;
        List<MemberDto> memberDtos = searchMember2(usernameParam, ageParam);

        Assertions.assertThat(memberDtos.size()).isEqualTo(1);

        for (MemberDto memberDto : memberDtos) {
            System.out.println("memberDto = " + memberDto);
        }
    }

    private List<MemberDto> searchMember2(String usernameParam, Integer ageParam) {
        return jpaQueryFactory
                .select(Projections
                        .constructor(MemberDto.class, member.username, member.age))
                .from(member)
                .where(usernameEq(usernameParam), ageEq(ageParam))
                .fetch();
    }

    private BooleanExpression usernameEq(String usernameParam) {
        return usernameParam != null ? member.username.eq(usernameParam) : null;
    }

    private BooleanExpression ageEq(Integer ageParam) {
        return ageParam != null ? member.age.eq(ageParam) : null;
    }

    @Test
    public void dynamicQueryMy() {
//        String usernameParam = "member1";
        String usernameParam = null;
        Integer ageParam = 10;
        List<MemberDto> memberDtos = searchMember3(usernameParam, ageParam);

        Assertions.assertThat(memberDtos.size()).isEqualTo(1);

        for (MemberDto memberDto : memberDtos) {
            System.out.println("memberDto = " + memberDto);
        }
    }

    private List<MemberDto> searchMember3(String usernameParam, Integer ageParam) {
        return jpaQueryFactory
                .select(Projections
                        .constructor(MemberDto.class, member.username, member.age))
                .from(member)
                .where(member.username.eq(usernameParam)
                        .and(member.age.eq(ageParam)))
                .fetch();
    }

    @Test
    public void bulkUpdate() {
        long updateCnt = jpaQueryFactory
                .update(member)
                .set(member.username, "비회원")
                .where(member.age.goe(28))
                .execute();

        System.out.println("updateCnt = " + updateCnt);

        List<Member> fetch = jpaQueryFactory
                .selectFrom(member)
                .fetch();
    }


}
