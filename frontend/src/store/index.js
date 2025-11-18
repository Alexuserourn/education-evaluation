import { createStore } from 'vuex';

export default createStore({
    state: {
        examQuery: '',
        examId: null,
        finalExamWeight: 0.5,
        courseGoalCount: 1,
        courseGoals: [],
        examQuestionsOptions: [],
        examData: [],
        questionsMap: {},
    },
    mutations: {
        setExamData(state, data) {
            state.examQuery = data.examQuery;
            state.examId = data.examId;
            state.finalExamWeight = data.finalExamWeight;
            state.courseGoalCount = data.courseGoalCount;
            state.courseGoals = data.courseGoals;
            state.examQuestionsOptions = data.examQuestionsOptions;
            state.examData = data.examData;
            state.questionsMap = data.questionsMap || {};
        },
    },
    actions: {
        saveExamData({ commit }, data) {
            commit('setExamData', data);
        },
    },
    getters: {
        examData: (state) => state.examData,
        examQuery: (state) => state.examQuery,
        examId: (state) => state.examId,
        finalExamWeight: (state) => state.finalExamWeight,
        courseGoalCount: (state) => state.courseGoalCount,
        courseGoals: (state) => state.courseGoals,
        examQuestionsOptions: (state) => state.examQuestionsOptions,
        questionsMap: (state) => state.questionsMap,
    },
});
