package com.ssm.service.impl;

import com.ssm.dao.StuInfoDao;
import com.ssm.dao.TestScoreDao;
import com.ssm.po.StuInfo;
import com.ssm.service.EvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EvaluationServiceImpl implements EvaluationService {

    @Autowired
    private TestScoreDao testScoreDao;

    @Autowired
    private StuInfoDao stuInfoDao;

    // ── Exercise advice map: item_code → grade_label → advice ──
    private static final Map<String, Map<String, String>> EXERCISE_ADVICE = new LinkedHashMap<>();

    static {
        Map<String, String> bmi = new LinkedHashMap<>();
        bmi.put("优秀", "BMI处于理想范围，请继续保持良好的饮食和运动习惯。");
        bmi.put("良好", "BMI状况良好，建议继续保持规律运动，注意饮食均衡。");
        bmi.put("及格", "BMI接近正常范围上限，建议适当增加有氧运动（慢跑、游泳、骑自行车），控制高热量食物摄入。");
        bmi.put("不及格", "BMI需要关注。建议：（1）调整饮食结构，减少油炸食品和含糖饮料；（2）每周进行3-5次有氧运动，每次30分钟以上，如慢跑、游泳、跳绳。");
        EXERCISE_ADVICE.put("bmi", bmi);

        Map<String, String> vc = new LinkedHashMap<>();
        vc.put("优秀", "肺活量优秀，心肺功能良好，建议继续保持有氧运动习惯。");
        vc.put("良好", "肺活量良好，建议坚持有氧运动，如慢跑、游泳，保持心肺功能水平。");
        vc.put("及格", "肺活量一般，建议加强有氧训练：每天练习深呼吸（腹式呼吸），每周慢跑2-3次，每次20分钟以上。");
        vc.put("不及格", "肺活量需重点提升。建议：（1）每天做深呼吸练习，吸气5秒→屏气3秒→呼气5秒，重复10次；（2）每周3次有氧运动：快走、慢跑、游泳，逐步增加运动强度。");
        EXERCISE_ADVICE.put("vital_capacity", vc);

        Map<String, String> run50 = new LinkedHashMap<>();
        run50.put("优秀", "速度素质优秀，爆发力良好，建议继续保持。");
        run50.put("良好", "50米跑成绩良好，速度素质不错，可继续通过短距离冲刺训练提升。");
        run50.put("及格", "50米跑速度一般，建议进行起跑反应训练和下坡跑、高抬腿等爆发力训练，每周2-3次。");
        run50.put("不及格", "50米跑需加强。建议：（1）每周2次爆发力训练：高抬腿、蛙跳、短距离冲刺；（2）练习起跑技术，提高反应速度。");
        EXERCISE_ADVICE.put("50m", run50);

        Map<String, String> jump = new LinkedHashMap<>();
        jump.put("优秀", "立定跳远成绩优秀，下肢力量充足。");
        jump.put("良好", "立定跳远成绩良好，下肢力量不错，可继续提升。");
        jump.put("及格", "立定跳远成绩一般，建议加强下肢力量训练：深蹲、提踵、纵跳，每周2-3次。");
        jump.put("不及格", "立定跳远需加强。建议：（1）练习深蹲和弓步蹲增强腿部力量；（2）练习摆臂配合起跳的技术动作；（3）每周3次跳跃训练。");
        EXERCISE_ADVICE.put("standing_jump", jump);

        Map<String, String> endurance = new LinkedHashMap<>();
        endurance.put("优秀", "耐力素质优秀，心肺耐力良好。");
        endurance.put("良好", "耐力跑成绩良好，心肺耐力不错，建议保持中长跑训练频率。");
        endurance.put("及格", "耐力跑成绩一般，建议每周进行2次中长跑训练（1000-2000米），逐步提高耐力水平。");
        endurance.put("不及格", "耐力跑需重点提升。建议：（1）从快走开始，逐步过渡到慢跑，每周3次；（2）采用间歇训练法：快跑1分钟+慢走2分钟，重复5-8组；（3）循序渐进增加跑步距离。");
        EXERCISE_ADVICE.put("endurance_run", endurance);

        Map<String, String> situp = new LinkedHashMap<>();
        situp.put("优秀", "仰卧起坐成绩优秀，核心力量充足。");
        situp.put("良好", "仰卧起坐成绩良好，核心力量不错，建议继续保持。");
        situp.put("及格", "仰卧起坐成绩一般，建议加强核心力量训练：每天做仰卧起坐3组，每组15-20次；增加平板支撑训练。");
        situp.put("不及格", "仰卧起坐需加强。建议：（1）每天练习仰卧起坐，从每组10次开始，逐步增加；（2）配合平板支撑增强核心肌群；（3）保持规律训练，每周至少4次。");
        EXERCISE_ADVICE.put("sit_up", situp);

        Map<String, String> pullup = new LinkedHashMap<>();
        pullup.put("优秀", "引体向上成绩优秀，上肢和背部力量充沛。");
        pullup.put("良好", "引体向上成绩良好，上肢力量不错，建议继续加强。");
        pullup.put("及格", "引体向上成绩一般，建议加强上肢力量训练：俯卧撑、哑铃划船、悬垂训练，每周2-3次。");
        pullup.put("不及格", "引体向上需加强。建议：（1）从悬垂训练开始，增强握力和肩背力量；（2）练习俯卧撑和弹力带划船；（3）使用助力引体向上器材逐步提升。");
        EXERCISE_ADVICE.put("pull_up", pullup);

        Map<String, String> bend = new LinkedHashMap<>();
        bend.put("优秀", "坐位体前屈成绩优秀，身体柔韧性好。");
        bend.put("良好", "坐位体前屈成绩良好，柔韧性不错，建议继续坚持拉伸训练。");
        bend.put("及格", "坐位体前屈成绩一般，建议每天做拉伸练习：站立前屈、坐姿分腿前屈、压腿等，每个动作保持15-30秒。");
        bend.put("不及格", "坐位体前屈需加强。建议：（1）每天进行全身拉伸，重点拉伸大腿后侧和下背部；（2）练习站立前屈、坐姿体前屈，保持20-30秒，重复3-5次；（3）循序渐进，切勿暴力拉伸。");
        EXERCISE_ADVICE.put("forward_bend", bend);
    }

    private static final String DEFAULT_ADVICE = "建议咨询体育老师制定个性化训练计划。";

    @Override
    public Map<String, Object> getWarningOverview(String testTerm, String className) {
        List<Map<String, Object>> students = testScoreDao.findStudentWarningStatus(testTerm, className);

        int total = students.size();
        int failingCount = 0;
        int weakItemCount = 0;
        int attentionCount = 0; // students with 2+ failing items

        List<Map<String, Object>> studentStatusList = new ArrayList<>();

        for (Map<String, Object> stu : students) {
            Number fc = (Number) stu.get("fail_count");
            Number lc = (Number) stu.get("low_score_count");
            int fail = fc != null ? fc.intValue() : 0;
            int low = lc != null ? lc.intValue() : 0;
            int totalFail = Math.max(fail, low);

            if (totalFail > 0) {
                failingCount++;
                weakItemCount += totalFail;
            }
            if (totalFail >= 2) {
                attentionCount++;
            }

            // Determine status level
            String status;
            Number avg = (Number) stu.get("avg_score");
            double avgScore = avg != null ? avg.doubleValue() : 100;

            if (totalFail == 0 && avgScore >= 80) {
                status = "safe";
            } else if (totalFail == 0) {
                status = "normal";
            } else if (totalFail == 1) {
                status = "warning";
            } else {
                status = "danger";
            }

            Map<String, Object> statusItem = new LinkedHashMap<>();
            statusItem.put("stuNo", stu.get("stu_no"));
            statusItem.put("stuName", stu.get("stu_name"));
            statusItem.put("className", stu.get("class_name"));
            statusItem.put("avgScore", avgScore);
            statusItem.put("failCount", totalFail);
            statusItem.put("itemCount", stu.get("item_count"));
            statusItem.put("status", status);
            studentStatusList.add(statusItem);
        }

        double passRate = total > 0 ? Math.round(((double) (total - failingCount) / total) * 10000.0) / 100.0 : 0;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalStudents", total);
        result.put("failingStudents", failingCount);
        result.put("failingRate", total > 0 ? Math.round(((double) failingCount / total) * 10000.0) / 100.0 : 0);
        result.put("weakItemCount", weakItemCount);
        result.put("attentionCount", attentionCount);
        result.put("passRate", passRate);
        result.put("students", studentStatusList);
        return result;
    }

    @Override
    public List<Map<String, Object>> getFailingStudents(String testTerm, String className) {
        return testScoreDao.findFailingStudents(testTerm, className);
    }

    @Override
    public List<Map<String, Object>> getStudentWeakItems(String stuNo, String testTerm) {
        List<Map<String, Object>> items = testScoreDao.findStudentTermDetail(stuNo, testTerm);
        // Compute weight = how far from passing (60)
        for (Map<String, Object> item : items) {
            Number score = (Number) item.get("score");
            double s = score != null ? score.doubleValue() : 0;
            item.put("weakness", s < 60 ? "薄弱" : "正常");
            item.put("gap", s < 60 ? Math.round((60 - s) * 100.0) / 100.0 : 0);
        }
        return items;
    }

    @Override
    public List<String> getStudentTerms(String stuNo) {
        List<Map<String, Object>> archive = testScoreDao.findStudentArchive(stuNo);
        return archive.stream()
                .map(m -> (String) m.get("test_term"))
                .filter(Objects::nonNull)
                .distinct()
                .sorted(Collections.reverseOrder())
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getPersonalEvaluation(String stuNo, String testTerm) {
        List<Map<String, Object>> items = testScoreDao.findStudentTermDetail(stuNo, testTerm);
        if (items == null || items.isEmpty()) {
            return Map.of("found", false, "message", "未找到该生该学期的体测数据");
        }

        // Get student info
        StuInfo stu = stuInfoDao.findByStuNo(stuNo);
        String stuName = stu != null ? stu.getStuName() : stuNo;

        // Calculate overall stats
        double totalScore = 0;
        int failCount = 0;
        int excellentCount = 0;
        List<Map<String, Object>> weakItems = new ArrayList<>();
        List<Map<String, Object>> excellentItems = new ArrayList<>();

        for (Map<String, Object> item : items) {
            Number sc = (Number) item.get("score");
            double s = sc != null ? sc.doubleValue() : 0;
            totalScore += s;

            String grade = (String) item.get("grade_label");
            if ("不及格".equals(grade) || s < 60) {
                failCount++;
                item.put("advice", getExerciseAdvice((String) item.get("item_code"), grade));
                weakItems.add(item);
            }
            if ("优秀".equals(grade) && s >= 85) {
                item.put("advice", getExerciseAdvice((String) item.get("item_code"), grade));
                excellentItems.add(item);
            }
        }

        double avgScore = items.size() > 0 ? Math.round((totalScore / items.size()) * 100.0) / 100.0 : 0;

        // Generate evaluation text
        String evaluation = generateEvaluationText(stuName, testTerm, avgScore, items.size(), failCount, weakItems, excellentItems);

        // Generate overall advice
        String overallAdvice = generateOverallAdvice(avgScore, failCount, weakItems);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("found", true);
        result.put("stuNo", stuNo);
        result.put("stuName", stuName);
        result.put("testTerm", testTerm);
        result.put("avgScore", avgScore);
        result.put("totalItems", items.size());
        result.put("failCount", failCount);
        result.put("gradeLabel", getOverallGrade(avgScore));
        result.put("evaluation", evaluation);
        result.put("overallAdvice", overallAdvice);
        result.put("items", items);
        result.put("weakItems", weakItems);
        result.put("excellentItems", excellentItems);
        return result;
    }

    // ── Private helpers ──

    private String getExerciseAdvice(String itemCode, String gradeLabel) {
        if (itemCode == null) return DEFAULT_ADVICE;
        Map<String, String> byItem = EXERCISE_ADVICE.get(itemCode);
        if (byItem == null) return DEFAULT_ADVICE;
        // Try the actual grade, fallback to "不及格" for null/missing
        String advice = byItem.get(gradeLabel);
        if (advice == null) {
            advice = byItem.get("不及格");
        }
        return advice != null ? advice : DEFAULT_ADVICE;
    }

    private String getOverallGrade(double avgScore) {
        if (avgScore >= 85) return "优秀";
        if (avgScore >= 70) return "良好";
        if (avgScore >= 60) return "及格";
        return "不及格";
    }

    private String generateEvaluationText(String stuName, String term, double avgScore,
                                          int totalItems, int failCount,
                                          List<Map<String, Object>> weakItems,
                                          List<Map<String, Object>> excellentItems) {
        StringBuilder sb = new StringBuilder();
        sb.append(stuName).append("同学，").append(term).append("学期体测综合评价如下：");

        String grade = getOverallGrade(avgScore);
        switch (grade) {
            case "优秀":
                sb.append("总体评价「优秀」。你本学期体测平均分").append(avgScore).append("分，各项身体素质均衡发展，表现非常出色！");
                break;
            case "良好":
                sb.append("总体评价「良好」。你本学期体测平均分").append(avgScore).append("分，整体身体素质良好，部分项目仍有提升空间。");
                break;
            case "及格":
                sb.append("总体评价「及格」。你本学期体测平均分").append(avgScore).append("分，基本达到要求，但需要加强薄弱项目的训练。");
                break;
            default:
                sb.append("总体评价「不及格」。你本学期体测平均分").append(avgScore).append("分，需要重点关注并加强训练。");
                break;
        }

        sb.append("共参加").append(totalItems).append("个项目");

        if (failCount > 0) {
            sb.append("，其中").append(failCount).append("个项目未达标。");
            sb.append("薄弱项目：");
            for (int i = 0; i < weakItems.size(); i++) {
                Map<String, Object> w = weakItems.get(i);
                if (i > 0) sb.append("、");
                sb.append(w.get("item_name")).append("（").append(w.get("score")).append("分）");
            }
            sb.append("。");
        } else {
            sb.append("，所有项目全部达标！");
        }

        if (excellentItems.size() > 0) {
            sb.append("表现优秀的项目：");
            for (int i = 0; i < excellentItems.size(); i++) {
                Map<String, Object> e = excellentItems.get(i);
                if (i > 0) sb.append("、");
                sb.append(e.get("item_name"));
            }
            sb.append("，继续保持！");
        }

        return sb.toString();
    }

    private String generateOverallAdvice(double avgScore, int failCount,
                                         List<Map<String, Object>> weakItems) {
        List<String> tips = new ArrayList<>();

        if (failCount >= 3) {
            tips.add("建议制定系统的体能训练计划，每周至少锻炼3-5次，每次40-60分钟。");
            tips.add("建议咨询体育老师或专业教练，针对薄弱项目进行专项训练。");
        } else if (failCount >= 1) {
            tips.add("建议每周安排2-3次针对性训练，重点加强薄弱项目。");
            tips.add("保持规律作息，保证充足睡眠，合理膳食搭配。");
        }

        if (avgScore < 70) {
            tips.add("建议每天坚持锻炼至少30分钟，可以利用课余时间进行跑步、跳绳等有氧运动。");
        }

        tips.add("每次运动前做好热身（5-10分钟），运动后做好拉伸放松，避免运动损伤。");
        tips.add("建议每学期初制定锻炼目标，循序渐进地提升体能水平。");

        return String.join(" ", tips);
    }
}
