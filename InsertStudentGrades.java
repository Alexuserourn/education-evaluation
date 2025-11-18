import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Random;

/**
 * 学生成绩批量导入程序
 * 使用JDBC将学生成绩数据批量导入数据库
 */
public class InsertStudentGrades {

    // 数据库连接信息（请根据实际情况修改）
    private static final String DB_URL = "jdbc:mysql://localhost:3306/education_evaluation?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";  // 修改为你的数据库用户名
    private static final String DB_PASSWORD = "password";  // 修改为你的数据库密码

    public static void main(String[] args) {
        // 学生ID列表
        String[] studentIds = {
            "201602112045", "201713138016", "201713138038", "201713138074", 
            "201801109068", "201801125026", "201801125098", "201802128053", 
            "201802131022", "201802131024", "201803164198", "201804135075", 
            "201806186091", "201808139009", "201808141007", "201809154022", 
            "201813138001", "201813138002", "201813138003", "201813138005", 
            "201813138006", "201813138007", "201813138008", "201813138010", 
            "201813138011", "201813138012", "201813138013", "201813138015", 
            "201813138017", "201813138019", "201813138021", "201813138023", 
            "201813138026", "201813138028", "201813138032", "201813138035", 
            "201813138037", "201813138038", "201813138039", "201813138040", 
            "201813138041", "201813138043", "201813138045", "201813138046", 
            "201813138047", "201813138048", "201813138049", "201813138050", 
            "201813138051", "201813138052", "201813138053", "201813138054", 
            "201813138057", "201813138059", "201813138060", "201813138062", 
            "201813138064", "201813138067", "201813138068", "201813138072", 
            "201813138074", "201813138076", "201813138077"
        };

        // 获取数据库连接
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            System.out.println("数据库连接成功！");
            
            // 先删除考试ID为5的所有记录（可选）
            String deleteSQL = "DELETE FROM student_grades WHERE exam_id = ?";
            try (PreparedStatement pstmtDelete = conn.prepareStatement(deleteSQL)) {
                pstmtDelete.setInt(1, 5);
                int deletedRows = pstmtDelete.executeUpdate();
                System.out.println("已删除 " + deletedRows + " 条旧记录。");
            }
            
            // 准备插入语句
            String insertSQL = "INSERT INTO student_grades (student_id, exam_id, class_score, lab_score, project_score) VALUES (?, ?, ?, ?, ?)";
            
            // 创建随机数生成器
            Random random = new Random();
            
            // 开始计时
            long startTime = System.currentTimeMillis();
            
            // 设置为手动提交事务
            conn.setAutoCommit(false);
            
            try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
                // 批量插入所有学生的成绩
                for (String studentId : studentIds) {
                    pstmt.setString(1, studentId);      // 学生ID
                    pstmt.setInt(2, 5);                 // 考试ID固定为5
                    pstmt.setInt(3, random.nextInt(100)); // 课堂成绩，0-99的随机数
                    pstmt.setInt(4, random.nextInt(100)); // 上机成绩，0-99的随机数
                    pstmt.setInt(5, random.nextInt(100)); // 项目成绩，0-99的随机数
                    
                    pstmt.addBatch();  // 添加到批处理
                }
                
                // 执行批处理
                int[] results = pstmt.executeBatch();
                
                // 提交事务
                conn.commit();
                
                // 统计插入的行数
                int totalInserted = 0;
                for (int result : results) {
                    if (result > 0) {
                        totalInserted++;
                    }
                }
                
                // 结束计时
                long endTime = System.currentTimeMillis();
                
                System.out.println("成功插入 " + totalInserted + " 条学生成绩记录。");
                System.out.println("耗时: " + (endTime - startTime) + " 毫秒");
            }
            
        } catch (SQLException e) {
            System.err.println("数据库操作失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 