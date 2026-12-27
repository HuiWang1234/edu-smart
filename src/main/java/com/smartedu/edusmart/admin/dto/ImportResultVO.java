package com.smartedu.edusmart.admin.dto;

import lombok.Data;

import java.util.List;

/** CSV 批量导入结果报告 */
@Data
public class ImportResultVO {
    private int total;
    private int success;
    private int fail;
    private List<RowResult> rows;

    @Data
    public static class RowResult {
        private int line;
        private String studentNo;
        private String username;
        private boolean ok;
        private String message;
    }
}
