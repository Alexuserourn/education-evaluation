<template>

  <div class="question-bank">
    <!-- 添加题目按钮 -->
    <el-button type="primary" @click="openAddDialog">添加单道题目</el-button>

    <!-- 批量上传按钮 -->
    <el-button type="success" @click="openFileInput">批量上传题目</el-button>

    <!-- 批量上传提示文本 -->
    <p class="upload-tip">暂时只支持txt文件上传，上传文本内容不宜过长（200字到400字为佳），上传题目总数在10道题以内为佳。</p>

    <input type="file" ref="fileInput" style="display: none" @change="handleFileUpload" />

    <!-- 题目列表 -->
    <el-table :data="questions" style="width: 100%" border>
      <el-table-column label="题目内容" prop="content" width="400"></el-table-column>
      <el-table-column label="题目类型" prop="type" width="180"></el-table-column>
      <el-table-column label="正确答案" prop="correctAnswer" width="200"></el-table-column>
      <el-table-column label="分值" prop="score" width="100"></el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button @click="openEditDialog(scope.row)" type="primary" size="small">修改</el-button>
          <el-button @click="deleteQuestion(scope.row.id)" type="danger" size="small">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加题目弹窗 -->
    <el-dialog title="添加题目" v-model="dialogVisible">
      <el-form :model="newQuestion">
        <el-form-item label="题目内容" :label-width="formLabelWidth">
          <el-input type="textarea" v-model="newQuestion.content" placeholder="请输入题目内容"></el-input>
        </el-form-item>
        <el-form-item label="题目类型" :label-width="formLabelWidth">
          <el-select v-model="newQuestion.type" placeholder="请选择题目类型">
            <el-option label="单选" value="SINGLE_CHOICE"></el-option>
            <el-option label="多选" value="MULTIPLE_CHOICE"></el-option>
            <el-option label="判断" value="TRUE_FALSE"></el-option>
            <el-option label="填空" value="FILL_IN_THE_BLANK"></el-option>
            <el-option label="主观" value="SUBJECTIVE"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="正确答案" :label-width="formLabelWidth">
          <el-input v-model="newQuestion.correctAnswer" placeholder="请输入正确答案"></el-input>
        </el-form-item>
        <el-form-item label="分值" :label-width="formLabelWidth">
          <el-input-number v-model="newQuestion.score" :min="1" :max="100" label="分值" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitNewQuestion">提交</el-button>
      </template>
    </el-dialog>

    <!-- 修改题目弹窗 -->
    <el-dialog title="修改题目" v-model="editDialogVisible">
      <el-form :model="editQuestion">
        <el-form-item label="题目内容" :label-width="formLabelWidth">
          <el-input type="textarea" v-model="editQuestion.content" placeholder="请输入题目内容"></el-input>
        </el-form-item>
        <el-form-item label="题目类型" :label-width="formLabelWidth">
          <el-select v-model="editQuestion.type" placeholder="请选择题目类型">
            <el-option label="单选" value="SINGLE_CHOICE"></el-option>
            <el-option label="多选" value="MULTIPLE_CHOICE"></el-option>
            <el-option label="判断" value="TRUE_FALSE"></el-option>
            <el-option label="填空" value="FILL_IN_THE_BLANK"></el-option>
            <el-option label="主观" value="SUBJECTIVE"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="正确答案" :label-width="formLabelWidth">
          <el-input v-model="editQuestion.correctAnswer" placeholder="请输入正确答案"></el-input>
        </el-form-item>
        <el-form-item label="分值" :label-width="formLabelWidth">
          <el-input-number v-model="editQuestion.score" :min="1" :max="100" label="分值" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEditQuestion">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'QuestionBank',
  data() {
    return {
      questions: [], // 存储题目数据
      dialogVisible: false, // 控制添加题目弹窗显示
      editDialogVisible: false, // 控制修改题目弹窗显示
      newQuestion: { // 新题目表单数据
        content: '',
        type: '',
        correctAnswer: '',
        score: 1
      },
      editQuestion: { // 编辑题目表单数据
        id: null,
        content: '',
        type: '',
        correctAnswer: '',
        score: 1
      },
      formLabelWidth: '120px' // 表单标签宽度
    };
  },
  mounted() {
    this.fetchQuestions(); // 页面加载时获取所有题目
  },
  methods: {
    // 获取所有题目
    fetchQuestions() {
      axios.get('http://localhost:8080/api/questions')
          .then(response => {
            this.questions = response.data;
          })
          .catch(error => {
            console.error('Error fetching questions:', error);
          });
    },
    // 删除题目
    deleteQuestion(id) {
      axios.delete(`http://localhost:8080/api/questions/${id}`)
          .then(() => {
            this.fetchQuestions(); // 删除后刷新题目列表
          })
          .catch(error => {
            console.error('Error deleting question:', error);
          });
    },
    // 打开添加题目弹窗
    openAddDialog() {
      this.dialogVisible = true; // 设置 dialogVisible 为 true 打开弹窗
    },
    // 打开修改题目弹窗
    openEditDialog(question) {
      this.editQuestion = { ...question }; // 填充表单数据
      this.editDialogVisible = true; // 打开编辑弹窗
    },
    // 打开文件上传框
    openFileInput() {
      this.$refs.fileInput.click(); // 模拟点击文件选择框
    },
    // 处理文件上传
    handleFileUpload(event) {
      const file = event.target.files[0];
      const formData = new FormData();
      formData.append('file', file);

      // 调用后端上传接口
      axios.post('http://localhost:8080/api/questions/upload', formData)
          .then(() => {
            this.$message.success('文件上传成功');
            this.fetchQuestions(); // 文件上传成功后刷新题目列表
          })
          .catch(error => {
            this.$message.error('文件上传失败');
            console.error('File upload error:', error);
          });
    },
    // 提交新题目
    submitNewQuestion() {
      axios.post('http://localhost:8080/api/questions', this.newQuestion)
          .then(() => {
            this.dialogVisible = false; // 关闭弹窗
            this.fetchQuestions(); // 刷新题目列表
            this.newQuestion = { content: '', type: '', correctAnswer: '', score: 1 }; // 重置表单
          })
          .catch(error => {
            console.error('Error adding new question:', error);
          });
    },
    // 提交修改题目
    submitEditQuestion() {
      axios.put(`http://localhost:8080/api/questions/${this.editQuestion.id}`, this.editQuestion)
          .then(() => {
            this.editDialogVisible = false; // 关闭弹窗
            this.fetchQuestions(); // 刷新题目列表
          })
          .catch(error => {
            console.error('Error updating question:', error);
          });
    }
  }
};
</script>

<style scoped>
.question-bank {
  padding: 20px;
}

.upload-tip {
  color: #f56c6c;
  font-size: 14px;
  margin-bottom: 20px;
  font-weight: 500;
}


.el-table th {
  background-color: #f5f7fa;
  font-weight: bold;
}

.el-dialog .el-form-item {
  margin-bottom: 20px;
}



</style>

