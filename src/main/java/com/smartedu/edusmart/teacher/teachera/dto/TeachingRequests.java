package com.smartedu.edusmart.teacher.teachera.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

public final class TeachingRequests {
    private TeachingRequests() {}

    public record Course(String name,String code,String outline,String intro,String status,Set<Long> classes){}
    public record Work(long course,long groupId,String title,String requirement,OffsetDateTime start,
                       OffsetDateTime deadline,String attachment,String filename){}
    public record Grade(BigDecimal score,String comment){}
    public record Type(String code,String name){}
    public record Option(String key,String text){}
    public record Question(long type,String stem,List<Option> options,String answer,String analysis,
                           String difficulty,Set<Long> knowledge){}
    public record Batch(Set<Long> ids,String difficulty){}
}
