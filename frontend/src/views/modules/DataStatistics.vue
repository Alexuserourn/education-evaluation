<template>
  <div class="data-statistics">
    <h2>考试成绩统计</h2>
    <div class="exam-search">
      <el-input v-model="examQuery" placeholder="请输入考试名称(支持模糊查询)" clearable />
      <el-button type="primary" @click="searchExam">查询考试</el-button>
    </div>
    <div v-if="examId">
      <h2>已选择考试 ID: {{ examId }}</h2>

      <!-- 期末考试成绩占比 -->
      <p>期末考试成绩占比</p>
      <div class="final-exam-weight">
        <el-input-number v-model="finalExamWeight" :min="0" :max="1" step="0.01" label="期末考试成绩占比" />
      </div>

      <!-- 课程目标数量 -->
      <p>课程目标数量</p>
      <div class="course-goals">
        <el-input-number v-model="courseGoalCount" :min="1" :max="6" label="课程目标数量" @change="generateGoalInputs" />
      </div>

      <!-- 动态生成课程目标的绑定 -->
      <div v-if="courseGoalCount > 0">
        <div v-for="(goal, index) in courseGoals" :key="index" class="goal-inputs">
          <h3>课程目标 {{ index + 1 }}</h3>
          <div class="note-text">注意：此处显示的是题目序号，系统内部将正确使用题目ID</div>
          <el-select v-model="goal.examPaperQuestions" multiple placeholder="选择绑定的题目" :options="examQuestionsOptions">
            <el-option 
              v-for="(question, idx) in examQuestionsOptions" 
              :key="idx" 
              :label="'题目' + question.question_number" 
              :value="question.exam_paper_question_id" />
          </el-select>
          <el-table :data="goal.scores" style="width: 100%">
            <el-table-column label="实验成绩" prop="lab_score">
              <template v-slot="scope">
                <el-input-number v-model="scope.row.lab_score" :min="0" :max="1" step="0.01" />
              </template>
            </el-table-column>
            <el-table-column label="课程项目成绩" prop="project_score">
              <template v-slot="scope">
                <el-input-number v-model="scope.row.project_score" :min="0" :max="1" step="0.01" />
              </template>
            </el-table-column>
            <el-table-column label="课堂表现成绩" prop="class_score">
              <template v-slot="scope">
                <el-input-number v-model="scope.row.class_score" :min="0" :max="1" step="0.01" />
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>

      <el-button type="success" @click="submitData">提交</el-button>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  data() {
    return {
      examQuery: '',
      examId: null,
      finalExamWeight: 0.5,
      courseGoalCount: 1,
      courseGoals: [],
      examQuestionsOptions: [],
      examData: [],  // 存储获取到的考试数据
      questionsMap: {} // 存储试卷题目ID到题目ID的映射
    };
  },
  mounted() {
    this.generateGoalInputs(); // 初始化时生成课程目标
  },
  methods: {
    async searchExam() {
      if (!this.examQuery) {
        this.$message.warning("请输入考试名称！");
        return;
      }
      try {
        const response = await axios.get(`/api/exams/search`, { params: { name: this.examQuery } });
        if (response.data && response.data.id) {
          this.examId = response.data.id;
          
          // 请求试卷题目详情，获取题目ID和题号
          const paperQuestionsResponse = await axios.get(`/api/exam-paper-questions/get-exam-paper-questions`, {
            params: { examId: this.examId }
          });
          
          if (paperQuestionsResponse.data && paperQuestionsResponse.data.length > 0) {
            // 构建题目选项
            this.examQuestionsOptions = paperQuestionsResponse.data.map(question => ({
              exam_paper_question_id: question.examPaperQuestionId,
              question_id: question.questionId,
              question_number: question.questionNumber
            }));
            
            // 构建映射关系，用于后续提交时转换
            this.questionsMap = {};
            paperQuestionsResponse.data.forEach(question => {
              this.questionsMap[question.examPaperQuestionId] = question.questionId;
            });
            
            // 获取学生成绩数据
            const examDataResponse = await axios.get(`/api/exams/${this.examId}/scores`);
            if (examDataResponse.data) {
              this.examData = examDataResponse.data;
              this.$message.success("考试查询成功！");
            } else {
              this.$message.error("未找到相关考试成绩数据！");
            }
          } else {
            this.$message.error("未找到试卷题目数据！");
          }
        } else {
          this.$message.error("未找到相关考试！");
        }
      } catch (error) {
        console.error("查询考试失败:", error);
        this.$message.error("查询失败，请稍后重试！");
      }
    },

    // 生成课程目标的输入框和表格
    generateGoalInputs() {
      const goals = [];
      for (let i = 0; i < this.courseGoalCount; i++) {
        goals.push({
          examPaperQuestions: [], // 绑定的题目
          scores: [
            { lab_score: 0, project_score: 0, class_score: 0 } // 初始化三个分数项
          ]
        });
      }
      this.courseGoals = goals;
    },

    // 提交数据
    submitData() {
      // 校验平时成绩的总占比
      const totalScores = this.courseGoals.reduce((total, goal) => {
        return total + goal.scores.reduce((sum, score) => sum + score.lab_score + score.project_score + score.class_score, 0);
      }, 0);

      const nonExamWeight = 1 - this.finalExamWeight;
      if (Math.abs(totalScores - nonExamWeight) > 0.00001) {
        this.$message.error(`平时成绩的总占比必须等于 ${nonExamWeight}`);
        return;
      }

      // 校验每个题目都绑定了一个课程目标
      const allQuestions = new Set();
      this.courseGoals.forEach(goal => {
        goal.examPaperQuestions.forEach(q => {
          if (allQuestions.has(q)) {
            this.$message.error(`题目 ${q} 绑定了多个课程目标！`);
            return;
          }
          allQuestions.add(q);
        });
      });

      // 将处理后的数据保存到Vuex中
      const formattedCourseGoals = this.courseGoals.map(goal => {
        return {
          // 使用映射转换exam_paper_question_id到question_id
          examPaperQuestions: goal.examPaperQuestions,
          scores: [...goal.scores]
        };
      });

      // 提交数据到 Vuex
      this.$store.dispatch('saveExamData', {
        examQuery: this.examQuery,
        examId: this.examId,
        finalExamWeight: this.finalExamWeight,
        courseGoalCount: this.courseGoalCount,
        courseGoals: formattedCourseGoals,
        examQuestionsOptions: this.examQuestionsOptions,
        examData: this.examData,
        questionsMap: this.questionsMap // 保存映射关系
      });
      this.$message.success("数据提交成功！");
      // 跳转到 StatisticsPage 页面
      this.$router.push({ name: 'StatisticsDetailsPage' });
    }
  }
};
</script>


<style scoped>
/* 样式自定义 */
.data-statistics {
  padding: 20px;
}

.exam-search {
  margin-bottom: 20px;
}

.final-exam-weight {
  margin-bottom: 20px;
}

.course-goals {
  margin-bottom: 20px;
}

.goal-inputs {
  margin-bottom: 20px;
}

.note-text {
  color: #E6A23C;
  font-size: 0.8rem;
  margin-bottom: 5px;
}
</style>
