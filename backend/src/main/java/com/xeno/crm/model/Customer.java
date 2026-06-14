package com.xeno.crm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @Column(name = "user_id")
    private Integer userId;

    private String name;
    private Integer age;
    private String gender;
    private String phone;

    @Column(name = "height_cm")
    private Integer heightCm;

    @Column(name = "weight_kg")
    private Integer weightKg;

    @Column(name = "chest_cm")
    private Integer chestCm;

    @Column(name = "waist_cm")
    private Integer waistCm;

    @Column(name = "hip_cm")
    private Integer hipCm;

    @Column(name = "shoulder_width_cm")
    private Integer shoulderWidthCm;

    @Column(name = "arm_length_cm")
    private Integer armLengthCm;

    @Column(name = "leg_length_cm")
    private Integer legLengthCm;

    @Column(name = "activity_level")
    private String activityLevel;

    @Column(name = "style_preference")
    private String stylePreference;

    @Column(name = "color_preference")
    private String colorPreference;

    @Column(name = "recommended_size")
    private String recommendedSize;

    @Column(name = "recommended_style")
    private String recommendedStyle;

    public Customer() {}

    // Getters and Setters
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Integer getHeightCm() { return heightCm; }
    public void setHeightCm(Integer heightCm) { this.heightCm = heightCm; }

    public Integer getWeightKg() { return weightKg; }
    public void setWeightKg(Integer weightKg) { this.weightKg = weightKg; }

    public Integer getChestCm() { return chestCm; }
    public void setChestCm(Integer chestCm) { this.chestCm = chestCm; }

    public Integer getWaistCm() { return waistCm; }
    public void setWaistCm(Integer waistCm) { this.waistCm = waistCm; }

    public Integer getHipCm() { return hipCm; }
    public void setHipCm(Integer hipCm) { this.hipCm = hipCm; }

    public Integer getShoulderWidthCm() { return shoulderWidthCm; }
    public void setShoulderWidthCm(Integer shoulderWidthCm) { this.shoulderWidthCm = shoulderWidthCm; }

    public Integer getArmLengthCm() { return armLengthCm; }
    public void setArmLengthCm(Integer armLengthCm) { this.armLengthCm = armLengthCm; }

    public Integer getLegLengthCm() { return legLengthCm; }
    public void setLegLengthCm(Integer legLengthCm) { this.legLengthCm = legLengthCm; }

    public String getActivityLevel() { return activityLevel; }
    public void setActivityLevel(String activityLevel) { this.activityLevel = activityLevel; }

    public String getStylePreference() { return stylePreference; }
    public void setStylePreference(String stylePreference) { this.stylePreference = stylePreference; }

    public String getColorPreference() { return colorPreference; }
    public void setColorPreference(String colorPreference) { this.colorPreference = colorPreference; }

    public String getRecommendedSize() { return recommendedSize; }
    public void setRecommendedSize(String recommendedSize) { this.recommendedSize = recommendedSize; }

    public String getRecommendedStyle() { return recommendedStyle; }
    public void setRecommendedStyle(String recommendedStyle) { this.recommendedStyle = recommendedStyle; }
}
