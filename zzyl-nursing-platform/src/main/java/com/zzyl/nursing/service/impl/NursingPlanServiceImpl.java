package com.zzyl.nursing.service.impl;

import java.util.List;
import com.zzyl.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.zzyl.nursing.mapper.NursingPlanMapper;
import com.zzyl.nursing.mapper.NursingPlanProjectMapper;
import com.zzyl.nursing.domain.NursingPlan;
import com.zzyl.nursing.domain.NursingPlanProject;
import com.zzyl.nursing.service.INursingPlanService;

/**
 * 护理计划Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-11-13
 */
@Service
public class NursingPlanServiceImpl implements INursingPlanService 
{
    @Autowired
    private NursingPlanMapper nursingPlanMapper;

    @Autowired
    private NursingPlanProjectMapper nursingPlanProjectMapper;

    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;

    /** 护理计划全量列表缓存 key */
    private static final String CACHE_KEY_PREFIX = "nursingPlan:all";

    /**
     * 查询护理计划
     * 
     * @param id 护理计划主键
     * @return 护理计划
     */
    @Override
    public NursingPlan selectNursingPlanById(Long id)
    {
        NursingPlan nursingPlan = nursingPlanMapper.selectNursingPlanById(id);
        if (nursingPlan != null)
        {
            nursingPlan.setProjectPlans(nursingPlanProjectMapper.selectNursingPlanProjectByPlanId(id));
        }
        return nursingPlan;
    }

    /**
     * 查询护理计划列表
     * 
     * @param nursingPlan 护理计划
     * @return 护理计划
     */
    @Override
    public List<NursingPlan> selectNursingPlanList(NursingPlan nursingPlan)
    {
        return nursingPlanMapper.selectNursingPlanList(nursingPlan);
    }

    /**
     * 新增护理计划
     * 
     * @param nursingPlan 护理计划
     * @return 结果
     */
    @Override
    @Transactional
    public int insertNursingPlan(NursingPlan nursingPlan)
    {
        nursingPlan.setCreateTime(DateUtils.getNowDate());
        int rows = nursingPlanMapper.insertNursingPlan(nursingPlan);
        insertNursingPlanProject(nursingPlan);
        // 数据变更后删除缓存
        deleteCache();
        return rows;
    }

    /**
     * 修改护理计划
     * 
     * @param nursingPlan 护理计划
     * @return 结果
     */
    @Override
    @Transactional
    public int updateNursingPlan(NursingPlan nursingPlan)
    {
        nursingPlan.setUpdateTime(DateUtils.getNowDate());
        int rows = nursingPlanMapper.updateNursingPlan(nursingPlan);
        nursingPlanProjectMapper.deleteNursingPlanProjectByPlanId(nursingPlan.getId());
        insertNursingPlanProject(nursingPlan);
        deleteCache();
        return rows;
    }

    /**
     * 批量删除护理计划
     * 
     * @param ids 需要删除的护理计划主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteNursingPlanByIds(Long[] ids)
    {
        nursingPlanProjectMapper.deleteNursingPlanProjectByPlanIds(ids);
        int rows = nursingPlanMapper.deleteNursingPlanByIds(ids);
        deleteCache();
        return rows;
    }

    /**
     * 删除护理计划信息
     * 
     * @param id 护理计划主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteNursingPlanById(Long id)
    {
        nursingPlanProjectMapper.deleteNursingPlanProjectByPlanId(id);
        int rows = nursingPlanMapper.deleteNursingPlanById(id);
        deleteCache();
        return rows;
    }

    /**
     * 查询所有护理计划（先查缓存，缓存没有则查库并回写）
     *
     * @return 护理计划集合
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<NursingPlan> listAll()
    {
        // 从缓存中获取
        List<NursingPlan> list = (List<NursingPlan>) redisTemplate.opsForValue().get(CACHE_KEY_PREFIX);
        if (list != null && !list.isEmpty())
        {
            return list;
        }
        // 缓存没有，查数据库
        list = nursingPlanMapper.listAll();
        // 写入缓存
        redisTemplate.opsForValue().set(CACHE_KEY_PREFIX, list);
        return list;
    }

    /**
     * 删除护理计划列表缓存
     */
    private void deleteCache()
    {
        redisTemplate.delete(CACHE_KEY_PREFIX);
    }

    /**
     * 新增护理计划-护理项目关联
     */
    private void insertNursingPlanProject(NursingPlan nursingPlan)
    {
        List<NursingPlanProject> projectPlans = nursingPlan.getProjectPlans();
        if (projectPlans != null && !projectPlans.isEmpty())
        {
            for (NursingPlanProject item : projectPlans)
            {
                item.setPlanId(nursingPlan.getId());
                nursingPlanProjectMapper.insertNursingPlanProject(item);
            }
        }
    }
}
