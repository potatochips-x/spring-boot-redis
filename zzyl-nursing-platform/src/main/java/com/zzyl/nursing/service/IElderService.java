package com.zzyl.nursing.service;

import java.util.List;
import com.zzyl.nursing.domain.Elder;
import com.zzyl.nursing.domain.ElderFamily;

/**
 * 老人档案（含健康档案、家属）
 */
public interface IElderService
{
    List<Elder> selectElderList(Elder query);

    Elder selectElderById(Long id);

    int insertElder(Elder elder);

    int updateElder(Elder elder);

    int deleteElderByIds(Long[] ids);

    int updateHealth(Elder elder);

    List<ElderFamily> selectFamilyByElderId(Long elderId);

    int insertFamily(ElderFamily family);

    int updateFamily(ElderFamily family);

    int deleteFamilyByIds(Long[] ids);
}
