package com.ssm.po;

public class ClassInfo {
    private Integer id;
    private String name;
    private String departmentName;
    private String gradeName;
    private Integer classOrder;
    private String createTime;

    // For tree display
    private Integer studentCount;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getGradeName() { return gradeName; }
    public void setGradeName(String gradeName) { this.gradeName = gradeName; }
    public Integer getClassOrder() { return classOrder; }
    public void setClassOrder(Integer classOrder) { this.classOrder = classOrder; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
    public Integer getStudentCount() { return studentCount; }
    public void setStudentCount(Integer studentCount) { this.studentCount = studentCount; }
}
