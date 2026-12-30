package com.zzyl.nursing.mapper;

import java.util.List;
import com.zzyl.nursing.domain.NursingPlanProject;

/**
 * 护理计划-护理项目关联Mapper接口
 * 
 * @author ruoyi
 * @date 2026-11-16
 */
public interface NursingPlanProjectMapper 
{
    /**
     * 根据护理计划ID查询关联项目
     * 
     * @param planId 护理计划ID
     * @return 关联项目集合
     */
    public List<NursingPlanProject> selectNursingPlanProjectByPlanId(Long planId);

    /**
     * 新增关联项目
     * 
     * @param nursingPlanProject 关联项目
     * @return 结果
     */
    public int insertNursingPlanProject(NursingPlanProject nursingPlanProject);

    /**
     * 根据护理计划ID删除关联项目
     * 
     * @param planId 护理计划ID
     * @return 结果
     */
    public int deleteNursingPlanProjectByPlanId(Long planId);

    /**
     * 批量根据护理计划ID删除关联项目
     * 
     * @param planIds 护理计划ID数组
     * @return 结果
     */
    public int deleteNursingPlanProjectByPlanIds(Long[] planIds);
}
