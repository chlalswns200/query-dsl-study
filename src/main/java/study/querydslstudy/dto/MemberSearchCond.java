package study.querydslstudy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberSearchCond {

    private String username;
    private String teamName;
    private Integer ageGoe;
    private Integer ageLoe;
}
