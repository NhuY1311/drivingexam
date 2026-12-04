package com.example.driving_exam_a1.config;

import com.example.driving_exam_a1.entity.*;
import com.example.driving_exam_a1.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.*;

@Component
public class DataInitializer implements CommandLineRunner {

    private final LicenseCategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final ExamSetRepository examSetRepository;
    private final ObjectMapper objectMapper;

    public DataInitializer(LicenseCategoryRepository categoryRepository,
                           UserRepository userRepository,
                           QuestionRepository questionRepository,
                           ExamSetRepository examSetRepository,
                           ObjectMapper objectMapper) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.examSetRepository = examSetRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        seedCategories();
        seedUsers();
        List<Question> allQuestions = seedQuestions();
        seedExamSets(allQuestions);
    }

    private void seedCategories() {
        upsertCategory("A1", "Hạng A1", "Tự Luyện Mô tô", 25, 1140, 21,
                "Cấp cho người lái xe mô tô hai bánh có dung tích xi-lanh đến 125 cm³ hoặc có công suất động cơ điện đến 11 kW.");
        upsertCategory("A", "Hạng A", "Tự Luyện Mô tô", 25, 1140, 23,
                "Cấp cho người lái xe mô tô hai bánh có dung tích xi-lanh trên 125 cm³ hoặc có công suất động cơ điện trên 11 kW (bao gồm cả các xe phân khối lớn trên 175 cm³ trước đây và được điều khiển cả xe thuộc hạng A1).");
        upsertCategory("B1", "Hạng B1", "Tự Luyện Mô tô", 25, 1140, 21,
                "Cấp cho người lái xe mô tô ba bánh và các loại xe quy định cho giấy phép lái xe hạng A1.");
        upsertCategory("B", "Hạng B", "Ôn luyện 600 câu CSGT", 30, 1200, 27,
                "Cấp cho người lái xe ô tô chở người đến 08 chỗ (không kể chỗ của người lái xe), ô tô tải đến 3.500 kg.");
    }

    private void upsertCategory(String code, String name, String courseName,
                                int questionCount, int durationSeconds, int passScore, String description) {
        LicenseCategory cat = categoryRepository.findByCode(code).orElseGet(LicenseCategory::new);
        cat.setCode(code);
        cat.setName(name);
        cat.setCourseName(courseName);
        cat.setQuestionCount(questionCount);
        cat.setDurationSeconds(durationSeconds);
        cat.setPassScore(passScore);
        cat.setDescription(description);
        categoryRepository.save(cat);
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;
        userRepository.saveAll(List.of(
                new User("1", "THÍ SINH SỐ 1", "08/08/1998", "0902367543278", "VIỆT NAM", "Trung tâm Đào tạo &SHLX", "A1"),
                new User("2", "THÍ SINH SỐ 2", "12/05/1999", "0902367543279", "HÀ NỘI", "Trung tâm Đào tạo &SHLX", "A"),
                new User("3", "THÍ SINH SỐ 3", "20/10/1997", "0902367543280", "ĐÀ NẴNG", "Trung tâm Đào tạo &SHLX", "B1"),
                new User("4", "THÍ SINH SỐ 4", "15/03/2000", "0902367543281", "TP. HỒ CHÍ MINH", "Trung tâm Đào tạo &SHLX", "B")
        ));
    }

    private List<Question> seedQuestions() throws Exception {
        if (questionRepository.count() >= 600) {
            return questionRepository.findAllByOrderByQuestionNumberAsc();
        }

        ClassPathResource resource = new ClassPathResource("data/questions-600.json");
        List<SeedQuestionJson> items;
        try (InputStream is = resource.getInputStream()) {
            items = objectMapper.readValue(is, new TypeReference<>() {});
        }

        Set<Integer> existingNums = new HashSet<>();
        for (Question existing : questionRepository.findAllByOrderByQuestionNumberAsc()) {
            if (existing.getQuestionNumber() != null) {
                existingNums.add(existing.getQuestionNumber());
            }
        }

        List<Question> toSave = new ArrayList<>();
        for (SeedQuestionJson item : items) {
            if (existingNums.contains(item.questionNumber())) continue;

            int correctOrd = item.options().stream()
                    .filter(SeedOptionJson::correct)
                    .mapToInt(SeedOptionJson::optionOrder)
                    .findFirst()
                    .orElse(1);

            String explanation = item.critical()
                    ? String.format("Đáp án đúng là phương án %d (Bộ 600 câu hỏi Cục CSGT 2025). Lưu ý: Đây là câu điểm liệt về tình huống mất an toàn giao thông nghiêm trọng.", correctOrd)
                    : String.format("Đáp án đúng là phương án %d (Bộ 600 câu hỏi Cục CSGT 2025).", correctOrd);

            Question q = new Question(
                    item.questionNumber(),
                    item.motoEligible() ? "MOTO" : "OTO",
                    item.topic(),
                    item.content(),
                    item.imageUrl(),
                    item.critical(),
                    explanation
            );
            q.setMotoEligible(item.motoEligible());
            for (SeedOptionJson opt : item.options()) {
                q.addAnswer(new Answer(opt.optionOrder(), opt.content(), opt.correct()));
            }
            toSave.add(q);
        }

        if (!toSave.isEmpty()) {
            questionRepository.saveAll(toSave);
        }
        return questionRepository.findAllByOrderByQuestionNumberAsc();
    }

    private void seedExamSets(List<Question> allQuestions) throws Exception {
        if (examSetRepository.count() >= 10 || allQuestions.size() < 250) return;

        // Partition the 250 Moto A1/A questions into 10 official-style 25-question sets (10 x 25 = 250)
        List<Question> motoCrit = new ArrayList<>();
        List<Question> motoCh1 = new ArrayList<>();
        List<Question> motoCh2 = new ArrayList<>();
        List<Question> motoCh3 = new ArrayList<>();
        List<Question> motoCh5 = new ArrayList<>();
        List<Question> motoCh6 = new ArrayList<>();
        Question q539 = null;

        for (Question q : allQuestions) {
            if (!q.isMotoEligible()) continue;
            if (Integer.valueOf(539).equals(q.getQuestionNumber())) {
                q539 = q;
            }
            if (q.isCritical()) {
                motoCrit.add(q);
            } else {
                switch (q.getTopic()) {
                    case "KHAI_NIEM_QUY_TAC" -> motoCh1.add(q);
                    case "VAN_HOA_DAO_DUC" -> motoCh2.add(q);
                    case "KY_THUAT_LAI_XE", "CAU_TAO_SUA_CHUA" -> motoCh3.add(q);
                    case "BIEN_BAO" -> motoCh5.add(q);
                    case "SA_HINH" -> motoCh6.add(q);
                    default -> motoCh1.add(q);
                }
            }
        }

        // Build 10 balanced 25-question sets for Moto A1/A
        List<Question> pool = new ArrayList<>();
        pool.addAll(motoCrit);
        pool.addAll(motoCh1);
        pool.addAll(motoCh2);
        pool.addAll(motoCh3);
        pool.addAll(motoCh5);
        pool.addAll(motoCh6);

        // Slice cleanly by buckets per set: 1-2 critical, ~9 Ch1/Ch2/Ch3, 9 signs, 3-4 sa hinh = 25 per set
        int critIdx = 0, ch1Idx = 0, ch2Idx = 0, ch3Idx = 0, ch5Idx = 0, ch6Idx = 0;

        List<ExamSet> setsToSave = new ArrayList<>();
        for (int setNum = 1; setNum <= 10; setNum++) {
            String code = String.format("MOTO_DE_%02d", setNum);
            if (examSetRepository.findByCode(code).isPresent()) continue;

            List<Question> picked = new ArrayList<>();
            critIdx = take(picked, motoCrit, critIdx, 1);
            ch1Idx = take(picked, motoCh1, ch1Idx, 8);
            ch2Idx = take(picked, motoCh2, ch2Idx, 1);
            ch3Idx = take(picked, motoCh3, ch3Idx, 1);
            ch5Idx = take(picked, motoCh5, ch5Idx, 9);
            ch6Idx = take(picked, motoCh6, ch6Idx, 3);

            // Top up to 25 from remaining unused critical/ch1/ch6 items
            Set<Long> used = new HashSet<>();
            picked.forEach(q -> used.add(q.getId()));
            for (Question candidate : pool) {
                if (picked.size() >= 25) break;
                if (!used.contains(candidate.getId())) {
                    picked.add(candidate);
                    used.add(candidate.getId());
                }
            }

            // In Đề số 1, put Question 539 (from Screenshot 1) at position #23 (index 22)
            if (setNum == 1 && q539 != null) {
                int idx539 = -1;
                for (int i = 0; i < picked.size(); i++) {
                    if (picked.get(i).getId().equals(q539.getId())) {
                        idx539 = i;
                        break;
                    }
                }
                if (idx539 >= 0 && picked.size() >= 23) {
                    Collections.swap(picked, idx539, 22);
                } else if (picked.size() >= 23) {
                    picked.set(22, q539);
                }
            }

            List<Long> ids = picked.stream().map(Question::getId).toList();
            String name = String.format("Đề chuẩn A1/A - Đề số %02d (25 câu)", setNum);
            setsToSave.add(new ExamSet(code, name, "MOTO", objectMapper.writeValueAsString(ids)));
        }

        if (!setsToSave.isEmpty()) {
            examSetRepository.saveAll(setsToSave);
        }
    }

    private int take(List<Question> dest, List<Question> src, int startIdx, int count) {
        int idx = startIdx;
        for (int i = 0; i < count && idx < src.size(); i++) {
            dest.add(src.get(idx++));
        }
        return idx;
    }

    public record SeedOptionJson(int optionOrder, String content, boolean correct) {}

    public record SeedQuestionJson(
            int questionNumber,
            String topic,
            boolean critical,
            boolean motoEligible,
            String content,
            String imageUrl,
            List<SeedOptionJson> options
    ) {}
}
