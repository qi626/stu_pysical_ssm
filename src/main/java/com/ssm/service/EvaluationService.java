package com.ssm.service;

import java.util.List;
import java.util.Map;

public interface EvaluationService {
    Map<String, Object> getWarningOverview(String testTerm, String className);

    List<Map<String, Object>> getFailingStudents(String testTerm, String className);

    List<Map<String, Object>> getStudentWeakItems(String stuNo, String testTerm);

    List<String> getStudentTerms(String stuNo);

    Map<String, Object> getPersonalEvaluation(String stuNo, String testTerm);
}
