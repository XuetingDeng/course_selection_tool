package com.example.courseselection.service;

import com.example.courseselection.dto.ProcessResult;
import com.example.courseselection.dto.SearchRequest;
import com.example.courseselection.entity.EnrollRecord;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class EnrollService {
    private static final List<String> COURSE_TYPES = List.of("公共课", "专业课", "选修课");
    private static final Comparator<EnrollRecord> RECORD_COMPARATOR = Comparator
            .comparing(EnrollRecord::getStudentId)
            .thenComparing(EnrollRecord::getCourseId);

    private final ConcurrentHashMap<String, EnrollRecord> recordStore = new ConcurrentHashMap<>();

    public EnrollService() {
        importRecords(List.of(
                new EnrollRecord("S000001", "C000001", "Java程序设计", "专业课"),
                new EnrollRecord("S000002", "C000003", "计算机网络", "公共课"),
                new EnrollRecord("S000001", "C000002", "大学英语", "公共课"),
                new EnrollRecord("S000003", "C000004", "音乐鉴赏", "选修课")
        ));
    }

    public ProcessResult importCsv(String csvText) {
        List<EnrollRecord> records = parseCsv(csvText);
        return importRecords(records);
    }

    public ProcessResult importRecords(List<EnrollRecord> records) {
        for (EnrollRecord record : records) {
            EnrollRecord normalized = normalizeRecord(record);
            recordStore.putIfAbsent(buildKey(normalized.getStudentId(), normalized.getCourseId()), normalized);
        }
        return buildResult(getAllSortedRecords(), "导入成功，已完成去重、排序和分类处理");
    }

    public ProcessResult getAllRecords() {
        return buildResult(getAllSortedRecords(), "查询成功");
    }

    public ProcessResult search(SearchRequest request) {
        List<EnrollRecord> matchedRecords = getAllSortedRecords().stream()
                .filter(record -> matches(record.getStudentId(), request.getStudentId()))
                .filter(record -> matches(record.getCourseId(), request.getCourseId()))
                .filter(record -> matches(record.getCourseName(), request.getCourseName()))
                .filter(record -> matches(record.getCourseType(), request.getCourseType()))
                .toList();

        if (matchedRecords.isEmpty()) {
            return buildResult(List.of(), "无匹配选课记录");
        }
        return buildResult(matchedRecords, "查询成功");
    }

    /**
     * 第一题基础处理工具：接收列表，按学生ID+课程ID去重，再排序并逐行打印。
     */
    public List<EnrollRecord> processBasicRecords(List<EnrollRecord> records) {
        Map<String, EnrollRecord> uniqueRecords = new LinkedHashMap<>();
        for (EnrollRecord record : records) {
            EnrollRecord normalized = normalizeRecord(record);
            uniqueRecords.putIfAbsent(buildKey(normalized.getStudentId(), normalized.getCourseId()), normalized);
        }

        List<EnrollRecord> processedRecords = uniqueRecords.values().stream()
                .sorted(RECORD_COMPARATOR)
                .toList();
        processedRecords.forEach(System.out::println);
        return processedRecords;
    }

    private List<EnrollRecord> parseCsv(String csvText) {
        if (csvText == null || csvText.isBlank()) {
            return List.of();
        }

        List<EnrollRecord> records = new ArrayList<>();
        String[] lines = csvText.split("\\R");
        for (String line : lines) {
            if (line == null || line.isBlank()) {
                continue;
            }
            String[] columns = line.split(",", -1);
            if (columns.length < 3) {
                continue;
            }
            String studentId = columns[0].trim();
            String courseId = columns[1].trim();
            String courseName = columns[2].trim();
            String courseType = columns.length >= 4 ? columns[3].trim() : "";
            records.add(new EnrollRecord(studentId, courseId, courseName, courseType));
        }
        return records;
    }

    private EnrollRecord normalizeRecord(EnrollRecord record) {
        String courseType = normalizeCourseType(record.getCourseType(), record.getCourseId(), record.getCourseName());
        return new EnrollRecord(
                nullToBlank(record.getStudentId()).toUpperCase(Locale.ROOT),
                nullToBlank(record.getCourseId()).toUpperCase(Locale.ROOT),
                nullToBlank(record.getCourseName()),
                courseType
        );
    }

    private String normalizeCourseType(String courseType, String courseId, String courseName) {
        String trimmedType = nullToBlank(courseType).trim();
        if (COURSE_TYPES.contains(trimmedType)) {
            return trimmedType;
        }

        String name = nullToBlank(courseName);
        if (name.contains("英语") || name.contains("体育") || name.contains("思政") || name.contains("计算机网络")) {
            return "公共课";
        }
        if (name.contains("Java") || name.contains("程序") || name.contains("数据结构") || name.contains("算法")) {
            return "专业课";
        }
        if (nullToBlank(courseId).compareToIgnoreCase("C000100") >= 0) {
            return "选修课";
        }
        return "选修课";
    }

    private ProcessResult buildResult(List<EnrollRecord> records, String message) {
        records.forEach(System.out::println);
        Map<String, List<EnrollRecord>> grouped = records.stream()
                .collect(Collectors.groupingBy(
                        EnrollRecord::getCourseType,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
        return new ProcessResult(records, grouped, message);
    }

    private List<EnrollRecord> getAllSortedRecords() {
        return recordStore.values().stream()
                .sorted(RECORD_COMPARATOR)
                .toList();
    }

    private boolean matches(String source, String keyword) {
        String cleanKeyword = nullToBlank(keyword).trim();
        if (cleanKeyword.isEmpty()) {
            return true;
        }
        return nullToBlank(source).toLowerCase(Locale.ROOT).contains(cleanKeyword.toLowerCase(Locale.ROOT));
    }

    private String buildKey(String studentId, String courseId) {
        return studentId + "|" + courseId;
    }

    private String nullToBlank(String value) {
        return value == null ? "" : value.trim();
    }
}
