package study.querydslstudy.repository;

import study.querydslstudy.dto.MemberSearchCond;
import study.querydslstudy.dto.MemberTeamDto;

import java.util.List;

public interface MemberRepositoryCustom {
    List<MemberTeamDto> search(MemberSearchCond condition);
}
