package org.example.farmrecommendsystem.service;

import org.example.farmrecommendsystem.dto.AppLogEntry;

import java.util.List;
import java.util.Map;

/**
 * 应用日志服务（内存存储，仅管理员可查看，用于排查 Bug、AI 输出等）
 */
public interface AppLogService {

    /**
     * 记录一条日志
     */
    void log(String level, String module, String message, String detail);

    /**
     * 分页查询日志，仅返回在内存中保留的条目
     * @param page 从 1 开始
     * @param pageSize 每页条数
     * @param level 级别过滤，空则不过滤
     * @param module 模块过滤，空则不过滤
     * @return { "list": [...], "total": number }
     */
    Map<String, Object> getLogs(int page, int pageSize, String level, String module);
}
