package study.querydslstudy.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import study.querydslstudy.dto.MemberSearchCond;
import study.querydslstudy.dto.MemberTeamDto;

import java.util.List;

public interface MemberRepositoryCustom {
    List<MemberTeamDto> search(MemberSearchCond condition);
    Page<MemberTeamDto> searchPageSimple(MemberSearchCond condition, Pageable pageable);
    Page<MemberTeamDto> searchPageComplex(MemberSearchCond condition, Pageable pageable);
}
