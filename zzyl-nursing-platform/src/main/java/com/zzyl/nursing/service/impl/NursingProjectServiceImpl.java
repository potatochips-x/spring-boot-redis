package com.zzyl.nursing.service.impl;

import java.util.List;
import com.zzyl.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import com.zzyl.nursing.mapper.NursingProjectMapper;
import com.zzyl.nursing.domain.NursingProject;
import com.zzyl.nursing.service.INursingProjectService;

/**
 * 护理项目Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-11-11
 */
@Service
public class NursingProjectServiceImpl implements INursingProjectService 
{
    @Autowired
    private NursingProjectMapper nursingProjectMapper;

    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;

    /** 护理项目全量列表缓存 key */
    private static final String CACHE_KEY_PREFIX = "nursingProject:all";

    /**
     * 查询护理项目
     * 
     * @param id 护理项目主键
     * @return 护理项目
     */
    @Override
    public NursingProject selectNursingProjectById(Long id)
    {
        return nursingProjectMapper.selectNursingProjectById(id);
    }

    /**
     * 查询护理项目列表
     * 
     * @param nursingProject 护理项目
     * @return 护理项目
     */
    @Override
    public List<NursingProject> selectNursingProjectList(NursingProject nursingProject)
    {
        return nursingProjectMapper.selectNursingProjectList(nursingProject);
    }

    /**
     * 新增护理项目
     * 
     * @param nursingProject 护理项目
     * @return 结果
     */
    @Override
    public int insertNursingProject(NursingProject nursingProject)
    {
        nursingProject.setCreateTime(DateUtils.getNowDate());
        int flag = nursingProjectMapper.insertNursingProject(nursingProject);
        // 数据变更后删除缓存，下次查询重新加载
        deleteCache();
        return flag;
    }

    /**
     * 修改护理项目
     * 
     * @param nursingProject 护理项目
     * @return 结果
     */
    @Override
    public int updateNursingProject(NursingProject nursingProject)
    {
        nursingProject.setUpdateTime(DateUtils.getNowDate());
        int flag = nursingProjectMapper.updateNursingProject(nursingProject);
        deleteCache();
        return flag;
    }

    /**
     * 批量删除护理项目
     * 
     * @param ids 需要删除的护理项目主键
     * @return 结果
     */
    @Override
    public int deleteNursingProjectByIds(Long[] ids)
    {
        int flag = nursingProjectMapper.deleteNursingProjectByIds(ids);
        deleteCache();
        return flag;
    }

    /**
     * 删除护理项目信息
     * 
     * @param id 护理项目主键
     * @return 结果
     */
    @Override
    public int deleteNursingProjectById(Long id)
    {
        int flag = nursingProjectMapper.deleteNursingProjectById(id);
        deleteCache();
        return flag;
    }

    /**
     * 查询所有护理项目（先查缓存，缓存没有则查库并回写）
     *
     * @return 护理项目集合
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<NursingProject> listAll()
    {
        // 从缓存中获取
        List<NursingProject> list = (List<NursingProject>) redisTemplate.opsForValue().get(CACHE_KEY_PREFIX);
        if (list != null && !list.isEmpty())
        {
            return list;
        }
        // 缓存没有，查数据库
        list = nursingProjectMapper.listAll();
        // 写入缓存
        redisTemplate.opsForValue().set(CACHE_KEY_PREFIX, list);
        return list;
    }

    /**
     * 删除护理项目列表缓存
     */
    private void deleteCache()
    {
        redisTemplate.delete(CACHE_KEY_PREFIX);
    }
}
