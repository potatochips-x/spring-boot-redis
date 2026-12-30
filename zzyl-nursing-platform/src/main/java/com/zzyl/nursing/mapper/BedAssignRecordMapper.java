package com.zzyl.nursing.mapper;

import java.util.List;
import com.zzyl.nursing.domain.BedAssignRecord;

public interface BedAssignRecordMapper
{
    List<BedAssignRecord> selectRecordList(BedAssignRecord query);

    int insertRecord(BedAssignRecord record);

    int closeRecordByBedId(Long bedId);
}
