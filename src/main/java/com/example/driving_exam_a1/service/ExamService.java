package com.example.driving_exam_a1.service;

import com.example.driving_exam_a1.dto.*;
import com.example.driving_exam_a1.entity.*;
import com.example.driving_exam_a1.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ExamService {

    private final UserRepository userRepository;
    private final LicenseCategoryRepository categoryRepository;
    private final QuestionRepository questionRepository;
    private final ExamSetRepository examSetRepository;
    private final ExamAttemptRepository attemptRepository;
    private final ExamAttemptAnswerRepository attemptAnswerRepository;
    private final ExamResultRepository resultRepository;
    private final ObjectMapper objectMapper;

    public ExamService(UserRepository userRepository,
                       LicenseCategoryRepository categoryRepository,
                       QuestionRepository questionRepository,
                       ExamSetRepository examSetRepository,
                       ExamAttemptRepository attemptRepository,
                       ExamAttemptAnswerRepository attemptAnswerRepository,
                       ExamResultRepository resultRepository,
                       ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.questionRepository = questionRepository;
        this.examSetRepository = examSetRepository;
        this.attemptRepository = attemptRepository;
        this.attemptAnswerRepository = attemptAnswerRepository;
        this.resultRepository = resultRepository;
        this.objectMapper = objectMapper;
    }

    public List<LicenseCategory> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<ExamSet> getExamSets(String categoryCode) {
        List<ExamSet> sets = examSetRepository.findByCategoryCodeOrderByIdAsc("MOTO");
        if (sets.isEmpty()) {
            return examSetRepository.findAll();
        }
        return sets;
    }

    public CandidateDto getCandidateBySbd(String sbd) {
        User user = userRepository.findBySbd(sbd.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy thí sinh với SBD: " + sbd));
        return toCandidateDto(user);
    }

    @Transactional
    public CandidateDto upsertCandidate(CandidateDto req) {
        String sbd = (req.sbd() == null || req.sbd().isBlank()) ? "1" : req.sbd().trim();
        User user = userRepository.findBySbd(sbd).orElseGet(User::new);
        user.setSbd(sbd);
        user.setFullName(nonBlankOrDefault(req.fullName(), "THÍ SINH SỐ " + sbd).toUpperCase());
        user.setBirthDate(nonBlankOrDefault(req.birthDate(), "01/01/2000"));
        user.setIdNumber(nonBlankOrDefault(req.idNumber(), "090000000000" + sbd));
        user.setAddress(nonBlankOrDefault(req.address(), "VIỆT NAM").toUpperCase());
        user.setTrainingUnit(nonBlankOrDefault(req.trainingUnit(), "Trung tâm Đào tạo &SHLX"));
        user.setDefaultCategoryCode(nonBlankOrDefault(req.defaultCategoryCode(), "A1").toUpperCase());
        return toCandidateDto(userRepository.save(user));
    }

    @Transactional
    public ExamSessionDto startExam(StartExamRequest req) {
        String sbd = nonBlankOrDefault(req.sbd(), "1");
        String categoryCode = nonBlankOrDefault(req.categoryCode(), "A1").toUpperCase();
        LicenseCategory category = categoryRepository.findByCode(categoryCode)
                .orElseGet(() -> categoryRepository.findByCode("A1")
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Thiếu cấu hình hạng GPLX")));

        User user = userRepository.findBySbd(sbd).orElseGet(() -> {
            User created = new User(
                    sbd,
                    nonBlankOrDefault(req.fullName(), "THÍ SINH SBD " + sbd).toUpperCase(),
                    nonBlankOrDefault(req.birthDate(), "01/01/2000"),
                    nonBlankOrDefault(req.idNumber(), "09000000000" + sbd),
                    nonBlankOrDefault(req.address(), "VIỆT NAM").toUpperCase(),
                    nonBlankOrDefault(req.trainingUnit(), "Trung tâm Đào tạo &SHLX"),
                    category.getCode()
            );
            return userRepository.save(created);
        });

        if (req.fullName() != null && !req.fullName().isBlank()) {
            user.setFullName(req.fullName().trim().toUpperCase());
            if (req.birthDate() != null && !req.birthDate().isBlank()) user.setBirthDate(req.birthDate().trim());
            if (req.idNumber() != null && !req.idNumber().isBlank()) user.setIdNumber(req.idNumber().trim());
            if (req.address() != null && !req.address().isBlank()) user.setAddress(req.address().trim().toUpperCase());
            if (req.trainingUnit() != null && !req.trainingUnit().isBlank()) user.setTrainingUnit(req.trainingUnit().trim());
            user = userRepository.save(user);
        }

        String examSetCode = nonBlankOrDefault(req.examSetCode(), "RANDOM");
        boolean useAll600 = "B".equalsIgnoreCase(category.getCode()) || "RANDOM_600".equalsIgnoreCase(examSetCode);

        ExamSet selectedSet = null;
        List<Question> pickedQuestions;
        String examMode;

        if (!"RANDOM".equalsIgnoreCase(examSetCode)
                && !"RANDOM_600".equalsIgnoreCase(examSetCode)
                && !"CRITICAL_ONLY".equalsIgnoreCase(examSetCode)) {
            selectedSet = examSetRepository.findByCode(examSetCode)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bộ đề: " + examSetCode));
            pickedQuestions = loadQuestionsFromJsonIds(selectedSet.getQuestionIdsJson());
            examMode = selectedSet.getName();
        } else if ("CRITICAL_ONLY".equalsIgnoreCase(examSetCode)) {
            pickedQuestions = buildCriticalPracticeQuestions(category.getQuestionCount(), useAll600);
            examMode = useAll600 ? "Ôn tập 60 câu điểm liệt (CSGT 2025)" : "Ôn tập câu điểm liệt hạng " + category.getCode();
        } else if ("RANDOM_600".equalsIgnoreCase(examSetCode) || useAll600) {
            pickedQuestions = buildBalancedRandomQuestions(category.getQuestionCount(), true);
            examMode = "Ngẫu nhiên từ bộ 600 câu CSGT 2025";
        } else {
            pickedQuestions = buildBalancedRandomQuestions(category.getQuestionCount(), false);
            examMode = "Tự Luyện Mô tô - Đề ngẫu nhiên chuẩn (250 câu " + category.getCode() + ")";
        }

        List<Long> orderedIds = pickedQuestions.stream().map(Question::getId).toList();
        String orderJson;
        try {
            orderJson = objectMapper.writeValueAsString(orderedIds);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi khởi tạo đề thi");
        }

        ExamAttempt attempt = new ExamAttempt();
        attempt.setUser(user);
        attempt.setCategoryCode(category.getCode());
        attempt.setExamSet(selectedSet);
        attempt.setExamMode(examMode);
        attempt.setTotalQuestions(pickedQuestions.size());
        attempt.setDurationSeconds(category.getDurationSeconds());
        attempt.setStartedAt(Instant.now());
        attempt.setStatus("IN_PROGRESS");
        attempt.setQuestionOrderJson(orderJson);
        attempt = attemptRepository.save(attempt);

        List<ExamAttemptAnswer> answerSlots = new ArrayList<>();
        for (int i = 0; i < pickedQuestions.size(); i++) {
            ExamAttemptAnswer slot = new ExamAttemptAnswer();
            slot.setAttempt(attempt);
            slot.setQuestion(pickedQuestions.get(i));
            slot.setQuestionOrder(i + 1);
            slot.setSelectedOptionOrder(null);
            slot.setCorrect(null);
            answerSlots.add(slot);
        }
        attemptAnswerRepository.saveAll(answerSlots);

        return buildSessionDto(attempt, category, answerSlots);
    }

    @Transactional
    public ExamSessionDto getExamSession(Long attemptId) {
        ExamAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy lượt thi"));
        LicenseCategory category = categoryRepository.findByCode(attempt.getCategoryCode())
                .orElseGet(() -> categoryRepository.findByCode("A1").orElseThrow());

        long remaining = computeRemainingSeconds(attempt);
        if ("IN_PROGRESS".equals(attempt.getStatus()) && remaining <= 0) {
            submitExam(attemptId, true);
            attempt = attemptRepository.findById(attemptId).orElseThrow();
        }

        List<ExamAttemptAnswer> slots = attemptAnswerRepository.findByAttemptIdOrderByQuestionOrderAsc(attemptId);
        return buildSessionDto(attempt, category, slots);
    }

    @Transactional
    public void saveAnswer(Long attemptId, SaveAnswerRequest req) {
        ExamAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy lượt thi"));

        if (!"IN_PROGRESS".equals(attempt.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bài thi đã kết thúc, không thể thay đổi đáp án");
        }

        ExamAttemptAnswer slot = attemptAnswerRepository.findByAttemptIdAndQuestionOrder(attemptId, req.questionOrder())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy câu hỏi số " + req.questionOrder()));

        slot.setSelectedOptionOrder(req.selectedOptionOrder());
        attemptAnswerRepository.save(slot);
    }

    @Transactional
    public ExamResultDto submitExam(Long attemptId, boolean expired) {
        ExamAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy lượt thi"));

        Optional<ExamResult> existing = resultRepository.findByAttemptId(attemptId);
        if (existing.isPresent()) {
            return buildResultDto(attempt, existing.get());
        }

        LicenseCategory category = categoryRepository.findByCode(attempt.getCategoryCode())
                .orElseGet(() -> categoryRepository.findByCode("A1").orElseThrow());

        List<ExamAttemptAnswer> slots = attemptAnswerRepository.findByAttemptIdOrderByQuestionOrderAsc(attemptId);
        int correctCount = 0;
        int wrongCount = 0;
        int unansweredCount = 0;
        int criticalWrongCount = 0;

        for (ExamAttemptAnswer slot : slots) {
            Question question = slot.getQuestion();
            int correctOpt = findCorrectOptionOrder(question);
            Integer selected = slot.getSelectedOptionOrder();

            boolean isCorrect;
            if (selected == null) {
                unansweredCount++;
                isCorrect = false;
            } else if (selected == correctOpt) {
                correctCount++;
                isCorrect = true;
            } else {
                wrongCount++;
                isCorrect = false;
            }
            slot.setCorrect(isCorrect);
            if (!isCorrect && question.isCritical()) {
                criticalWrongCount++;
            }
        }
        attemptAnswerRepository.saveAll(slots);

        Instant now = Instant.now();
        long elapsed = Duration.between(attempt.getStartedAt(), now).getSeconds();
        int timeSpent = (int) Math.min(attempt.getDurationSeconds(), Math.max(0, elapsed));

        attempt.setSubmittedAt(now);
        attempt.setStatus(expired ? "EXPIRED" : "SUBMITTED");
        attemptRepository.save(attempt);

        boolean passed = (criticalWrongCount == 0) && (correctCount >= category.getPassScore());
        String failReason = null;
        if (!passed) {
            if (criticalWrongCount > 0 && correctCount < category.getPassScore()) {
                failReason = String.format("Sai/bỏ trống %d câu điểm liệt và chỉ đúng %d/%d câu (yêu cầu ≥ %d).",
                        criticalWrongCount, correctCount, attempt.getTotalQuestions(), category.getPassScore());
            } else if (criticalWrongCount > 0) {
                failReason = String.format("Không đạt do sai hoặc bỏ trống %d câu điểm liệt.", criticalWrongCount);
            } else {
                failReason = String.format("Không đạt do số câu đúng (%d/%d) thấp hơn mức tối thiểu (%d/%d).",
                        correctCount, attempt.getTotalQuestions(), category.getPassScore(), attempt.getTotalQuestions());
            }
        }

        ExamResult result = new ExamResult();
        result.setAttempt(attempt);
        result.setCorrectCount(correctCount);
        result.setWrongCount(wrongCount);
        result.setUnansweredCount(unansweredCount);
        result.setTotalQuestions(attempt.getTotalQuestions());
        result.setCriticalWrongCount(criticalWrongCount);
        result.setPassed(passed);
        result.setFailReason(failReason);
        result.setTimeSpentSeconds(timeSpent);
        result = resultRepository.save(result);

        return buildResultDto(attempt, result);
    }

    @Transactional(readOnly = true)
    public ExamResultDto getExamResult(Long attemptId) {
        ExamAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy lượt thi"));
        ExamResult result = resultRepository.findByAttemptId(attemptId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bài thi chưa được nộp"));
        return buildResultDto(attempt, result);
    }

    @Transactional(readOnly = true)
    public List<ExamHistoryItemDto> getHistory(String sbd) {
        List<ExamAttempt> attempts = (sbd != null && !sbd.isBlank())
                ? attemptRepository.findByUserSbdOrderByStartedAtDesc(sbd.trim())
                : attemptRepository.findTop30ByOrderByStartedAtDesc();

        List<ExamHistoryItemDto> items = new ArrayList<>();
        for (ExamAttempt a : attempts) {
            Optional<ExamResult> res = resultRepository.findByAttemptId(a.getId());
            items.add(new ExamHistoryItemDto(
                    a.getId(),
                    a.getUser().getSbd(),
                    a.getUser().getFullName(),
                    a.getCategoryCode(),
                    a.getExamMode(),
                    a.getStatus(),
                    a.getStartedAt(),
                    a.getSubmittedAt(),
                    res.map(ExamResult::getCorrectCount).orElse(null),
                    a.getTotalQuestions(),
                    res.map(ExamResult::getCriticalWrongCount).orElse(null),
                    res.map(ExamResult::isPassed).orElse(null),
                    res.map(ExamResult::getTimeSpentSeconds).orElse(null)
            ));
        }
        return items;
    }

    private List<Question> loadQuestionsFromJsonIds(String json) {
        try {
            List<Long> ids = objectMapper.readValue(json, new TypeReference<>() {});
            Map<Long, Question> byId = questionRepository.findAllById(ids).stream()
                    .collect(Collectors.toMap(Question::getId, Function.identity()));
            List<Question> ordered = new ArrayList<>();
            for (Long id : ids) {
                Question q = byId.get(id);
                if (q != null) ordered.add(q);
            }
            return ordered;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi đọc bộ đề thi");
        }
    }

    private List<Question> buildBalancedRandomQuestions(int targetCount, boolean useAll600) {
        List<Question> all = new ArrayList<>(useAll600
                ? questionRepository.findAllByOrderByQuestionNumberAsc()
                : questionRepository.findByMotoEligibleTrueOrderByQuestionNumberAsc());

        List<Question> critical = new ArrayList<>();
        List<Question> ch1 = new ArrayList<>();
        List<Question> ch2 = new ArrayList<>();
        List<Question> ch34 = new ArrayList<>();
        List<Question> signs = new ArrayList<>();
        List<Question> sahinh = new ArrayList<>();

        for (Question q : all) {
            if (q.isCritical()) {
                critical.add(q);
            } else {
                switch (q.getTopic()) {
                    case "BIEN_BAO" -> signs.add(q);
                    case "SA_HINH" -> sahinh.add(q);
                    case "VAN_HOA_DAO_DUC" -> ch2.add(q);
                    case "KY_THUAT_LAI_XE", "CAU_TAO_SUA_CHUA" -> ch34.add(q);
                    default -> ch1.add(q);
                }
            }
        }

        Collections.shuffle(critical);
        Collections.shuffle(ch1);
        Collections.shuffle(ch2);
        Collections.shuffle(ch34);
        Collections.shuffle(signs);
        Collections.shuffle(sahinh);

        List<Question> selected = new ArrayList<>();
        if (targetCount == 30) {
            // 30-question full 600 structure
            addUpTo(selected, critical, 1);
            addUpTo(selected, ch1, 8);
            addUpTo(selected, ch2, 1);
            addUpTo(selected, ch34, 2);
            addUpTo(selected, signs, 9);
            addUpTo(selected, sahinh, 9);
        } else {
            // Official 25-question A1/A structure: 1 critical + 8 Ch1 + 1 Ch2 + 1 Ch3 + 8 signs + 6 sa hinh = 25
            addUpTo(selected, critical, 1);
            addUpTo(selected, ch1, 8);
            addUpTo(selected, ch2, 1);
            addUpTo(selected, ch34, 1);
            addUpTo(selected, signs, 8);
            addUpTo(selected, sahinh, 6);
        }

        if (selected.size() < targetCount) {
            Set<Long> used = selected.stream().map(Question::getId).collect(Collectors.toSet());
            Collections.shuffle(all);
            for (Question q : all) {
                if (selected.size() >= targetCount) break;
                if (!used.contains(q.getId())) {
                    selected.add(q);
                    used.add(q.getId());
                }
            }
        }

        return selected.subList(0, Math.min(targetCount, selected.size()));
    }

    private List<Question> buildCriticalPracticeQuestions(int targetCount, boolean useAll600) {
        List<Question> all = new ArrayList<>(useAll600
                ? questionRepository.findAllByOrderByQuestionNumberAsc()
                : questionRepository.findByMotoEligibleTrueOrderByQuestionNumberAsc());
        List<Question> critical = all.stream().filter(Question::isCritical).collect(Collectors.toCollection(ArrayList::new));
        List<Question> others = all.stream().filter(q -> !q.isCritical()).collect(Collectors.toCollection(ArrayList::new));
        Collections.shuffle(critical);
        Collections.shuffle(others);

        List<Question> selected = new ArrayList<>(critical);
        for (Question q : others) {
            if (selected.size() >= targetCount) break;
            selected.add(q);
        }
        return selected.subList(0, Math.min(targetCount, selected.size()));
    }

    private void addUpTo(List<Question> dest, List<Question> source, int count) {
        for (int i = 0; i < Math.min(count, source.size()); i++) {
            dest.add(source.get(i));
        }
    }

    private ExamSessionDto buildSessionDto(ExamAttempt attempt, LicenseCategory category, List<ExamAttemptAnswer> slots) {
        List<ExamQuestionDto> questionDtos = slots.stream().map(slot -> {
            Question q = slot.getQuestion();
            List<ExamOptionDto> opts = q.getAnswers().stream()
                    .map(a -> new ExamOptionDto(a.getOptionOrder(), a.getContent()))
                    .toList();
            return new ExamQuestionDto(
                    slot.getQuestionOrder(),
                    q.getId(),
                    q.getQuestionNumber(),
                    q.getTopic(),
                    q.getContent(),
                    q.getImageUrl(),
                    q.isCritical(),
                    slot.getSelectedOptionOrder(),
                    opts
            );
        }).toList();

        return new ExamSessionDto(
                attempt.getId(),
                attempt.getStatus(),
                attempt.getUser().getSbd(),
                attempt.getUser().getFullName(),
                attempt.getUser().getIdNumber(),
                attempt.getCategoryCode(),
                category.getName(),
                attempt.getExamMode(),
                attempt.getTotalQuestions(),
                attempt.getDurationSeconds(),
                computeRemainingSeconds(attempt),
                category.getPassScore(),
                attempt.getStartedAt(),
                questionDtos
        );
    }

    private ExamResultDto buildResultDto(ExamAttempt attempt, ExamResult result) {
        LicenseCategory category = categoryRepository.findByCode(attempt.getCategoryCode())
                .orElseGet(() -> categoryRepository.findByCode("A1").orElseThrow());
        List<ExamAttemptAnswer> slots = attemptAnswerRepository.findByAttemptIdOrderByQuestionOrderAsc(attempt.getId());

        List<ReviewQuestionDto> reviewQuestions = slots.stream().map(slot -> {
            Question q = slot.getQuestion();
            int correctOpt = findCorrectOptionOrder(q);
            boolean isCorrect = Boolean.TRUE.equals(slot.getCorrect());
            List<ExamOptionDto> opts = q.getAnswers().stream()
                    .map(a -> new ExamOptionDto(a.getOptionOrder(), a.getContent()))
                    .toList();
            return new ReviewQuestionDto(
                    slot.getQuestionOrder(),
                    q.getId(),
                    q.getQuestionNumber(),
                    q.getTopic(),
                    q.getContent(),
                    q.getImageUrl(),
                    q.isCritical(),
                    slot.getSelectedOptionOrder(),
                    correctOpt,
                    isCorrect,
                    q.getExplanation(),
                    opts
            );
        }).toList();

        User user = attempt.getUser();
        return new ExamResultDto(
                attempt.getId(),
                user.getSbd(),
                user.getFullName(),
                user.getBirthDate(),
                user.getIdNumber(),
                user.getAddress(),
                attempt.getCategoryCode(),
                attempt.getExamMode(),
                result.getCorrectCount(),
                result.getWrongCount(),
                result.getUnansweredCount(),
                result.getTotalQuestions(),
                category.getPassScore(),
                result.getCriticalWrongCount(),
                result.isPassed(),
                result.getFailReason(),
                result.getTimeSpentSeconds(),
                attempt.getStartedAt(),
                attempt.getSubmittedAt(),
                reviewQuestions
        );
    }

    private long computeRemainingSeconds(ExamAttempt attempt) {
        if (!"IN_PROGRESS".equals(attempt.getStatus())) {
            return 0;
        }
        long elapsed = Duration.between(attempt.getStartedAt(), Instant.now()).getSeconds();
        return Math.max(0, attempt.getDurationSeconds() - elapsed);
    }

    private int findCorrectOptionOrder(Question q) {
        return q.getAnswers().stream()
                .filter(Answer::isCorrect)
                .mapToInt(Answer::getOptionOrder)
                .findFirst()
                .orElse(1);
    }

    private CandidateDto toCandidateDto(User user) {
        return new CandidateDto(
                user.getSbd(),
                user.getFullName(),
                user.getBirthDate(),
                user.getIdNumber(),
                user.getAddress(),
                user.getTrainingUnit(),
                user.getDefaultCategoryCode()
        );
    }

    private String nonBlankOrDefault(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }
}
