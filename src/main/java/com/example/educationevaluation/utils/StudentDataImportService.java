package com.example.educationevaluation.utils;

import com.example.educationevaluation.entity.Student;
import com.example.educationevaluation.repository.StudentRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
@Service
public class StudentDataImportService {

    @Autowired
    private StudentRepository studentRepository; // 注入StudentRepository接口

    @Transactional
    public String importStudentDataFromXLS(String filePath) throws IOException {
        FileInputStream fileInputStream = new FileInputStream(new File(filePath));
        Workbook workbook = new XSSFWorkbook(fileInputStream);
        Sheet sheet = workbook.getSheetAt(0); // 获取第一个sheet
        Row headerRow = sheet.getRow(0); // 获取表头行

        // 检查表头是否符合要求
        if (!isValidHeader(headerRow)) {
            workbook.close();
            return "表头不符合要求";
        }

        List<Student> students = new ArrayList<>();

        // 从第二行开始读取数据
        for (int i = 1; i <= sheet.getPhysicalNumberOfRows(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            Student student = new Student();
            student.setStudentId(row.getCell(0).getStringCellValue()); // 学号
            student.setStudentName(row.getCell(1).getStringCellValue()); // 姓名
            student.setCollegeName(row.getCell(2).getStringCellValue()); // 学院
            student.setClassName(row.getCell(3).getStringCellValue()); // 班级
            student.setGradeYear(row.getCell(4).getStringCellValue()); // 年级

            // 填充密码字段，默认使用学号
            student.setPassword(student.getStudentId());

            students.add(student);
        }

        // 将数据保存到数据库
        studentRepository.saveAll(students);
        workbook.close();
        return "学生数据导入成功";
    }

    private static boolean isValidHeader(Row headerRow) {
        if (headerRow == null) return false;

        // 检查列数是否符合要求，表头必须包含：学号、姓名、学院、班级、年级
        return headerRow.getPhysicalNumberOfCells() >= 5 &&
                "学号".equals(headerRow.getCell(0).getStringCellValue()) &&
                "姓名".equals(headerRow.getCell(1).getStringCellValue()) &&
                "学院".equals(headerRow.getCell(2).getStringCellValue()) &&
                "班级".equals(headerRow.getCell(3).getStringCellValue()) &&
                "年级".equals(headerRow.getCell(4).getStringCellValue());
    }
}
