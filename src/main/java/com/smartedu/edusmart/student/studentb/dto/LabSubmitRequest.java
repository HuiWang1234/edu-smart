package com.smartedu.edusmart.student.studentb.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 提交实验代码 */
@Data
public class LabSubmitRequest {
    @NotNull(message = "实验 ID 不能为空")
    private Long experimentId;

    @NotBlank(message = "代码不能为空")
    private String codeText;

    /** 语言可省略，默认取实验配置的语言 */
    private String language;
}
