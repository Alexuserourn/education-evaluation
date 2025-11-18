<template>
  <button @click="downloadReport">下载表格</button>
  <button @click="fillTemplateAndDownload">下载文档</button>
  <div class="statistics-container">
    <!-- 左侧详情内容 -->
    <div class="statistics-details">
      <el-card class="statistics-card">
        <h2 class="title">课程考核比例详情</h2>

        <div class="stat-item">
          <span class="stat-label">考试 ID:</span>
          <span>{{ examId }}</span>
        </div>

        <div class="stat-item">
          <span class="stat-label">期末考试成绩占比:</span>
          <span>{{ finalExamWeight }}</span>
        </div>

        <!-- 动态生成课程目标表格 -->
        <el-table id="course-goal-table" :data="tableData" style="width: 100%">
          <el-table-column label="课程目标占比" prop="goal" width="200"></el-table-column>
          <el-table-column label="上机占比" prop="labScore"></el-table-column>
          <el-table-column label="项目作业占比" prop="projectScore"></el-table-column>
          <el-table-column label="课堂表现占比" prop="classScore"></el-table-column>
          <el-table-column label="期末考试成绩占比" prop="finalExamRatio"></el-table-column>
          <el-table-column label="总成绩占比" prop="totalScore"></el-table-column>
        </el-table>

        <!-- 表格下方的总值行 -->
        <div class="total-row">
          <span><strong>总成绩占比</strong></span>
          <span>{{ totalLabScore }}</span>
          <span>{{ totalProjectScore }}</span>
          <span>{{ totalClassScore }}</span>
          <span>{{ totalFinalExamRatio }}</span>
          <span>{{ totalFinalScore }}</span>
        </div>
      </el-card>
      <div class="scatter-container" id="scatter-table">
        <h3>课程目标成绩分布</h3>
        <div v-for="(goal, index) in courseGoals" :key="index" :ref="`scatterChart${index}`" class="scatter-chart"></div>
      </div>
    </div>

    <!-- 右侧图表 -->
    <div class="chart-container">
      <div ref="pieChart" style="height: 400px;"></div>
      <!-- 添加分数分布表格 -->
      <el-card id="score-table" class="score-table-card">
        <h3 class="table-title">成绩分段表（学生总人数: {{ totalStudents }}）</h3>
        <el-table :data="scoreTableData" style="width: 100%">
          <el-table-column label="分数段" prop="scoreRange"></el-table-column>
          <el-table-column label="人数" prop="count"></el-table-column>
          <el-table-column label="比例" prop="percentage"></el-table-column>
        </el-table>
      </el-card>

    </div>
  </div>
</template>

