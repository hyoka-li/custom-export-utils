package domain;

import annotation.ConditionColor;
import annotation.ExportField;
import enums.ConditionTypeEnum;
import enums.ExceptionTypeEnum;

import java.util.Date;

public class Student {
    @ExportField(headName = "姓名", sort = 1)
    private String name;
    @ExportField(headName = "年龄", sort = 2, columnWidth = 5, conditions = {
            @ConditionColor(value = "20", color = "#5F2DED", type = ConditionTypeEnum.LESS),
            @ConditionColor(value = "2", color = "#34E63C", type = ConditionTypeEnum.CONTAINS),
            @ConditionColor(value = "30", color = "#3EDCD6"),
            @ConditionColor(value = "40", color = "#F7EF24", type = ConditionTypeEnum.GREATER)
    })
    private int age;
    @ExportField(headName = "测试整数", sort = 7, columnWidth = 10)
    private int number;
    @ExportField(headName = "生日", sort = 3, columnWidth = 20)
    private Date birthday;
    @ExportField(headName = "测试时间1", sort = 8, dateFormat = "yyyy-MM-dd", columnWidth = 15)
    private Date testTime1;
    @ExportField(headName = "测试时间2", sort = 9, dateFormat = "yyyy-MM-dd HH:mm:ss.SSS", columnWidth = 20)
    private Date testTime2;
    @ExportField(headName = "测试时间3", sort = 10, dateFormat = "yyyy-MM-dd'T'HHmmss.SSS", columnWidth = 20)
    private Date testTime3;
    @ExportField(headName = "身高", sort = 4, columnWidth = 6)
    private double height;
    @ExportField(headName = "体重", sort = 5, numFormat = "0.0", columnWidth = 5)
    private double weight;
    @ExportField(headName = "性别", sort = 6, dictDesc = "1=男,2=女", columnWidth = 3)
    private int sex;
    @ExportField(headName = "枚举测试", sort = 11, columnWidth = 20, enumClass = ExceptionTypeEnum.class, enumMatchField = "code", enumDisplayField = "errorMsg")
    private int enumTest;
    // 不导出字段测试
    private String other;
    private String other2;
    private String other3;
    private String other4;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public Date getBirthday() {
        return birthday;
    }

    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public int getSex() {
        return sex;
    }

    public void setSex(int sex) {
        this.sex = sex;
    }

    public String getOther() {
        return other;
    }

    public void setOther(String other) {
        this.other = other;
    }

    public String getOther2() {
        return other2;
    }

    public void setOther2(String other2) {
        this.other2 = other2;
    }

    public String getOther3() {
        return other3;
    }

    public void setOther3(String other3) {
        this.other3 = other3;
    }

    public String getOther4() {
        return other4;
    }

    public void setOther4(String other4) {
        this.other4 = other4;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public Date getTestTime1() {
        return testTime1;
    }

    public void setTestTime1(Date testTime1) {
        this.testTime1 = testTime1;
    }

    public Date getTestTime2() {
        return testTime2;
    }

    public void setTestTime2(Date testTime2) {
        this.testTime2 = testTime2;
    }

    public Date getTestTime3() {
        return testTime3;
    }

    public void setTestTime3(Date testTime3) {
        this.testTime3 = testTime3;
    }

    public int getEnumTest() {
        return enumTest;
    }

    public void setEnumTest(int enumTest) {
        this.enumTest = enumTest;
    }
}
