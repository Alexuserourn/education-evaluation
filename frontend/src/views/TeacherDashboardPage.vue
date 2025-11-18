<template>
  <div class="teacher-dashboard">
    <!-- 顶部导航栏 -->
    <el-menu
        mode="horizontal"
        :default-active="activeModule"
        @select="setActiveModule"
        class="dashboard-menu"
    >
      <el-menu-item index="student-management">学生信息管理</el-menu-item>
      <el-menu-item index="question-bank">题库管理</el-menu-item>
      <el-menu-item index="exam-management">考试管理</el-menu-item>
      <el-menu-item index="data-statistics">数据统计</el-menu-item>
    </el-menu>

    <!-- 子模块展示区域 -->
    <div class="dashboard-content">
      <StudentManagement v-if="activeModule === 'student-management'" />
      <QuestionBank v-if="activeModule === 'question-bank'" />
      <ExamManagement v-if="activeModule === 'exam-management'" />
      <DataStatistics v-if="activeModule === 'data-statistics'" />
    </div>
  </div>
</template>

<script>
import { ElMenu, ElMenuItem } from 'element-plus';
import StudentManagement from './modules/StudentManagement.vue';
import QuestionBank from './modules/QuestionBank.vue';
import ExamManagement from './modules/ExamManagement.vue';
import DataStatistics from './modules/DataStatistics.vue';

export default {
  name: 'TeacherDashboardPage',
  components: {
    ElMenu,
    ElMenuItem,
    StudentManagement,
    QuestionBank,
    ExamManagement,
    DataStatistics
  },
  data() {
    return {
      activeModule: 'student-management'
    };
  },
  methods: {
    setActiveModule(module) {
      this.activeModule = module;
    }
  }
};
</script>

<style scoped>
.teacher-dashboard {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.dashboard-menu {
  background-color: #409eff;
  color: white;
  border-radius: 8px;
  margin-bottom: 30px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.dashboard-menu .el-menu-item {
  font-size: 16px;
  font-weight: bold;
  padding: 12px 20px;
}

.dashboard-menu .el-menu-item:hover {
  background-color: #66b1ff;
}

.dashboard-menu .el-menu-item.is-active {
  background-color: #337ab7;
}

.dashboard-content {
  background-color: #ffffff;
  padding: 30px;
  border-radius: 12px;
  border: 1px solid #e4e7ed;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.dashboard-content > * {
  margin-bottom: 20px;
}
</style>
