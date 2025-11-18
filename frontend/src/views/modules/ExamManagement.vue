<template>
  <div>
    <h2>全部考试</h2>
    <!-- 显示考试列表 -->
    <el-table :data="exams" style="width: 100%">
      <el-table-column label="考试名称" prop="subjectName"></el-table-column>
      <el-table-column label="教师" :formatter="formatTeacherName"></el-table-column>
      <el-table-column label="开始时间" prop="startTime"></el-table-column>
      <el-table-column label="结束时间" prop="endTime"></el-table-column>

      <!-- 发布试卷按钮 -->
      <el-table-column label="发布试卷">
        <template v-slot="scope">
          <el-button
              size="small"
              :type="scope.row.hasExamPaper ? 'default' : 'primary'"
              @click="scope.row.hasExamPaper ? goToGradingPage(scope.row.examId) : publishExamPaper(scope.row.examId)">
            {{ scope.row.hasExamPaper ? '已经组卷，去批改' : '发布试卷' }}
          </el-button>
        </template>
      </el-table-column>

      <el-table-column label="操作">
        <template v-slot="scope">
          <el-button @click="openEditDialog(scope.row)" size="small">修改</el-button>
          <el-button @click="deleteExam(scope.row.examId)" size="small" type="danger">删除</el-button>
        </template>
      </el-table-column>
    </el-table>


    <!-- 添加考试弹窗 -->
    <el-dialog title="添加考试" v-model="dialogVisible">
      <el-form :model="examForm">
        <el-form-item label="考试名称" :label-width="formLabelWidth">
          <el-input v-model="examForm.subjectName"></el-input>
        </el-form-item>
        <el-form-item label="教师" :label-width="formLabelWidth">
          <el-input v-model="examForm.teacherName" @blur="fetchTeacherByName"></el-input>
        </el-form-item>
        <el-form-item label="开始时间" :label-width="formLabelWidth">
          <el-date-picker v-model="examForm.startTime" type="datetime" placeholder="选择开始时间"></el-date-picker>
        </el-form-item>
        <el-form-item label="结束时间" :label-width="formLabelWidth">
          <el-date-picker v-model="examForm.endTime" type="datetime" placeholder="选择结束时间"></el-date-picker>
        </el-form-item>
      </el-form>
      <template v-slot:footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitExam">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 修改考试弹窗 -->
    <el-dialog title="修改考试" v-model="editDialogVisible">
      <el-form :model="examForm">
        <el-form-item label="考试名称" :label-width="formLabelWidth">
          <el-input v-model="examForm.subjectName"></el-input>
        </el-form-item>
        <el-form-item label="主考教师" :label-width="formLabelWidth">
          <el-input v-model="examForm.teacherName" @blur="fetchTeacherByName"></el-input>
        </el-form-item>
        <el-form-item label="开始时间" :label-width="formLabelWidth">
          <el-date-picker v-model="examForm.startTime" type="datetime" placeholder="选择开始时间"></el-date-picker>
        </el-form-item>
        <el-form-item label="结束时间" :label-width="formLabelWidth">
          <el-date-picker v-model="examForm.endTime" type="datetime" placeholder="选择结束时间"></el-date-picker>
        </el-form-item>
      </el-form>
      <template v-slot:footer>
        <el-button @click="editDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="updateExam">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 按钮：打开添加考试弹窗 -->
    <el-button type="primary" @click="openAddDialog">添加考试</el-button>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  data() {
    return {
      exams: [], // 存储考试列表
      examForm: { // 存储考试表单数据
        examId: null,
        subjectName: '',
        teacherName: '',
        startTime: '',
        endTime: '',
        teacherId: null
      },
      dialogVisible: false, // 控制添加考试弹窗显示
      editDialogVisible: false, // 控制修改考试弹窗显示
      formLabelWidth: '80px' // 表单标签宽度
    };
  },
  methods: {
    // 已经组卷，跳转到批改页面
    goToGradingPage(examId) {
      this.$router.push({ name: 'GradingPage', params: { examId } });
    },
    // 获取所有考试
    fetchExams() {
      axios.get('http://localhost:8080/api/exams')
          .then(response => {
            const exams = response.data;
            
            // 记录需要完成的异步请求数量
            let pendingRequests = 2; // 教师信息和试卷状态两种请求
            
            // 处理完所有请求后更新UI
            const updateExamsIfDone = () => {
              pendingRequests--;
              if (pendingRequests === 0) {
                this.exams = [...exams]; // 使用展开运算符创建新数组以确保视图更新
              }
            };

            // 使用 axios.all 并行获取每个考试对应的教师姓名
            const teacherRequests = exams.map(exam =>
                axios.get(`http://localhost:8080/api/exams/teachers/${exam.teacherId}`)
            );

            // 等待所有教师数据返回
            axios.all(teacherRequests)
                .then(axios.spread((...teacherResponses) => {
                  // 将教师姓名添加到每个考试对象中
                  exams.forEach((exam, index) => {
                    // 检查响应格式并正确提取教师名称
                    const response = teacherResponses[index];
                    if (response && response.data) {
                      // 根据API返回的格式处理数据
                      // 如果返回的是对象，尝试获取name属性；如果是字符串，直接使用
                      exam.teacherName = typeof response.data === 'object' ? 
                                        (response.data.name || response.data.teacherName || JSON.stringify(response.data)) : 
                                        response.data;
                    } else {
                      exam.teacherName = '未知教师';
                    }
                  });
                  updateExamsIfDone();
                }))
                .catch(error => {
                  console.error('Error fetching teacher names:', error);
                  updateExamsIfDone(); // 错误时也需要更新计数
                });

            // 使用 axios.all 并行获取每个考试是否存在试卷的状态
            const paperRequests = exams.map(exam =>
                axios.get(`http://localhost:8080/api/exam-paper-questions/exists?examId=${exam.examId}`)
            );

            // 等待所有试卷存在状态返回
            axios.all(paperRequests)
                .then(axios.spread((...paperResponses) => {
                  // 将是否已存在试卷的信息添加到每个考试对象中
                  exams.forEach((exam, index) => {
                    exam.hasExamPaper = paperResponses[index].data; // 更新hasExamPaper
                  });
                  updateExamsIfDone();
                }))
                .catch(error => {
                  console.error('Error fetching exam paper statuses:', error);
                  updateExamsIfDone(); // 错误时也需要更新计数
                });
          })
          .catch(error => {
            console.error('Error fetching exams:', error);
          });
    },

    // 删除考试
    deleteExam(examId) {
      axios.delete(`http://localhost:8080/api/exams/${examId}`)
          .then(() => {
            this.fetchExams(); // 删除后刷新考试列表
          })
          .catch(error => {
            console.error('Error deleting exam:', error);
          });
    },

    // 打开添加考试弹窗
    openAddDialog() {
      this.examForm = { subjectName: '', teacherName: '', startTime: '', endTime: '', teacherId: null };
      this.dialogVisible = true; // 打开弹窗
    },

    // 打开修改考试弹窗
    openEditDialog(exam) {
      this.examForm = { ...exam, teacherName: exam.teacherName }; // 填充表单数据
      this.editDialogVisible = true; // 打开弹窗
    },
    
    convertToUTC(localTime) {
      if (!localTime) return null;
      const date = new Date(localTime);
      // 修正时区问题，使用ISO 8601格式，这是LocalDateTime支持的格式
      // 将'T'作为日期和时间的分隔符，不使用空格
      return date.getFullYear() + '-' +
             String(date.getMonth() + 1).padStart(2, '0') + '-' +
             String(date.getDate()).padStart(2, '0') + 'T' +
             String(date.getHours()).padStart(2, '0') + ':' +
             String(date.getMinutes()).padStart(2, '0') + ':' +
             String(date.getSeconds()).padStart(2, '0');
    },
    
    // 提交新考试
    submitExam() {
      const formData = { ...this.examForm };
      
      // 检查必填项
      if (!this.examForm.subjectName) {
        alert('请输入考试名称');
        return;
      }
      
      formData.startTime = this.convertToUTC(formData.startTime);
      formData.endTime = this.convertToUTC(formData.endTime);
      delete formData.teacherName; // 删除teacherName，因为后端接收的是teacherId
      
      // 确保teacherId有值
      if (!formData.teacherId) {
        formData.teacherId = 1;
      }
      
      axios.post('http://localhost:8080/api/exams', formData)
          .then(() => {
            this.dialogVisible = false; // 关闭弹窗
            this.fetchExams(); // 刷新考试列表
          })
          .catch(error => {
            console.error('Error adding exam:', error);
            alert('添加考试失败，请重试');
          });
    },

    // 更新考试
    updateExam() {
      const formData = { ...this.examForm };
      
      // 检查必填项
      if (!this.examForm.subjectName) {
        alert('请输入考试名称');
        return;
      }
      
      formData.startTime = this.convertToUTC(formData.startTime);
      formData.endTime = this.convertToUTC(formData.endTime);
      delete formData.teacherName; // 删除teacherName，因为后端接收的是teacherId
      
      // 确保teacherId有值
      if (!formData.teacherId) {
        formData.teacherId = 1;
      }
      
      axios.put(`http://localhost:8080/api/exams/${this.examForm.examId}`, formData)
          .then(() => {
            this.editDialogVisible = false; // 关闭弹窗
            this.fetchExams(); // 刷新考试列表
          })
          .catch(error => {
            console.error('Error updating exam:', error);
            alert('修改考试失败，请重试');
          });
    },

    // 根据教师姓名查询教师ID
    fetchTeacherByName() {
      if (!this.examForm.teacherName || this.examForm.teacherName.trim() === '') {
        this.examForm.teacherId = 1; // 默认ID为1
        return;
      }
      
      axios.get(`http://localhost:8080/api/exams/teachers/search?name=${this.examForm.teacherName}`)
          .then(response => {
            if (response.data && response.data.teacherId) {
              this.examForm.teacherId = response.data.teacherId; // 设置teacherId
            } else {
              this.examForm.teacherId = 1; // 如果没有找到教师，设置默认ID为1
            }
          })
          .catch(error => {
            console.error('Error fetching teacher:', error);
            this.examForm.teacherId = 1; // 出错时，设置默认ID为1
          });
    },
    // 发布试卷的方法
    publishExamPaper(examId) {
      // 在这里处理发布试卷的逻辑，比如跳转到发布试卷页面
      this.$router.push({ name: 'PublishExamPaper', params: { examId } });
    },
    // 格式化教师姓名显示
    formatTeacherName(row) {
      return row.teacherName || '未知教师'; // 如果没有teacherName，显示 '未知教师'
    }
  },

  // 页面加载时获取所有考试
  mounted() {
    this.fetchExams();
  }
};
</script>

<style scoped>
/* 你可以根据需要自定义样式 */
</style>
