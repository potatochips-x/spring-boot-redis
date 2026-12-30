package com.zzyl.nursing.service.impl;

import java.util.List;
import com.zzyl.common.exception.ServiceException;
import com.zzyl.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import com.zzyl.nursing.mapper.NursingLevelMapper;
import com.zzyl.nursing.domain.NursingLevel;
import com.zzyl.nursing.service.INursingLevelService;

/**
 * 护理等级Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-11-17
 */
@Service
public class NursingLevelServiceImpl implements INursingLevelService 
{
    @Autowired
    private NursingLevelMapper nursingLevelMapper;
    @Autowired
    private RedisTemplate<Object, Object> redisTemplate;

    private static final String CACHE_KEY_PREFIX = "nursingLevel:all";

    /**
     * 查询护理等级
     * 
     * @param id 护理等级主键
     * @return 护理等级
     */
    @Override
    public NursingLevel selectNursingLevelById(Long id)
    {
        return nursingLevelMapper.selectNursingLevelById(id);
    }

    /**
     * 查询护理等级列表
     * 
     * @param nursingLevel 护理等级
     * @return 护理等级
     */
    @Override
    public List<NursingLevel> selectNursingLevelList(NursingLevel nursingLevel)
    {
        return nursingLevelMapper.selectNursingLevelList(nursingLevel);
    }

    /**
     * 新增护理等级
     * 
     * @param nursingLevel 护理等级
     * @return 结果
     */
    @Override
    public int insertNursingLevel(NursingLevel nursingLevel)
    {
        checkNameUnique(nursingLevel);
        nursingLevel.setCreateTime(DateUtils.getNowDate());
        int flag = nursingLevelMapper.insertNursingLevel(nursingLevel);
        // 删除缓存
        deleteCache();
        return flag;
    }

    /**
     * 修改护理等级
     * 
     * @param nursingLevel 护理等级
     * @return 结果
     */
    @Override
    public int updateNursingLevel(NursingLevel nursingLevel)
    {
        checkNameUnique(nursingLevel);
        nursingLevel.setUpdateTime(DateUtils.getNowDate());
        int flag = nursingLevelMapper.updateNursingLevel(nursingLevel);
        deleteCache();
        return flag;
    }

    /**
     * 校验等级名称唯一（表中 name 有唯一索引，这里提前拦截给出友好提示）
     */
    private void checkNameUnique(NursingLevel nursingLevel)
    {
        if (!StringUtils.hasText(nursingLevel.getName()))
        {
            return;
        }
        NursingLevel exist = nursingLevelMapper.checkNameUnique(nursingLevel.getName());
        if (exist != null && !exist.getId().equals(nursingLevel.getId()))
        {
            throw new ServiceException("护理等级名称【" + nursingLevel.getName() + "】已存在");
        }
    }

    /**
     * 批量删除护理等级
     * 
     * @param ids 需要删除的护理等级主键
     * @return 结果
     */
    @Override
    public int deleteNursingLevelByIds(Long[] ids)
    {
        int flag = nursingLevelMapper.deleteNursingLevelByIds(ids);
        deleteCache();
        return flag;
    }

    /**
     * 删除护理等级信息
     * 
     * @param id 护理等级主键
     * @return 结果
     */
    @Override
    public int deleteNursingLevelById(Long id)
    {
        int flag = nursingLevelMapper.deleteNursingLevelById(id);
        deleteCache();
        return flag;
    }

    /**
     * 查询所有护理等级（先查缓存，缓存没有则查库并回写）
     *
     * @return 护理等级集合
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<NursingLevel> listAll()
    {
        // 从缓存中获取
        List<NursingLevel> list = (List<NursingLevel>) redisTemplate.opsForValue().get(CACHE_KEY_PREFIX);
        // 缓存中有数据，直接返回
        if (list != null && !list.isEmpty())
        {
            return list;
        }
        // 缓存中没有数据，从数据库中查询
        list = nursingLevelMapper.listAll();
        // 将数据写入缓存
        redisTemplate.opsForValue().set(CACHE_KEY_PREFIX, list);
        return list;
    }

    /**
     * 删除护理等级列表缓存
     */
    private void deleteCache()
    {
        redisTemplate.delete(CACHE_KEY_PREFIX);
    }
}
