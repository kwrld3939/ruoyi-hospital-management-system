package com.ruoyi.hospital.support;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.hospital.domain.HospitalDepartment;
import com.ruoyi.hospital.domain.ai.AiTriageResponse;
import com.ruoyi.hospital.domain.ai.AiTriageResponse.DepartmentRecommendation;

/**
 * 智能导诊规则引擎。
 *
 * <p>两件事：急危重症红旗症状的前置判断，以及大模型不可用时的关键词兜底。
 * 纯静态实现，不依赖 Spring，便于单独验证。</p>
 */
public final class TriageRuleEngine
{
    /** 命中即视为急危重症，不进入大模型 */
    private static final String[] RED_FLAGS = {
        "胸痛", "压榨", "呼吸困难", "喘不上气", "意识不清", "昏迷", "抽搐",
        "大出血", "呕血", "咯血", "晕厥", "休克", "剧烈头痛", "口角歪斜",
        "偏瘫", "言语不清", "高热惊厥"
    };

    /** 兜底规则：科室名称 → 关键词。顺序即同分时的优先级 */
    private static final Map<String, String[]> DEPARTMENT_KEYWORDS = new LinkedHashMap<>();

    /** 最多返回的推荐科室数 */
    private static final int MAX_RECOMMENDATIONS = 2;

    static
    {
        DEPARTMENT_KEYWORDS.put("发热门诊", new String[] { "发热", "发烧", "体温高", "低烧" });
        DEPARTMENT_KEYWORDS.put("急诊科", new String[] { "急诊", "外伤出血" });
        DEPARTMENT_KEYWORDS.put("儿科", new String[] { "孩子", "儿童", "小孩", "宝宝", "婴儿" });
        DEPARTMENT_KEYWORDS.put("心血管内科", new String[] { "胸闷", "心悸", "心慌", "高血压", "脉搏", "下肢水肿" });
        DEPARTMENT_KEYWORDS.put("呼吸内科", new String[] { "咳嗽", "咳痰", "气促", "气喘", "咽痛", "流涕", "鼻塞", "肺部" });
        DEPARTMENT_KEYWORDS.put("消化内科", new String[] { "腹痛", "腹胀", "反酸", "烧心", "腹泻", "便秘", "黑便", "恶心", "呕吐", "黄疸" });
        DEPARTMENT_KEYWORDS.put("神经内科", new String[] { "头痛", "头晕", "眩晕", "麻木", "手抖", "记忆减退" });
        DEPARTMENT_KEYWORDS.put("内分泌科", new String[] { "多饮", "多尿", "消瘦", "血糖", "甲状腺", "怕冷", "怕热" });
        DEPARTMENT_KEYWORDS.put("肾内科", new String[] { "浮肿", "泡沫尿", "尿少", "腰酸" });
        DEPARTMENT_KEYWORDS.put("血液科", new String[] { "贫血", "出血点", "淋巴结肿大", "瘀斑" });
        DEPARTMENT_KEYWORDS.put("风湿免疫科", new String[] { "关节痛", "晨僵", "口干", "眼干", "痛风" });
        DEPARTMENT_KEYWORDS.put("感染科", new String[] { "肝炎", "结核", "传染病接触" });
        DEPARTMENT_KEYWORDS.put("老年医学科", new String[] { "老年", "行动不便", "多种慢性病" });
        DEPARTMENT_KEYWORDS.put("普通外科", new String[] { "包块", "疝", "甲状腺结节", "乳腺", "阑尾" });
        DEPARTMENT_KEYWORDS.put("骨科", new String[] { "骨折", "腰痛", "扭伤", "颈肩痛", "外伤", "膝关节", "关节肿" });
        DEPARTMENT_KEYWORDS.put("神经外科", new String[] { "头部外伤", "头痛伴呕吐", "面肌抽搐" });
        DEPARTMENT_KEYWORDS.put("泌尿外科", new String[] { "尿频", "尿急", "尿痛", "结石", "排尿困难", "血尿" });
        DEPARTMENT_KEYWORDS.put("心胸外科", new String[] { "肺结节", "胸部外伤", "纵隔" });
        DEPARTMENT_KEYWORDS.put("血管外科", new String[] { "静脉曲张", "下肢发凉", "动脉硬化", "下肢肿胀" });
        DEPARTMENT_KEYWORDS.put("肛肠科", new String[] { "痔", "便血", "肛门", "肛周" });
        DEPARTMENT_KEYWORDS.put("烧伤整形科", new String[] { "烧伤", "烫伤", "瘢痕", "创面" });
        DEPARTMENT_KEYWORDS.put("疼痛科", new String[] { "慢性疼痛", "带状疱疹", "神经痛" });
        DEPARTMENT_KEYWORDS.put("妇科", new String[] { "月经", "白带", "下腹痛", "更年期", "阴道" });
        DEPARTMENT_KEYWORDS.put("产科", new String[] { "怀孕", "孕检", "妊娠", "胎动", "产检" });
        DEPARTMENT_KEYWORDS.put("生殖医学科", new String[] { "不孕", "不育", "备孕" });
        DEPARTMENT_KEYWORDS.put("眼科", new String[] { "视力", "眼红", "眼痛", "流泪", "异物感", "眼花" });
        DEPARTMENT_KEYWORDS.put("耳鼻咽喉科", new String[] { "耳鸣", "听力", "打鼾", "声音嘶哑", "耳痛" });
        DEPARTMENT_KEYWORDS.put("口腔科", new String[] { "牙痛", "牙龈", "口腔溃疡", "拔牙", "龋齿" });
        DEPARTMENT_KEYWORDS.put("皮肤科", new String[] { "皮疹", "瘙痒", "脱发", "痤疮", "湿疹", "荨麻疹", "斑" });
        DEPARTMENT_KEYWORDS.put("医疗美容科", new String[] { "美容", "除皱" });
        DEPARTMENT_KEYWORDS.put("中医科", new String[] { "调理", "针灸", "推拿", "中药" });
        DEPARTMENT_KEYWORDS.put("康复医学科", new String[] { "康复", "术后恢复", "理疗" });
        DEPARTMENT_KEYWORDS.put("精神心理科", new String[] { "失眠", "焦虑", "抑郁", "情绪", "心理" });
        DEPARTMENT_KEYWORDS.put("临床营养科", new String[] { "营养", "减肥", "体重" });
        DEPARTMENT_KEYWORDS.put("健康管理中心", new String[] { "体检", "健康证" });
    }

