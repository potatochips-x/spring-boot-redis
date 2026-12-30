package com.zzyl.nursing.service.impl;

import java.util.List;
import com.zzyl.common.exception.ServiceException;
import com.zzyl.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.zzyl.nursing.domain.Bed;
import com.zzyl.nursing.domain.BedAssignRecord;
import com.zzyl.nursing.domain.Elder;
import com.zzyl.nursing.mapper.BedAssignRecordMapper;
import com.zzyl.nursing.mapper.BedMapper;
import com.zzyl.nursing.mapper.ElderMapper;
import com.zzyl.nursing.service.IBedService;

@Service
public class BedServiceImpl implements IBedService
{
    @Autowired
    private BedMapper bedMapper;
    @Autowired
    private ElderMapper elderMapper;
    @Autowired
    private BedAssignRecordMapper recordMapper;

    @Override
    public List<Bed> selectBedList(Bed query)
    {
        return bedMapper.selectBedList(query);
    }

    @Override
    public List<Bed> selectFreeBeds()
    {
        return bedMapper.selectFreeBeds();
    }

    @Override
    public int insertBed(Bed bed)
    {
        bed.setStatus(0);
        bed.setElderId(null);
        bed.setCreateTime(DateUtils.getNowDate());
        return bedMapper.insertBed(bed);
    }

    @Override
    public int updateBed(Bed bed)
    {
        bed.setUpdateTime(DateUtils.getNowDate());
        return bedMapper.updateBed(bed);
    }

    @Override
    public int deleteBedByIds(Long[] ids)
    {
        for (Long id : ids)
        {
            Bed bed = bedMapper.selectBedById(id);
            if (bed != null && bed.getStatus() != null && bed.getStatus() != 0)
            {
                throw new ServiceException("床位【" + bed.getRoomNo() + "-" + bed.getBedNo() + "】使用中，不能删除");
            }
        }
        return bedMapper.deleteBedByIds(ids);
    }

    /**
     * 给老人分配床位
     */
    @Override
    @Transactional
    public void assign(Long bedId, Long elderId)
    {
        Bed bed = bedMapper.selectBedById(bedId);
        if (bed == null)
        {
            throw new ServiceException("床位不存在");
        }
        if (bed.getStatus() == null || bed.getStatus() != 0)
        {
            throw new ServiceException("该床位不是空闲状态，不能分配");
        }
        Elder elder = elderMapper.selectElderById(elderId);
        if (elder == null)
        {
            throw new ServiceException("老人档案不存在");
        }
        if (elder.getBedId() != null)
        {
            throw new ServiceException("该老人已绑定床位，请先释放");
        }
        int rows = bedMapper.occupyBed(bedId, elderId);
        if (rows == 0)
        {
            throw new ServiceException("床位刚刚被占用，请刷新后重试");
        }

        Elder update = new Elder();
        update.setId(elderId);
        update.setBedId(bedId);
        update.setStatus(1);
        update.setCheckInDate(DateUtils.getNowDate());
        update.setUpdateTime(DateUtils.getNowDate());
        elderMapper.updateElder(update);

        BedAssignRecord record = new BedAssignRecord();
        record.setBedId(bedId);
        record.setElderId(elderId);
        record.setAssignTime(DateUtils.getNowDate());
        record.setStatus(0);
        record.setRemark("床位管理分配");
        recordMapper.insertRecord(record);
    }

    /**
     * 释放床位（退住）
     */
    @Override
    @Transactional
    public void release(Long bedId)
    {
        Bed bed = bedMapper.selectBedById(bedId);
        if (bed == null)
        {
            throw new ServiceException("床位不存在");
        }
        if (bed.getStatus() == null || bed.getStatus() == 0)
        {
            throw new ServiceException("该床位本来就是空闲状态");
        }
        Long elderId = bed.getElderId();
        bedMapper.freeBed(bedId);
        recordMapper.closeRecordByBedId(bedId);

        if (elderId != null)
        {
            Elder update = new Elder();
            update.setId(elderId);
            update.setBedId(null);
            update.setStatus(3);
            update.setUpdateTime(DateUtils.getNowDate());
            elderMapper.updateElder(update);
        }
    }

    @Override
    public void markPending(Long bedId)
    {
        Bed bed = bedMapper.selectBedById(bedId);
        if (bed == null)
        {
            throw new ServiceException("床位不存在");
        }
        if (bedMapper.markPending(bedId) == 0)
        {
            throw new ServiceException("只有入住中的床位才能标记为待退");
        }
        if (bed.getElderId() != null)
        {
            Elder update = new Elder();
            update.setId(bed.getElderId());
            update.setStatus(2);
            update.setUpdateTime(DateUtils.getNowDate());
            elderMapper.updateElder(update);
        }
    }

    @Override
    public List<BedAssignRecord> selectRecordList(BedAssignRecord query)
    {
        return recordMapper.selectRecordList(query);
    }
}
