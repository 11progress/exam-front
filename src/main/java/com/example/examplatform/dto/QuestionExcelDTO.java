package com.example.examplatform.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class QuestionExcelDTO {

    @ExcelProperty("题目内容")
    private String content;

    @ExcelProperty("题型")
    private String type;        // SINGLE_CHOICE / FILL_BLANK / SHORT_ANSWER / DESIGN / COMPREHENSIVE

    @ExcelProperty("满分")
    private Integer score;

    @ExcelProperty("课程目标")
    private Integer courseTarget; // 1/2/3/4

    @ExcelProperty("选项")
    private String options;       // 选择题填JSON，其他题型留空

    @ExcelProperty("参考答案")
    private String answer;
}