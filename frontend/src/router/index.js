import { createRouter, createWebHistory } from 'vue-router';
import Login from '../views/LoginPage.vue';  // 引入 Login 页面
import StudentDashboard from '../views/StudentDashboardPage.vue';
import TeacherDashboard from '../views/TeacherDashboardPage.vue';
import StatisticsDetailsPage from '../views/StatisticsDetailsPage.vue'; // 引入你的 StatisticsPage 页面
const routes = [
    {
        path: '/',
        name: 'Login',
        component: Login  // 设置登录页面为默认页面
    },
    {
        path: '/student-dashboard',
        component: StudentDashboard,
    },
    {
        path: '/teacher-dashboard',
        component: TeacherDashboard,
    },
    {
        path: '/publish-exam-paper/:examId',
        name: 'PublishExamPaper',
        component: () => import('../views/PublishExamPaper.vue') // 假设有一个发布试卷的页面组件
    },
    {
        path: '/exam-details/:studentId/:examId',  // 新增的考试详情页面路由
        name: 'ExamDetails',
        component: () => import('../views/ExamDetails.vue')  // 假设有一个考试详情页面组件
    },
    {
        path: '/grading-page/:examId',  // 新增批改页面路由
        name: 'GradingPage',
        component: () => import('../views/GradingPage.vue')  // 假设有一个批改页面组件
    },
    {
        path: '/StatisticsDetails',
        name: 'StatisticsDetailsPage',  // 路由名称
        component: StatisticsDetailsPage,  // 对应的页面组件
    }
];

const router = createRouter({
    history: createWebHistory(process.env.BASE_URL),
    routes
});

export default router;
