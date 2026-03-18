package org.example.farmrecommendsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 应用日志条目（供管理员查看，用于排查 Bug、AI 输出等）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppLogEntry {
    /** 时间 */
    private LocalDateTime time;
    /** 级别：INFO, WARN, ERROR, DEBUG */
    private String level;
    /** 模块：AI, AUTH, ANALYSIS, SYS 等 */
    private String module;
    /** 简短描述 */
    private String message;
    /** 详细信息（如请求参数、响应摘要、异常栈等） */
    private String detail;
}
