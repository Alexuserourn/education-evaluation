<template>
  <h2><strong>批改试卷页面</strong></h2>
  <div class="grading-page">
    <div v-for="(item, index) in gradingData" :key="index" class="grading-item">
      <div class="question">
        <h3>{{ item.questionNumber }} 题: {{ item.questionContent }} （{{item.score}}分）</h3>
        <p><strong>参考答案:</strong> {{ item.correctAnswer }}</p>
      </div>
      <div class="student-answer">
        <p><strong>学生作答:</strong> {{ item.studentAnswer }}</p>
      </div>
      <div class="score-input">
        <label for="score">评分:</label>
        <input
            v-model="item.scoreInput"
            type="number"
            min="0"
            :max="item.score"
            placeholder="0到满分"
            class="score-field"
        />
        <button @click="submitScore(item.answerId, item.scoreInput)" class="score-button">确认评分</button>
      </div>
      <div v-if="item.errorMessage" class="error-message">{{ item.errorMessage }}</div>
    </div>
  </div>
  <h2><strong>平时分管理</strong></h2>
  <table class="grades-table">
    <thead>
    <tr>
      <th>学号</th>
      <th>姓名</th>
      <th>班级</th>
      <th>学院</th>
      <th>年级</th>
      <th>课堂成绩</th>
      <th>实验成绩</th>
      <th>大作业成绩</th>
      <th>操作</th>
    </tr>
    </thead>
    <tbody>
    <tr v-for="(grade, index) in studentGrades" :key="index">
      <td>{{ grade.studentId }}</td>
      <td>{{ grade.studentName }}</td>
      <td>{{ grade.className }}</td>
      <td>{{ grade.collegeName }}</td>
      <td>{{ grade.gradeYear }}</td>
      <td>{{ grade.classScore !== null ? grade.classScore : '待编辑' }}</td>
      <td>{{ grade.labScore !== null ? grade.labScore : '待编辑' }}</td>
      <td>{{ grade.projectScore !== null ? grade.projectScore : '待编辑' }}</td>
      <td>
        <button @click="editGrade(grade)" class="edit-button">编辑</button>
      </td>
    </tr>
    </tbody>
  </table>
  <el-dialog v-model="showEditModal" title="编辑平时分" width="500px">
    <el-form :model="editForm" label-width="100px">
      <el-form-item label="课堂成绩">
        <el-input-number v-model="editForm.classScore" :min="0" :max="100" />
      </el-form-item>

      <el-form-item label="实验成绩">
        <el-input-number v-model="editForm.labScore" :min="0" :max="100" />
      </el-form-item>

      <el-form-item label="大作业成绩">
        <el-input-number v-model="editForm.projectScore" :min="0" :max="100" />
      </el-form-item>
    </el-form>

    <template #footer>
    <span class="dialog-footer">
      <el-button @click="showEditModal = false">取消</el-button>
      <el-button type="primary" @click="submitEditedGrade">保存</el-button>
    </span>
    </template>
  </el-dialog>



</template>

<script>
import axios from 'axios';

export default {
  data() {
    return {
      showEditModal: false,  // 控制编辑弹窗的显示
      editForm: {
        studentId: '',
        examId: '',
        classScore: '',
        labScore: '',
        projectScore: ''
      },
      examId: this.$route.params.examId,  // Get examId from route params
      gradingData: [], // This will hold the list of GradingPageDTO
      studentGrades: [] // 新增存储学生的平时分数据
    }
  },
  methods: {
    editGrade(grade) {
      this.editForm = {
        studentId: grade.studentId,
        examId: this.examId,
        classScore: grade.classScore ?? null,
        labScore: grade.labScore ?? null,
        projectScore: grade.projectScore ?? null
      };
      this.showEditModal = true;
    },

    async submitEditedGrade() {
      try {
        await axios.post('/api/grades/update', this.editForm);
        this.showEditModal = false;  // 关闭弹窗
        this.fetchStudentGrades();   // 重新加载数据
      } catch (error) {
        console.error("提交成绩失败:", error);
      }
    },
    async fetchStudentGrades() {
      try {
        const response = await axios.get(`/api/grades/exam/${this.examId}`);
        this.studentGrades = response.data;
      } catch (error) {
        console.error("Failed to fetch student grades:", error);
      }
    },
    // Call backend API to get the grading data
    async fetchGradingData() {
      try {
        const response = await axios.get(`/api/grade/gradingPage?examId=${this.examId}`);
        this.gradingData = response.data.map(item => ({
          ...item,
          scoreInput: '',  // Initialize input for score
          errorMessage: '' // Initialize error message
        }));
      } catch (error) {
        console.error("Failed to fetch grading data:", error);
      }
    },

    // Handle the score submission
    submitScore(answerId, scoreInput) {
      // Check if the score input is valid
      const score = parseInt(scoreInput, 10);
      const maxScore = this.gradingData.find(item => item.answerId === answerId).score;

      if (isNaN(score) || score < 0 || score > maxScore) {
        // If invalid score, show error message
        const item = this.gradingData.find(item => item.answerId === answerId);
        item.errorMessage = `Please enter a valid score between 0 and ${maxScore}.`;
        return;
      }

      // If valid, send score to backend (Implementation of sending score is omitted for now)
      this.sendScoreToBackend(answerId, score);
    },

    // Send the score to backend API
    async sendScoreToBackend(answerId, score) {
      try {
        // Use axios to send the score to the backend
        const response = await axios.put('/api/grade/submitScore', {
          answerId: answerId,
          score: score
        });

        // Handle success: After successful score submission, refresh the grading data
        console.log("Score submitted:", response.data);

        // Fetch the updated data
        this.fetchGradingData();

      } catch (error) {
        console.error("Failed to submit score:", error);
      }
    }
  },
  mounted() {
    this.fetchGradingData();  // Fetch data when component is mounted
    this.fetchStudentGrades(); // 获取平时分数据
  }
}
</script>


<style scoped>
.grading-page {
  margin: 20px auto;
  max-width: 900px;
  background: #f9f9f9;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0px 4px 10px rgba(0, 0, 0, 0.1);
}

.grading-item {
  margin-bottom: 20px;
  padding: 15px;
  border-radius: 8px;
  background: white;
  box-shadow: 0px 2px 6px rgba(0, 0, 0, 0.08);
  transition: transform 0.2s ease-in-out;
}

.grading-item:hover {
  transform: translateY(-2px);
}

.question {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 10px;
}

.student-answer {
  font-size: 16px;
  padding: 10px;
  background: #f4f4f4;
  border-radius: 5px;
}

.score-input {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 10px;
}

.score-field {
  padding: 8px;
  width: 80px;
  border: 1px solid #ccc;
  border-radius: 5px;
  font-size: 16px;
}

.score-button {
  padding: 8px 15px;
  background: #4CAF50;
  color: white;
  font-size: 16px;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  transition: background 0.3s ease;
}

.score-button:hover {
  background: #388E3C;
}

.error-message {
  color: red;
  margin-top: 5px;
  font-size: 14px;
}

.grades-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 20px;
}

.grades-table th,
.grades-table td {
  padding: 12px;
  border: 1px solid #ddd;
  text-align: center;
}

.grades-table th {
  background: #4CAF50;
  color: white;
  font-weight: bold;
}

.grades-table tr:nth-child(even) {
  background: #f2f2f2;
}

.edit-button {
  padding: 6px 12px;
  background: #007BFF;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background 0.3s ease;
}

.edit-button:hover {
  background: #0056b3;
}

.el-dialog {
  border-radius: 10px;
}

.dialog-footer {
  text-align: right;
}

</style>
