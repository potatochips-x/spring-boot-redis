package com.zzyl.nursing.mapper;

import java.util.List;
import com.zzyl.nursing.domain.ElderFamily;

public interface ElderFamilyMapper
{
    List<ElderFamily> selectFamilyByElderId(Long elderId);

    int insertFamily(ElderFamily family);

    int updateFamily(ElderFamily family);

    int deleteFamilyByIds(Long[] ids);

    int deleteFamilyByElderIds(Long[] elderIds);
}