    private TriageRuleEngine()
    {
    }

    /**
     * 是否命中急危重症红旗症状。
     */
    public static boolean isEmergency(String chiefComplaint)
    {
        if (StringUtils.isBlank(chiefComplaint))
        {
            return false;
        }
        for (String flag : RED_FLAGS)
        {
            if (chiefComplaint.contains(flag))
            {
                return true;
            }
        }
        return false;
    }

    /**
     * 急危重症结果：直接推荐急诊科，不调用大模型。
     */
    public static AiTriageResponse emergency(List<HospitalDepartment> departments)
    {
        AiTriageResponse response = baseResponse();
        response.setEmergency(Boolean.TRUE);
        response.setEmergencyAdvice("疑似急危重症，请立即前往急诊科就诊，必要时拨打120。");

        List<DepartmentRecommendation> recommendations = new ArrayList<>();
        HospitalDepartment emergencyDept = findByNameContains(departments, "急诊");
        if (emergencyDept != null)
        {
            DepartmentRecommendation item = new DepartmentRecommendation();
            item.setDepartmentId(emergencyDept.getDepartmentId());
            item.setDepartmentName(emergencyDept.getDepartmentName());
            item.setReason("命中急危重症红旗症状，优先急诊处理");
            recommendations.add(item);
        }
        response.setDepartments(recommendations);
        return response;
    }

    /**
     * 关键词兜底：大模型不可用、超时、输出非法时使用。
     */
    public static AiTriageResponse fallback(String chiefComplaint, List<HospitalDepartment> departments)
    {
        String text = chiefComplaint == null ? "" : chiefComplaint;
        List<MatchedRule> matchedRules = new ArrayList<>();

        for (Map.Entry<String, String[]> entry : DEPARTMENT_KEYWORDS.entrySet())
        {
            List<String> matchedKeywords = new ArrayList<>();
            for (String keyword : entry.getValue())
            {
                if (text.contains(keyword))
                {
                    matchedKeywords.add(keyword);
                }
            }
            if (!matchedKeywords.isEmpty())
            {
                matchedRules.add(new MatchedRule(entry.getKey(), matchedKeywords));
            }
        }
        // 命中关键词多的优先；同分保持规则表顺序（List.sort 为稳定排序）
        matchedRules.sort((left, right) -> right.keywords.size() - left.keywords.size());

        List<DepartmentRecommendation> recommendations = new ArrayList<>();
        for (MatchedRule rule : matchedRules)
        {
            if (recommendations.size() >= MAX_RECOMMENDATIONS)
            {
                break;
            }
            HospitalDepartment department = findByName(departments, rule.departmentName);
            if (department == null)
            {
                continue;
            }
            DepartmentRecommendation item = new DepartmentRecommendation();
            item.setDepartmentId(department.getDepartmentId());
            item.setDepartmentName(department.getDepartmentName());
            item.setReason("关键词匹配：" + String.join("、", rule.keywords));
            recommendations.add(item);
        }

        AiTriageResponse response = baseResponse();
        response.setDepartments(recommendations);
        response.setFallbackUsed(Boolean.TRUE);
        if (recommendations.isEmpty())
        {
            response.setEmergencyAdvice("未匹配到合适科室，建议现场分诊。");
        }
        return response;
    }

    private static AiTriageResponse baseResponse()
    {
        AiTriageResponse response = new AiTriageResponse();
        response.setEmergency(Boolean.FALSE);
        response.setFallbackUsed(Boolean.FALSE);
        response.setRiskWarning(AiTriageResponse.DEFAULT_RISK_WARNING);
        response.setFollowUpQuestions(new ArrayList<>());
        response.setDepartments(new ArrayList<>());
        return response;
    }

    private static HospitalDepartment findByName(List<HospitalDepartment> departments, String name)
    {
        if (departments == null || StringUtils.isBlank(name))
        {
            return null;
        }
        for (HospitalDepartment department : departments)
        {
            if (name.equals(StringUtils.trim(department.getDepartmentName())))
            {
                return department;
            }
        }
        for (HospitalDepartment department : departments)
        {
            String departmentName = StringUtils.trim(department.getDepartmentName());
            if (departmentName != null && departmentName.contains(name))
            {
                return department;
            }
        }
        return null;
    }

    private static HospitalDepartment findByNameContains(List<HospitalDepartment> departments, String keyword)
    {
        if (departments == null)
        {
            return null;
        }
        for (HospitalDepartment department : departments)
        {
            String departmentName = StringUtils.trim(department.getDepartmentName());
            if (departmentName != null && departmentName.contains(keyword))
            {
                return department;
            }
        }
        return null;
    }

    /** 规则命中结果：科室名称 + 命中的关键词 */
    private static final class MatchedRule
    {
        private final String departmentName;

        private final List<String> keywords;

        private MatchedRule(String departmentName, List<String> keywords)
        {
            this.departmentName = departmentName;
            this.keywords = keywords;
        }
    }
}
