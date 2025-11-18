<template>
  <div class="student-dashboard">
    <h2>欢迎用户 {{ studentName }}</h2>
    <div class="exam-list">
      <h3>已组卷考试</h3>
      <el-table :data="exams" style="width: 100%">
        <el-table-column label="考试名称" prop="subjectName"></el-table-column>
        <el-table-column label="教师" :formatter="formatTeacherName"></el-table-column>
        <el-table-column label="开始时间" prop="startTime"></el-table-column>
        <el-table-column label="结束时间" prop="endTime"></el-table-column>
        <el-table-column label="操作">
          <template v-slot="scope">
            <el-button
                type="primary"
                @click="goToExamDetails(scope.row.examId)"
            >
              去考试
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  data() {
    return {
      studentId: '',
      studentName: '',
      exams: [], // 存储考试列表
    };
  },
  created() {
    // 获取本地存储的 studentId
    this.studentId = localStorage.getItem('studentId');
    if (this.studentId) {
      this.fetchStudentInfo();
      this.fetchExams();
    }
  },
  methods: {
    // 获取学生信息
    fetchStudentInfo() {
      axios
          .get(`http://localhost:8080/api/auth/student/${this.studentId}`)
          .then((response) => {
            if (response.data) {
              this.studentName = response.data.studentName;  // 显示学生姓名
            }
          })
          .catch((error) => {
            console.error('获取学生信息失败:', error);
          });
    },
    // 获取已组卷的考试
    fetchExams() {
      axios
          .get('http://localhost:8080/api/exams') // 获取所有考试
          .then((response) => {
            const exams = response.data;
            // 获取每个考试的教师姓名
            const teacherRequests = exams.map((exam) =>
                axios.get(`http://localhost:8080/api/exams/teachers/${exam.teacherId}`)
            );

            axios
                .all(teacherRequests)
                .then(
                    axios.spread((...teacherResponses) => {
                      exams.forEach((exam, index) => {
                        exam.teacherName = teacherResponses[index].data;
                      });

                      // 获取每个考试是否已组卷
                      const paperRequests = exams.map((exam) =>
                          axios.get(`http://localhost:8080/api/exam-paper-questions/exists?examId=${exam.examId}`)
                      );

                      axios
                          .all(paperRequests)
                          .then(
                              axios.spread((...paperResponses) => {
                                exams.forEach((exam, index) => {
                                  exam.hasExamPaper = paperResponses[index].data;
                                });

                                // 只显示已组卷的考试
                                this.exams = exams.filter((exam) => exam.hasExamPaper);
                              })
                          )
                          .catch((error) => {
                            console.error('Error fetching exam paper statuses:', error);
                          });
                    })
                )
                .catch((error) => {
                  console.error('Error fetching teacher names:', error);
                });
          })
          .catch((error) => {
            console.error('Error fetching exams:', error);
          });
    },
    // 跳转到考试详情页面
    goToExamDetails(examId) {
      this.$router.push({ name: 'ExamDetails', params: { studentId: this.studentId, examId } });
    },
    // 格式化教师姓名显示
    formatTeacherName(row) {
      return row.teacherName || '未知教师';
    },
  },
};
</script>

<style scoped>
.student-dashboard {
  text-align: center;
  padding: 20px;
}

h2 {
  font-size: 24px;
  font-weight: bold;
  color: #42b983;
}

.exam-list {
  margin-top: 20px;
}

.el-table {
  width: 100%;
  margin-top: 20px;
}
</style>
