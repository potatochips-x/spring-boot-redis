package com.zzyl.nursing.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.zzyl.nursing.domain.Bed;

public interface BedMapper
{
    List<Bed> selectBedList(Bed query);

    List<Bed> selectFreeBeds();

    Bed selectBedById(Long id);

    int insertBed(Bed bed);

    int updateBed(Bed bed);

    /** 占用床位（仅空闲可占） */
    int occupyBed(@Param("bedId") Long bedId, @Param("elderId") Long elderId);

    /** 释放床位 */
    int freeBed(Long bedId);

    /** 标记待退 */
    int markPending(Long bedId);

    int deleteBedByIds(Long[] ids);
}
