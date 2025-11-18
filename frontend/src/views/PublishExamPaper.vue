<template>
  <div class="publish-exam-paper">
    <!-- 题目列表 -->
    <h2>题库</h2>
    <!-- 提示文本 -->
    <p class="tip">tips：1，输入题序格式如3.2.4，为第三大题第二小题第四问。若主观题分成多个小问，注意每个小问需单独上传到题库。</p>
    <p class="tip"> 2，组卷要求题目总分为100。</p>

    <table style="width: 100%; border-collapse: collapse;">
      <thead>
      <tr>
        <th style="width: 60px; text-align: center;">
          <input type="checkbox" @change="handleSelectAll($event)" />
        </th>
        <th style="width: 400px;">题目内容</th>
        <th style="width: 180px;">题目类型</th>
        <th style="width: 200px;">正确答案</th>
        <th style="width: 100px;">分值</th>
        <th style="width: 180px;">题序</th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="(question) in questions" :key="question.id">
        <td style="text-align: center;">
          <input type="checkbox" v-model="question.selected" />
        </td>
        <td>{{ question.content }}</td>
        <td>{{ question.type }}</td>
        <td>{{ question.correctAnswer }}</td>
        <td>{{ question.score }}</td>
        <td>
          <input v-model="question.sequence" placeholder="输入题序：格式如3.2.4" size="small" />
        </td>
      </tr>
      </tbody>
    </table>

    <!-- 总分值 -->
    <div class="total-score">
      <span>总分值：{{ totalScore }}</span>
    </div>

    <!-- 完成组卷按钮 -->
    <el-button type="primary" @click="publishExamPaper">完成组卷</el-button>

    <!-- 提示信息 -->
    <el-dialog
        title="提示"
        v-model="dialogVisible"
        :close-on-click-modal="false"
        :show-close="false"
    >
      <span>{{ dialogMessage }}</span>
      <template #footer>
        <el-button @click="dialogVisible = false" type="primary">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'PublishExamPaper',
  data() {
    return {
      examId: this.$route.params.examId, // 从路由参数中获取 examId
      questions: [], // 存储题目数据
      dialogVisible: false, // 控制提示弹窗显示
      dialogMessage: '', // 弹窗显示的消息
    };
  },
  mounted() {
    this.fetchQuestions(); // 页面加载时获取所有题目
  },
  methods: {
    // 获取所有题目
    fetchQuestions() {
      axios.get(`http://localhost:8080/api/questions`)
          .then((response) => {
            console.log('Fetched questions:', response.data);
            this.questions = response.data.map((question) => ({
              ...question,
              selected: false, // 初始时没有题目被选中
              sequence: '', // 初始化题序
            }));
            console.log('question structure:', this.questions);
          })
          .catch((error) => {
            console.error('Error fetching questions:', error);
          });
    },

    // 处理全选/取消全选操作
    handleSelectAll(event) {
      const isChecked = event.target.checked;
      this.questions.forEach((question) => {
        question.selected = isChecked;
      });
    },

    // 完成组卷
    publishExamPaper() {
      if (this.totalScore !== 100) {
        this.dialogMessage = '总分值不为100，请重新选择或调整分值';
        this.dialogVisible = true;
        return;
      }

      const selectedQuestions = this.questions
          .filter((question) => question.selected)
          .map((question) => ({
            examId: this.examId,
            questionId: question.id,
            sequence: question.sequence, // 使用用户输入的题序
          }));

      axios.post('http://localhost:8080/api/exam-paper-questions/publish', selectedQuestions)
          .then(() => {
            this.dialogMessage = '试卷发布成功！';
            this.dialogVisible = true;
          })
          .catch((error) => {
            this.dialogMessage = '发布试卷失败，请稍后再试';
            this.dialogVisible = true;
            console.error('Error publishing exam paper:', error);
          });
    },
  },
  computed: {
    // 计算属性：根据选中的题目计算总分
    totalScore() {
      return this.questions
          .filter((question) => question.selected)
          .reduce((total, question) => total + (parseFloat(question.score) || 0), 0);
    },
  },
};
</script>

<style scoped>
.tip {
  color: #f56c6c;
  font-size: 14px;
  margin-bottom: 20px;
  font-weight: 500;
}
.publish-exam-paper {
  padding: 20px;
}

.total-score {
  margin-top: 20px;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  padding: 10px;
  text-align: left;
  border: 1px solid #ddd;
}

input[type="checkbox"] {
  margin: 0;
}

input[type="text"], input[type="number"] {
  width: 100%;
  padding: 5px;
  box-sizing: border-box;
}
</style>
