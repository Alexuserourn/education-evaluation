<template>
  <div class="login-page">
    <h2>登录</h2>
    <div>
      <label for="user-type">选择身份：</label>
      <select v-model="userType" id="user-type">
        <option value="student">学生</option>
        <option value="teacher">教师</option>
      </select>
    </div>

    <div v-if="userType === 'student'">
      <label for="student-id">学号：</label>
      <input type="text" v-model="studentId" id="student-id" placeholder="请输入学号" />

      <label for="password">密码：</label>
      <input type="password" v-model="password" id="password" placeholder="请输入密码" />

      <button @click="loginStudent">学生登录</button>
    </div>

    <div v-if="userType === 'teacher'">
      <label for="teacher-account">教师账号：</label>
      <input type="text" v-model="teacherAccount" id="teacher-account" placeholder="请输入教师账号" />

      <label for="teacher-password">密码：</label>
      <input type="password" v-model="password" id="teacher-password" placeholder="请输入密码" />

      <button @click="loginTeacher">教师登录</button>
    </div>

    <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  data() {
    return {
      userType: 'student', // 默认选中学生身份
      studentId: '',
      teacherAccount: '',
      password: '',
      errorMessage: '',
    };
  },
  methods: {
    // 学生登录方法
    loginStudent() {
      if (!this.studentId || !this.password) {
        this.errorMessage = '请填写学号和密码';
        return;
      }

      axios
          .post('http://localhost:8080/api/auth/login/student', {
            studentId: this.studentId,
            password: this.password,
          })
          .then(() => {
            // 登录成功，保存学生信息到 localStorage
            localStorage.setItem('studentId', this.studentId);

            // 跳转到学生主页
            this.$router.push('/student-dashboard');
          })
          .catch((error) => {
            this.errorMessage = error.response.data || '登录失败，请检查账号或密码';
          });
    },

    // 教师登录方法
    loginTeacher() {
      if (!this.teacherAccount || !this.password) {
        this.errorMessage = '请填写教师账号和密码';
        return;
      }

      axios
          .post('http://localhost:8080/api/auth/login/teacher', {
            teacherAccount: this.teacherAccount,
            teacherPassword: this.password,
          })
          .then(() => {
            // 登录成功
            this.$router.push('/teacher-dashboard');
          })
          .catch((error) => {
            this.errorMessage = error.response.data || '登录失败，请检查账号或密码';
          });
    },
  },
};
</script>

<style scoped>
.login-page {
  max-width: 400px;
  margin: 50px auto;
  padding: 20px;
  border: 1px solid #ccc;
  border-radius: 5px;
}

h2 {
  text-align: center;
}

input,
select {
  width: 100%;
  padding: 10px;
  margin: 10px 0;
  border: 1px solid #ccc;
  border-radius: 4px;
}

button {
  width: 100%;
  padding: 10px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

button:hover {
  background-color: #45a049;
}

.error-message {
  color: red;
  text-align: center;
  margin-top: 10px;
}
</style>
