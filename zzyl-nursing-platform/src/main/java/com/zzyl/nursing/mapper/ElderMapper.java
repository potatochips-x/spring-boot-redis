package com.zzyl.nursing.mapper;

import java.util.List;
import com.zzyl.nursing.domain.Elder;

public interface ElderMapper
{
    List<Elder> selectElderList(Elder query);

    Elder selectElderById(Long id);

    int insertElder(Elder elder);

    int updateElder(Elder elder);

    int updateElderHealth(Elder elder);

    int deleteElderByIds(Long[] ids);
}
