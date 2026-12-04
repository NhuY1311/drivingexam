package com.example.driving_exam_a1;

import com.example.driving_exam_a1.dto.*;
import com.example.driving_exam_a1.entity.Answer;
import com.example.driving_exam_a1.entity.LicenseCategory;
import com.example.driving_exam_a1.entity.Question;
import com.example.driving_exam_a1.repository.QuestionRepository;
import com.example.driving_exam_a1.service.ExamService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class DrivingExamA1ApplicationTests {

    @Autowired
    private ExamService examService;

    @Autowired
    private QuestionRepository questionRepository;

    @Test
    void contextLoadsAndSeedsAll600QuestionsAndCategories() {
        assertEquals(600, questionRepository.count());
        assertEquals(250, questionRepository.findByMotoEligibleTrueOrderByQuestionNumberAsc().size());

        List<LicenseCategory> cats = examService.getAllCategories();
        LicenseCategory catA1 = cats.stream().filter(c -> "A1".equals(c.getCode())).findFirst().orElseThrow();
        LicenseCategory catA = cats.stream().filter(c -> "A".equals(c.getCode())).findFirst().orElseThrow();
        assertEquals(21, catA1.getPassScore());
        assertTrue(catA1.getDescription().contains("125 cm"));
        assertEquals(23, catA.getPassScore());
        assertTrue(catA.getDescription().contains("trên 125 cm"));

        CandidateDto cand1 = examService.getCandidateBySbd("1");
        assertEquals("THÍ SINH SỐ 1", cand1.fullName());
        assertEquals("A1", cand1.defaultCategoryCode());

        CandidateDto cand2 = examService.getCandidateBySbd("2");
        assertEquals("A", cand2.defaultCategoryCode());

        assertEquals(10, examService.getExamSets("A1").size());
    }

    @Test
    void verifyA1AndAPassRulesAndCriticalFailure() {
        // 1. A1 passes with 21/25 and 0 critical wrong
        ExamSessionDto sA1 = examService.startExam(
                new StartExamRequest("1", null, null, null, null, null, "A1", "MOTO_DE_01")
        );
        assertEquals(25, sA1.totalQuestions());
        assertTrue(sA1.questions().stream().anyMatch(q -> Integer.valueOf(539).equals(q.questionNumber())));

        int wrongNormal = 0;
        for (ExamQuestionDto qDto : sA1.questions()) {
            Question entity = questionRepository.findById(qDto.questionId()).orElseThrow();
            int correctOpt = findCorrect(entity);
            if (!entity.isCritical() && wrongNormal < 4) {
                examService.saveAnswer(sA1.attemptId(), new SaveAnswerRequest(qDto.questionOrder(), correctOpt == 1 ? 2 : 1));
                wrongNormal++;
            } else {
                examService.saveAnswer(sA1.attemptId(), new SaveAnswerRequest(qDto.questionOrder(), correctOpt));
            }
        }
        ExamResultDto a1Pass = examService.submitExam(sA1.attemptId(), false);
        assertTrue(a1Pass.passed());
        assertEquals(21, a1Pass.correctCount());

        // 2. Hạng A FAILS with 22/25 (requires >= 23/25)
        ExamSessionDto sA = examService.startExam(
                new StartExamRequest("2", null, null, null, null, null, "A", "MOTO_DE_01")
        );
        int wrongA = 0;
        for (ExamQuestionDto qDto : sA.questions()) {
            Question entity = questionRepository.findById(qDto.questionId()).orElseThrow();
            int correctOpt = findCorrect(entity);
            if (!entity.isCritical() && wrongA < 3) {
                examService.saveAnswer(sA.attemptId(), new SaveAnswerRequest(qDto.questionOrder(), correctOpt == 1 ? 2 : 1));
                wrongA++;
            } else {
                examService.saveAnswer(sA.attemptId(), new SaveAnswerRequest(qDto.questionOrder(), correctOpt));
            }
        }
        ExamResultDto aFail22 = examService.submitExam(sA.attemptId(), false);
        assertFalse(aFail22.passed());
        assertEquals(22, aFail22.correctCount());

        // 3. Hạng A FAILS with 24/25 if 1 critical ("điểm liệt") question is wrong
        ExamSessionDto sACrit = examService.startExam(
                new StartExamRequest("2", null, null, null, null, null, "A", "MOTO_DE_01")
        );
        boolean failedOneCrit = false;
        for (ExamQuestionDto qDto : sACrit.questions()) {
            Question entity = questionRepository.findById(qDto.questionId()).orElseThrow();
            int correctOpt = findCorrect(entity);
            if (entity.isCritical() && !failedOneCrit) {
                examService.saveAnswer(sACrit.attemptId(), new SaveAnswerRequest(qDto.questionOrder(), correctOpt == 1 ? 2 : 1));
                failedOneCrit = true;
            } else {
                examService.saveAnswer(sACrit.attemptId(), new SaveAnswerRequest(qDto.questionOrder(), correctOpt));
            }
        }
        assertTrue(failedOneCrit);
        ExamResultDto critFail = examService.submitExam(sACrit.attemptId(), false);
        assertFalse(critFail.passed());
        assertEquals(1, critFail.criticalWrongCount());

        // 4. Full 600 random mode & Category B (30 questions)
        ExamSessionDto sFull600 = examService.startExam(
                new StartExamRequest("4", null, null, null, null, null, "B", "RANDOM_600")
        );
        assertEquals(30, sFull600.totalQuestions());
    }

    private int findCorrect(Question entity) {
        return entity.getAnswers().stream()
                .filter(Answer::isCorrect)
                .mapToInt(Answer::getOptionOrder)
                .findFirst()
                .orElseThrow();
    }
}
