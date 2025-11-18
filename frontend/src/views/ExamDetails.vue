<script>
import axios from 'axios';

export default {
  data() {
    return {
      studentId: this.$route.params.studentId,
      examId: this.$route.params.examId,
      questions: [],
      answers: {} // 结构: { questionId: "学生作答内容" }
    };
  },
  mounted() {
    console.log('examId:', this.examId);
    if (!this.examId) {
      console.error("examId is missing from the route parameters.");
      return;
    }

    axios
        .get(`http://localhost:8080/api/exam-paper-questions/get-exam-paper-questions`, {
          params: { examId: this.examId }
        })
        .then((response) => {
          this.questions = response.data.sort((a, b) => {
            const [mainA, subA] = a.questionNumber.split('.').map(Number);
            const [mainB, subB] = b.questionNumber.split('.').map(Number);
            return mainA !== mainB ? mainA - mainB : subA - subB;
          });

          this.checkIfExamAnswered();
        })
        .catch((error) => {
          console.error('Error fetching exam questions:', error);
        });
  },
  methods: {
    async checkIfExamAnswered() {
      try {
        const checkPromises = this.questions.map(question =>
            axios.get(`http://localhost:8080/api/exam-paper-questions/check-answer-submission`, {
              params: {
                studentId: this.studentId,
                examPaperQuestionId: question.examPaperQuestionId
              }
            })
        );

        const responses = await Promise.all(checkPromises);
        const hasSubmitted = responses.some(response => response.data);

        if (hasSubmitted) {
          alert("已经考过该次考试");
          this.$router.push({path: '/student-dashboard'});
        }
      } catch (error) {
        console.error("检查答案提交情况时发生错误:", error);
      }
    },
    submitExam() {
      const answerList = this.questions.map(question => {
        const rawAnswer = this.answers[question.questionId];
        const formattedAnswer = Array.isArray(rawAnswer) ? rawAnswer.join(',') : rawAnswer || "";
        return {
          studentId: this.studentId,
          examPaperQuestionId: question.examPaperQuestionId,
          studentAnswer: formattedAnswer
        };
      });

      axios.post("http://localhost:8080/api/exam-paper-questions/submit", answerList)
          .then(() => {
            alert("试卷提交成功！");
            this.$router.push({path: '/student-dashboard'});
          })
          .catch(error => {
            console.error("提交试卷时发生错误:", error);
            alert("提交失败，请重试！");
          });
    },
    formatTypeName(type) {
      switch (type) {
        case 'SINGLE_CHOICE':
          return '单选题';
        case 'MULTIPLE_CHOICE':
          return '多选题';
        case 'TRUE_FALSE':
          return '判断题';
        case 'FILL_IN_THE_BLANK':
          return '填空题';
        case 'SUBJECTIVE':
          return '主观题';
        default:
          return '未知类型';
      }
    }
  }
};
</script>

<template>
  <div class="exam-container">
    <h1 class="title">考试试卷</h1>
    <div v-for="question in questions" :key="question.examPaperQuestionId" class="question-card">
      <p class="question-type">【{{ formatTypeName(question.type) }}】第{{ question.questionNumber }}题</p>
      <p class="question-content">{{ question.content }}</p>

      <!-- 判断题 -->
      <div v-if="question.type === 'TRUE_FALSE'" class="answer-area">
        <label><input type="radio" :name="question.questionId" value="对" v-model="answers[question.questionId]">
          对</label>
        <label><input type="radio" :name="question.questionId" value="错" v-model="answers[question.questionId]">
          错</label>
      </div>

      <!-- 单选题 -->
      <div v-else-if="question.type === 'SINGLE_CHOICE'" class="answer-area">
        <label v-for="option in ['A', 'B', 'C', 'D']" :key="option">
          <input type="radio" :name="question.questionId" :value="option" v-model="answers[question.questionId]">
          {{ option }}
        </label>
      </div>

      <!-- 多选题 -->
      <div v-else-if="question.type === 'MULTIPLE_CHOICE'" class="answer-area">
        <label v-for="option in ['A', 'B', 'C', 'D']" :key="option">
          <input type="checkbox" :value="option" v-model="answers[question.questionId]"> {{ option }}
        </label>
      </div>

      <!-- 填空题或主观题 -->
      <div v-else class="answer-area">
        <textarea v-model="answers[question.questionId]" class="answer-input"
                  placeholder="请输入答案（填空/主观题）"></textarea>
      </div>
    </div>
    <button @click="submitExam" class="submit-button">提交试卷</button>
  </div>
</template>
<style scoped>
/* 基础全局样式 */
body {
  font-family: 'Arial', sans-serif;
  background-color: #f4f4f4;
  color: #333;
  margin: 0;
  padding: 0;
  line-height: 1.6;
}

/* 容器样式 */
.exam-container {
  max-width: 800px;
  margin: 20px auto;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

/* 标题 */
.title {
  text-align: center;
  font-size: 2rem;
  color: #333;
  margin-bottom: 30px;
}

/* 每个问题卡片样式 */
.question-card {
  background-color: #fafafa;
  border-left: 4px solid #4CAF50;
  margin-bottom: 20px;
  padding: 15px;
  border-radius: 6px;
}

.question-card:hover {
  background-color: #f0f0f0;
}

.question-type {
  font-weight: bold;
  color: #4CAF50;
}

.question-content {
  margin-top: 10px;
  font-size: 1.1rem;
  color: #555;
}

/* 答题区域 */
.answer-area {
  margin-top: 10px;
}

.answer-area label {
  display: block;
  margin: 8px 0;
  font-size: 1rem;
}

.answer-area input[type="radio"],
.answer-area input[type="checkbox"] {
  margin-right: 8px;
  transform: scale(1.2);
}

/* 填空题输入框 */
.answer-input {
  width: 100%;
  padding: 10px;
  font-size: 1rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  margin-top: 8px;
  resize: vertical;
}

/* 提交按钮 */
.submit-button {
  width: 100%;
  background-color: #4CAF50;
  color: #fff;
  font-size: 1.1rem;
  padding: 12px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  margin-top: 20px;
  transition: background-color 0.3s;
}

.submit-button:hover {
  background-color: #45a049;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .exam-container {
    margin: 10px;
    padding: 15px;
  }

  .title {
    font-size: 1.8rem;
  }

  .question-content {
    font-size: 1rem;
  }

  .submit-button {
    font-size: 1rem;
  }
}
</style>