<script>
import axios from 'axios';
import * as echarts from 'echarts';
import html2canvas from "html2canvas";
// import * as XLSX from "xlsx";
import ExcelJS from 'exceljs';
import Docxtemplater from 'docxtemplater';
import ImageModule from 'docxtemplater-image-module-free';
import { saveAs } from 'file-saver';
import PizZip from 'pizzip';  // 用于解压和处理文档
// import JSZipUtils from 'jszip-utils'; // 用于加载文件
export default {
  computed: {
    examId() {
      return this.$store.getters.examId;
    },
    finalExamWeight() {
      return this.$store.getters.finalExamWeight;
    },
    courseGoals() {
      return this.$store.getters.courseGoals;
    }
  },
  data() {
    return {
      scoreTableData: [], // 存储分数段数据
      totalStudents: 0,
      students: [], // 存储从API接口获取的学生数据
      tableData: [], // 动态生成的课程目标表格数据
      totalLabScore: 0, // 上机总分
      totalProjectScore: 0, // 项目作业总分
      totalClassScore: 0, // 课堂表现总分
      totalFinalExamRatio: 0, // 期末考试成绩占比总值
      totalFinalScore: 0, // 总成绩总值
      imageDataDict: {}, // 存储截图后的图片数据
      scatterWidthHeightRatio: null // 存储散点图的宽高比
    };
  },
  methods: {
    generateText() {
      return `课程考核总评成绩 = 期末考核（占总成绩的${this.finalExamWeight.toFixed(2) * 100}%） + 平时考核（占总成绩的${(1 - this.finalExamWeight.toFixed(2)) * 100}%）`;
    },

    // 截图表格并转换为Base64
    async captureTableImage(tableId) {
      const tableElement = document.getElementById(tableId);
      if (!tableElement) throw new Error(`未找到表格: ${tableId}`);

      // 针对散点图表特殊处理
      if (tableId === 'scatter-table') {
        // 获取实际尺寸以保持正确比例
        const rect = tableElement.getBoundingClientRect();
        
        // 测量实际的宽高比
        this.scatterWidthHeightRatio = rect.width / rect.height;
        console.log('散点图宽高比:', this.scatterWidthHeightRatio);
        
        // 为散点图设置更大的尺寸以确保能够完整显示
        const canvas = await html2canvas(tableElement, { 
          useCORS: true, 
          scale: 2,
          backgroundColor: "#ffffff",
          width: tableElement.offsetWidth,
          height: tableElement.offsetHeight,
          // 添加更多参数以提高准确性
          logging: false,
          allowTaint: true,
          removeContainer: true
        });
        const base64Image = canvas.toDataURL('image/png', 1.0);
        return await this.convertBase64ToArrayBuffer(base64Image);
      }

      // 正常表格处理
      const canvas = await html2canvas(tableElement, { 
        useCORS: true, 
        scale: 2,
        backgroundColor: "#ffffff"
      });
      
      const base64Image = canvas.toDataURL('image/png', 1.0);
      return await this.convertBase64ToArrayBuffer(base64Image);
    },

    // 将Base64转换为ArrayBuffer
    async convertBase64ToArrayBuffer(base64Image) {
      const response = await fetch(base64Image);
      return await response.arrayBuffer();
    },

    // 创建一个空的Excel文件
    createExcelFile() {
      this.wb = new ExcelJS.Workbook();  // 使用 ExcelJS 创建工作簿
      // 创建工作表并添加内容
      const ws = this.wb.addWorksheet('统计图表');  // 创建工作表
      ws.getCell('A1').value = '统计图';  // 添加一些初始内容
    },

    // 下载生成的Excel文件
    async downloadReport() {
      if (!this.wb) {
        console.error('Excel 文件未创建');
        return;
      }
      await this.appendTableToExcel();
      // 使用 ExcelJS 生成并下载 Excel 文件
      this.wb.xlsx.writeBuffer().then(buffer => {
        // 创建 Blob 对象，并触发下载
        const blob = new Blob([buffer], {type: 'application/octet-stream'});
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = '图表报告.xlsx';
        a.click();
        URL.revokeObjectURL(url); // 清理 URL 对象
      }).catch(error => {
        console.error('下载 Excel 文件时发生错误:', error);
      });
    },
    async appendTableToExcel() {
      if (!this.wb) {
        console.error('Excel 文件未创建');
        return;
      }

      let ws = this.wb.getWorksheet('统计图表');
      if (!ws) {
        ws = this.wb.addWorksheet('统计图表');
      }
      // **✅ 追加原来的「课程目标占比」表格**
      if (ws.rowCount === 1) {
        ws.addRow(["课程目标占比", "上机占比", "项目作业占比", "课堂表现占比", "期末考试成绩占比", "总成绩占比"]);
      }

      this.tableData.forEach(row => {
        ws.addRow([
          row.goal,
          row.labScore,
          row.projectScore,
          row.classScore,
          row.finalExamRatio,
          row.totalScore
        ]);
      });

      ws.addRow(["总成绩占比", this.totalLabScore, this.totalProjectScore, this.totalClassScore, this.totalFinalExamRatio, this.totalFinalScore]);

      // **✅ 追加「成绩分段表」**
      ws.addRow([]); // **空行，区分表格**
      ws.addRow(["成绩分段表"]); // **标题行**
      ws.addRow(["分数段", "人数", "比例"]); // **表头**

      this.scoreTableData.forEach(row => {
        ws.addRow([row.scoreRange, row.count, row.percentage]);
      });

      // ✅ 追加「学生成绩表」
      ws.addRow([]);
      ws.addRow(["学生成绩表"]);

      // ✅ 构造表头（先查询并替换题目编号）
      let header = ["学号", "姓名", "学院", "班级", "年级", "课堂成绩", "上机成绩", "项目成绩"];

      // **查询题目编号并更新表头**
      // 修复：确保创建一个有效的数组长度，防止Invalid array length错误
      let questionNumbers = [];
      
      // 为每个学生的每道题创建一个映射
      const questionMap = new Map();
      
      // 首先收集所有题目ID
      this.students.forEach(student => {
        student.scores.forEach(score => {
          if (!questionMap.has(score.exam_paper_question_id)) {
            questionMap.set(score.exam_paper_question_id, null);
          }
        });
      });
      
      // 然后查询所有题目编号
      await Promise.all(
        Array.from(questionMap.keys()).map(async questionId => {
          try {
            let response = await axios.get(`/api/exam-paper-questions/${questionId}/number`);
            questionMap.set(questionId, `题目${response.data}`);
          } catch (error) {
            console.error("获取题目编号失败", error);
            questionMap.set(questionId, `题目${questionId}`); // 失败时使用默认值
          }
        })
      );
      
      // 按照ID顺序添加题目到表头
      const sortedQuestionIds = Array.from(questionMap.keys()).sort((a, b) => a - b);
      sortedQuestionIds.forEach(id => {
        header.push(questionMap.get(id));
        questionNumbers.push(questionMap.get(id));
      });

      // ✅ 填充表头
      header.push("期末卷面成绩", "平时成绩", "总评成绩");
      ws.addRow(header);

      // ✅ 逐行写入学生数据
      await Promise.all(
          this.students.map(async student => {
            let rowData = [
              student.student_id,
              "", // 学生姓名（待查询）
              "", // 学院名称（待查询）
              "", // 班级名称（待查询）
              "", // 年级（待查询）
              student.class_score,
              student.lab_score,
              student.project_score
            ];

            // **查询学生信息**
            try {
              let response = await axios.get(`/api/auth/student/${student.student_id}`);
              let studentInfo = response.data;
              rowData[1] = studentInfo.studentName;
              rowData[2] = studentInfo.collegeName;
              rowData[3] = studentInfo.className;
              rowData[4] = studentInfo.gradeYear;
            } catch (error) {
              console.error("获取学生信息失败", error);
            }

            // **构造题目得分数组**
            // 修复：使用Map确保正确匹配题目ID和分数
            let scoresArray = new Array(sortedQuestionIds.length).fill(0);
            student.scores.forEach(score => {
              const index = sortedQuestionIds.indexOf(score.exam_paper_question_id);
              if (index !== -1) {
                scoresArray[index] = score.question_score;
              }
            });

            // ✅ 计算 期末卷面成绩
            let finalExamScore = scoresArray.reduce((sum, score) => sum + score, 0);

            // ✅ 计算 平时成绩
            let normalScore = (
                student.lab_score * this.totalLabScore +
                student.project_score * this.totalProjectScore +
                student.class_score * this.totalClassScore
            ) / (1 - this.finalExamWeight);

            // ✅ 计算 总评成绩
            let totalScore = finalExamScore * this.finalExamWeight + normalScore * (1 - this.finalExamWeight);

            rowData.push(...scoresArray, finalExamScore, normalScore, totalScore);
            ws.addRow(rowData);
          })
      );

      // ✅ 样式优化
      ws.columns = Array(header.length).fill({ width: 15 });
      ws.getRow(ws.rowCount - this.students.length - 2).font = { bold: true, size: 14, color: { argb: "0070C0" } }; // **标题加粗**
      ws.getRow(ws.rowCount - this.students.length - 1).font = { bold: true }; // **表头加粗**

    },

    // 处理每个图表渲染完成后，将图表保存到 Excel 文件
    async addChartToExcel(chartImage, sheetName = '统计图表') {
      try {
        // 如果没有创建工作簿，则创建一个新的 Excel 工作簿
        if (!this.wb) {
          this.wb = new ExcelJS.Workbook();  // 使用 ExcelJS 创建工作簿
        }

        // 获取或创建工作表
        let ws = this.wb.getWorksheet(sheetName);
        if (!ws) {
          ws = this.wb.addWorksheet(sheetName);
        }

        // 将 Base64 图片添加到 Excel 文件
        const imageId = this.wb.addImage({
          base64: chartImage, // 传入 Base64 图像数据
          extension: 'png',
        });

        // 获取当前工作表的最后一行
        const lastRow = ws.lastRow;

        // 图片插入位置：插入到当前最后一行的下一行
        const imageRow = lastRow ? lastRow.number + 1 : 1;  // 如果没有行，则从第一行开始

        // 将图片插入工作表
        ws.addImage(imageId, `A${imageRow}:C${imageRow + 9}`);  // 你可以根据需要调整大小

        // 确保在保存时工作簿是最新的
        await this.wb.xlsx.writeBuffer();  // 写入缓冲区，工作簿内容已经更新
      } catch (error) {
        console.error('图表渲染错误:', error);
      }
    },

    generateScatterCharts() {
      this.courseGoals.forEach(async (goal, index) => {
        try {
          // **1. 计算课程目标满分**
          const finalExamRatio = await this.calculateGoalFinalExamRatio(goal);
          const labScore = goal.scores.reduce((sum, score) => sum + score.lab_score, 0);
          const projectScore = goal.scores.reduce((sum, score) => sum + score.project_score, 0);
          const classScore = goal.scores.reduce((sum, score) => sum + score.class_score, 0);
          const totalGoalScore = labScore + projectScore + classScore + finalExamRatio;

          // **2. 计算学生得分**
          const scatterData = this.students.map((student, studentIndex) => {
            // 使用exam_paper_question_id查找得分
            const examScore = goal.examPaperQuestions.reduce((sum, questionId) => {
              const questionScore = student.scores.find(score => score.exam_paper_question_id === questionId)?.question_score || 0;
              return sum + questionScore;
            }, 0);

            const labScore = student.lab_score * goal.scores.reduce((sum, s) => sum + s.lab_score, 0);
            const projectScore = student.project_score * goal.scores.reduce((sum, s) => sum + s.project_score, 0);
            const classScore = student.class_score * goal.scores.reduce((sum, s) => sum + s.class_score, 0);

            const totalScore = examScore * this.finalExamWeight + labScore + projectScore + classScore;

            // **3. 归一化得分** (0~1 范围)
            const normalizedScore = totalGoalScore > 0 ? (totalScore / totalGoalScore) / 100 : 0;

            return [studentIndex + 1, normalizedScore]; // X: 学生编号, Y: 归一化达成情况
          });

          // **4. 计算平均达成情况**
          const totalSum = scatterData.reduce((sum, data) => sum + data[1], 0);
          const averageScore = this.students.length > 0 ? totalSum / this.students.length : 0;

          // **5. 渲染图表**
          const myChart = echarts.init(this.$refs[`scatterChart${index}`][0]);
          const option = {
            title: { text: `课程目标 ${index + 1} 达成情况分布图`, left: 'center' }, // ✅ 修改标题
            tooltip: { trigger: 'axis' },
            xAxis: { type: 'category', name: '学生编号' },
            yAxis: { type: 'value', name: '达成情况', min: 0, max: 1 }, // ✅ 修改 Y 轴名称，并限定范围 0~1
            series: [
              {
                name: '达成情况',
                type: 'scatter',
                data: scatterData,
                markLine: {
                  silent: true,
                  lineStyle: { color: 'red', width: 2, type: 'solid' },
                  label: { formatter: `平均值: ${averageScore.toFixed(2)}`, position: 'end' },
                  data: [{ yAxis: averageScore }]
                }
              }
            ]
          };
          myChart.setOption(option);

          // **确保图表渲染完成**：可能需要延迟或强制触发尺寸计算
          myChart.resize(); // 强制重新计算尺寸
          await new Promise(resolve => setTimeout(resolve, 100)); // 延迟 100ms，确保渲染完成
          // **6. 获取图表图像并写入 Excel 文件**
          const chartImage = myChart.getDataURL({
            type: 'png', // 图片类型
            pixelRatio: 2, // 提高分辨率
            backgroundColor: '#fff' // 背景色
          });
          // 将图像插入到 Excel 文件
          await this.addChartToExcel(chartImage);
        } catch (error) {
          console.error(`获取课程目标 ${index + 1} 的总分失败:`, error);
        }
      });
    },

    // 获取学生成绩数据
    async fetchStudentScores() {
      try {
        const response = await axios.get(`http://localhost:8080/api/exams/${this.examId}/scores`);
        this.students = response.data;
        this.generateTableData();  // 数据获取后生成表格数据
        this.generatePieChart();  // 生成图表
      } catch (error) {
        console.error('获取学生成绩数据失败', error);
      }
    },

    // 计算每个课程目标的期末成绩占比
    async calculateGoalFinalExamRatio(goal) {
      let totalScore = 0;

      // 获取课程目标中所有题目的分值
      for (let questionId of goal.examPaperQuestions) {
        const response = await axios.get(`http://localhost:8080/api/exam-paper-questions/${questionId}/score`);
        totalScore += response.data;
      }

      // 计算期末考试成绩占该课程目标的比例
      return totalScore * this.finalExamWeight/100;
    },

    // 动态生成课程目标表格数据
    async generateTableData() {
      const tableData = [];
      let totalLabScore = 0;
      let totalProjectScore = 0;
      let totalClassScore = 0;
      let totalFinalExamRatio = 0;
      let totalFinalScore = 0;

      for (let index = 0; index < this.courseGoals.length; index++) {
        const goal = this.courseGoals[index];

        // 计算课程目标期末成绩占比
        const finalExamRatio = await this.calculateGoalFinalExamRatio(goal);

        // 计算平时分
        const labScore = goal.scores.reduce((sum, score) => sum + score.lab_score, 0);
        const projectScore = goal.scores.reduce((sum, score) => sum + score.project_score, 0);
        const classScore = goal.scores.reduce((sum, score) => sum + score.class_score, 0);

        // 计算总分
        const totalScore = labScore + projectScore + classScore + finalExamRatio;

        // 更新总值
        totalLabScore += labScore;
        totalProjectScore += projectScore;
        totalClassScore += classScore;
        totalFinalExamRatio += finalExamRatio;
        totalFinalScore += totalScore;

        tableData.push({
          goal: `课程目标 ${index + 1}`,
          labScore: labScore.toFixed(3),
          projectScore: projectScore.toFixed(3),
          classScore: classScore.toFixed(3),
          finalExamRatio: finalExamRatio.toFixed(3),
          totalScore: totalScore.toFixed(3)
        });
      }

      // 更新表格数据
      this.tableData = tableData;

      // 更新总值
      this.totalLabScore = totalLabScore.toFixed(3);
      this.totalProjectScore = totalProjectScore.toFixed(3);
      this.totalClassScore = totalClassScore.toFixed(3);
      this.totalFinalExamRatio = totalFinalExamRatio.toFixed(3);
      this.totalFinalScore = totalFinalScore.toFixed(3);
    },

    // 计算学生总成绩
    calculateStudentScores() {
      const a = this.courseGoals.reduce((sum, goal) => sum + goal.scores.reduce((goalSum, score) => goalSum + score.class_score, 0), 0);
      const b = this.courseGoals.reduce((sum, goal) => sum + goal.scores.reduce((goalSum, score) => goalSum + score.project_score, 0), 0);
      const c = this.courseGoals.reduce((sum, goal) => sum + goal.scores.reduce((goalSum, score) => goalSum + score.lab_score, 0), 0);

      return this.students.map(student => {
        const examTotalScore = student.scores.reduce((total, score) => total + score.question_score, 0);
        const totalScore = examTotalScore * this.finalExamWeight + student.class_score * a + student.project_score * b + student.lab_score * c;
        return {
          student_id: student.student_id,
          total_score: totalScore
        };
      });
    },

    // 将学生成绩分成区间并生成饼图
    async generatePieChart() {
      const studentScores = this.calculateStudentScores();
      const scoreCategories = {
        "<60": 0,
        "60-70": 0,
        "70-80": 0,
        "80-90": 0,
        ">=90": 0
      };

      studentScores.forEach(student => {
        if (student.total_score < 60) {
          scoreCategories["<60"]++;
        } else if (student.total_score >= 60 && student.total_score < 70) {
          scoreCategories["60-70"]++;
        } else if (student.total_score >= 70 && student.total_score < 80) {
          scoreCategories["70-80"]++;
        } else if (student.total_score >= 80 && student.total_score < 90) {
          scoreCategories["80-90"]++;
        } else {
          scoreCategories[">=90"]++;
        }
      });

      this.totalStudents = studentScores.length;

      this.scoreTableData = Object.keys(scoreCategories).map(category => {
        const count = scoreCategories[category];
        return {
          scoreRange: category,
          count,
          percentage: this.totalStudents ? ((count / this.totalStudents) * 100).toFixed(2) + "%" : "0%"
        };
      });

      const chartData = this.scoreTableData.map(item => ({
        name: item.scoreRange,
        value: item.count
      }));

      const myChart = echarts.init(this.$refs.pieChart);
      const option = {
        title: {text: '学生成绩分布', left: 'center'},
        tooltip: {trigger: 'item', formatter: '{a} <br/>{b}: {c} ({d}%)'},
        legend: {orient: 'vertical', left: 'left', data: Object.keys(scoreCategories)},
        series: [
          {
            name: '成绩区间',
            type: 'pie',
            radius: '50%',
            data: chartData,
            emphasis: {
              itemStyle: {shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)'}
            }
          }
        ]
      };

      myChart.setOption(option);
      // **确保图表渲染完成**
      myChart.resize(); // 强制重新计算尺寸
      await new Promise(resolve => setTimeout(resolve, 100)); // 延迟 100ms，确保渲染完成

      // **获取图表图像并写入 Excel**
      const chartImage = myChart.getDataURL({type: 'png', pixelRatio: 2, backgroundColor: '#fff'});
      await this.addChartToExcel(chartImage);
    },

    async fillTemplateAndDownload() {
      try {
        // 获取Word模板文件
        const response = await axios.get('/api/auth/download-template', {
          responseType: 'arraybuffer',
        });

        // 先截图以获取散点图的实际宽高比
        this.imageDataDict = {
          scoreTable: await this.captureTableImage('score-table'),
          courseGoalTable: await this.captureTableImage('course-goal-table'),
          scatterTable: await this.captureTableImage('scatter-table'),
        };

        // 解压.docx文件
        const zip = new PizZip(response.data);
        const doc = new Docxtemplater(zip, {
          modules: [
            new ImageModule({
              getImage: (key) => this.imageDataDict[key],
              getSize: (img, tagValue, tagName) => {
                // 根据表格类型设置不同尺寸
                switch(tagName) {
                  case 'scoreTable':
                    return [480, 240]; // 分数表格尺寸减少四分之一
                  case 'courseGoalTable':
                    return [500, 275]; // 课程目标表格尺寸微调
                  case 'scatterTable':
                    // 使用计算得到的宽高比来设置尺寸
                    if (this.scatterWidthHeightRatio) {
                      // 文档最大安全宽度，减少四分之一
                      const maxDocWidth = 1500; 
                      
                      // 最大高度限制，减少四分之一
                      const maxDocHeight = 1050;
                      
                      // 计算初始尺寸
                      let width = maxDocWidth;
                      let height = Math.round(width / this.scatterWidthHeightRatio);
                      
                      // 如果高度超出限制，则反向计算宽度
                      if (height > maxDocHeight) {
                        height = maxDocHeight;
                        width = Math.round(height * this.scatterWidthHeightRatio);
                      }
                      
                      console.log('散点图最终尺寸:', width, height);
                      return [width, height];
                    }
                    // 如果无法计算比例，使用固定安全尺寸，减少四分之一
                    return [1440, 900]; 
                  default:
                    return [480, 280];
                }
              },
              centered: true
            }),
          ]
        });

        // 填充数据
        const data = {
          scoreTable: 'scoreTable',
          courseGoalTable: 'courseGoalTable',
          scatterTable: 'scatterTable',
          finalExamWeight: this.finalExamWeight,
          textContent: this.generateText(),
        };

        // 渲染数据
        doc.render(data);

        // 导出Word文件
        const output = doc.getZip().generate({ type: 'blob' });
        saveAs(output, '教育评估报告.docx');
      } catch (error) {
        console.error('处理Word模板失败:', error);
      }
    }
  },
  mounted() {
    this.createExcelFile();  // 页面初始化时创建 Excel 文件
    this.fetchStudentScores().then(() => {
      this.generateScatterCharts();
    });
  }
};
</script>


<style scoped>
.score-table-card {
  margin-top: 20px;
  padding: 15px;
}

.table-title {
  text-align: center;
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 10px;
}
.statistics-container {
  display: flex;
  justify-content: space-between;
  padding: 20px;
}

.statistics-details {
  width: 50%;
}

.chart-container {
  width: 45%;
}

.statistics-card {
  padding: 20px;
}

.title {
  text-align: center;
  font-size: 24px;
  margin-bottom: 20px;
}

.stat-label {
  font-weight: bold;
}

.total-row {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid #e2e2e2;
}

.total-row span {
  font-weight: bold;
  font-size: 16px;
}

.el-table .el-table__footer-wrapper span {
  font-weight: bold;
  font-size: 16px;
}

.statistics-container {
  display: flex;
  justify-content: space-between;
  padding: 20px;
}

.statistics-details {
  width: 50%;
}

.chart-container {
  width: 45%;
}

.statistics-card {
  padding: 20px;
}

.title {
  text-align: center;
  font-size: 24px;
  margin-bottom: 20px;
}
.scatter-container {
  margin-top: 20px;
}

.scatter-chart {
  width: 100%;
  height: 400px;
  margin-bottom: 20px;
}

</style>
