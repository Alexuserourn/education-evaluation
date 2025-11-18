<template>
  <div class="student-management">
    <!-- 添加学生按钮 -->
    <el-button type="success" @click="dialogVisible = true" style="margin-bottom: 15px;">
      添加学生
    </el-button>

    <!-- 添加学生弹窗 -->
    <el-dialog title="添加学生" v-model="dialogVisible">
      <el-form :model="newStudent" label-width="80px">
        <el-form-item label="学号">
          <el-input v-model="newStudent.studentId" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="newStudent.studentName" />
        </el-form-item>
        <el-form-item label="学院">
          <el-input v-model="newStudent.collegeName" />
        </el-form-item>
        <el-form-item label="班级">
          <el-input v-model="newStudent.className" />
        </el-form-item>
        <el-form-item label="年级">
          <el-input v-model="newStudent.gradeYear" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="newStudent.password" type="password" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitStudent">确认</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 批量上传按钮 -->
    <el-upload
        class="upload-demo"
        action="http://localhost:8080/api/students/import"
        :on-success="handleSuccess"
        :before-upload="beforeUpload"
        :file-list="fileList"
        :show-file-list="false"
    >
      <el-button type="primary">批量上传学生数据</el-button>
    </el-upload>
    <p class="upload-tip">暂时只支持xlsx文件上传，表头必须为：学号 姓名 学院 班级 年级，并设置为字符串</p>

    <!-- 学生表格 -->
    <el-table :data="students" style="width: 100%; margin-top: 20px;">
      <el-table-column prop="studentId" label="学号" width="180" />
      <el-table-column prop="studentName" label="姓名" width="180" />
      <el-table-column prop="collegeName" label="学院" width="180" />
      <el-table-column prop="className" label="班级" width="180" />
      <el-table-column prop="gradeYear" label="年级" width="100" />
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-button type="danger" size="small" @click="deleteStudent(scope.row.studentId)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'StudentManagement',
  data() {
    return {
      students: [],
      fileList: [],
      dialogVisible: false,
      newStudent: {
        studentId: '',
        studentName: '',
        collegeName: '',
        className: '',
        gradeYear: '',
        password: ''
      }
    };
  },
  mounted() {
    this.fetchStudents();
  },
  methods: {
    fetchStudents() {
      axios.get('http://localhost:8080/api/auth/students')
          .then(response => {
            this.students = response.data;
          })
          .catch(error => {
            console.error('Error fetching students:', error);
          });
    },
    beforeUpload(file) {
      const isXls = file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet';
      if (!isXls) {
        this.$message.error('只能上传 XLSX 文件');
      }
      return isXls;
    },
    handleSuccess() {
      this.$message.success('文件上传成功');
      this.fetchStudents();
    },
    submitStudent() {
      axios.post('http://localhost:8080/api/auth/student', this.newStudent)
          .then(() => {
            this.$message.success('添加成功');
            this.dialogVisible = false;
            this.resetForm();
            this.fetchStudents();
          })
          .catch(err => {
            if (err.response && err.response.status === 409) {
              this.$message.error('该学号学生已存在');
            } else {
              this.$message.error('添加失败');
            }
          });
    },
    deleteStudent(studentId) {
      this.$confirm('确认删除该学生吗？', '提示', {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        axios.delete(`http://localhost:8080/api/auth/student/${studentId}`)
            .then(() => {
              this.$message.success('删除成功');
              this.fetchStudents();
            })
            .catch(() => {
              this.$message.error('删除失败');
            });
      });
    },
    resetForm() {
      this.newStudent = {
        studentId: '',
        studentName: '',
        collegeName: '',
        className: '',
        gradeYear: '',
        password: ''
      };
    }
  }
};
</script>

<style scoped>
.upload-tip {
  color: #f56c6c;
  font-size: 14px;
  margin: 10px 0;
  font-weight: 500;
}
.student-management {
  padding: 20px;
}
</style>
