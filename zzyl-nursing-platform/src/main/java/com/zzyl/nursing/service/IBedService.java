package com.zzyl.nursing.service;

import java.util.List;
import com.zzyl.nursing.domain.Bed;
import com.zzyl.nursing.domain.BedAssignRecord;

/**
 * 床位管理
 */
public interface IBedService
{
    List<Bed> selectBedList(Bed query);

    List<Bed> selectFreeBeds();

    int insertBed(Bed bed);

    int updateBed(Bed bed);

    int deleteBedByIds(Long[] ids);

    void assign(Long bedId, Long elderId);

    void release(Long bedId);

    void markPending(Long bedId);

    List<BedAssignRecord> selectRecordList(BedAssignRecord query);
}
