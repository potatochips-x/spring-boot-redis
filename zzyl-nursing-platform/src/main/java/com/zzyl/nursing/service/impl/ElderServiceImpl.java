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
import com.zzyl.nursing.domain.ElderFamily;
import com.zzyl.nursing.mapper.BedAssignRecordMapper;
import com.zzyl.nursing.mapper.BedMapper;
import com.zzyl.nursing.mapper.ElderFamilyMapper;
import com.zzyl.nursing.mapper.ElderMapper;
import com.zzyl.nursing.service.IElderService;

@Service
public class ElderServiceImpl implements IElderService
{
    @Autowired
    private ElderMapper elderMapper;
    @Autowired
    private ElderFamilyMapper familyMapper;
    @Autowired
    private BedMapper bedMapper;
    @Autowired
    private BedAssignRecordMapper recordMapper;

    @Override
    public List<Elder> selectElderList(Elder query)
    {
        return elderMapper.selectElderList(query);
    }

    @Override
    public Elder selectElderById(Long id)
    {
        return elderMapper.selectElderById(id);
    }

    /**
     * 新增老人：如果选了床位，同时完成床位绑定并记一条分配记录
     */
    @Override
    @Transactional
    public int insertElder(Elder elder)
    {
        if (elder.getStatus() == null)
        {
            elder.setStatus(elder.getBedId() == null ? 0 : 1);
        }
        if (elder.getBedId() != null)
        {
            Bed bed = requireFreeBed(elder.getBedId());
            if (elder.getCheckInDate() == null)
            {
                elder.setCheckInDate(DateUtils.getNowDate());
            }
            elder.setStatus(1);
        }
        elder.setCreateTime(DateUtils.getNowDate());
        int rows = elderMapper.insertElder(elder);
        if (elder.getBedId() != null)
        {
            bindBed(elder.getId(), elder.getBedId());
        }
        return rows;
    }

    /**
     * 修改老人：床位变化时先释放旧床、再占用新床
     */
    @Override
    @Transactional
    public int updateElder(Elder elder)
    {
        Elder old = elderMapper.selectElderById(elder.getId());
        if (old == null)
        {
            throw new ServiceException("老人档案不存在");
        }
        boolean bedChanged = !equals(old.getBedId(), elder.getBedId());
        if (bedChanged && old.getBedId() != null)
        {
            releaseBed(old.getBedId());
        }
        if (bedChanged && elder.getBedId() != null)
        {
            requireFreeBed(elder.getBedId());
            bindBed(elder.getId(), elder.getBedId());
            elder.setStatus(elder.getStatus() == null ? 1 : elder.getStatus());
            if (elder.getCheckInDate() == null)
            {
                elder.setCheckInDate(DateUtils.getNowDate());
            }
        }
        if (elder.getBedId() == null)
        {
            elder.setStatus(elder.getStatus() == null ? 0 : elder.getStatus());
        }
        elder.setUpdateTime(DateUtils.getNowDate());
        return elderMapper.updateElder(elder);
    }

    @Override
    @Transactional
    public int deleteElderByIds(Long[] ids)
    {
        for (Long id : ids)
        {
            Elder elder = elderMapper.selectElderById(id);
            if (elder != null && elder.getBedId() != null)
            {
                releaseBed(elder.getBedId());
            }
        }
        familyMapper.deleteFamilyByElderIds(ids);
        return elderMapper.deleteElderByIds(ids);
    }

    @Override
    public int updateHealth(Elder elder)
    {
        elder.setHealthTime(DateUtils.getNowDate());
        elder.setUpdateTime(DateUtils.getNowDate());
        return elderMapper.updateElderHealth(elder);
    }

    @Override
    public List<ElderFamily> selectFamilyByElderId(Long elderId)
    {
        return familyMapper.selectFamilyByElderId(elderId);
    }

    @Override
    public int insertFamily(ElderFamily family)
    {
        if (family.getVisitPermission() == null)
        {
            family.setVisitPermission(1);
        }
        if (family.getPushEnabled() == null)
        {
            family.setPushEnabled(1);
        }
        family.setCreateTime(DateUtils.getNowDate());
        return familyMapper.insertFamily(family);
    }

    @Override
    public int updateFamily(ElderFamily family)
    {
        family.setUpdateTime(DateUtils.getNowDate());
        return familyMapper.updateFamily(family);
    }

    @Override
    public int deleteFamilyByIds(Long[] ids)
    {
        return familyMapper.deleteFamilyByIds(ids);
    }

    private Bed requireFreeBed(Long bedId)
    {
        Bed bed = bedMapper.selectBedById(bedId);
        if (bed == null)
        {
            throw new ServiceException("床位不存在");
        }
        if (bed.getStatus() != null && bed.getStatus() != 0)
        {
            throw new ServiceException("床位【" + bed.getRoomNo() + "-" + bed.getBedNo() + "】已被占用");
        }
        return bed;
    }

    private void bindBed(Long elderId, Long bedId)
    {
        int rows = bedMapper.occupyBed(bedId, elderId);
        if (rows == 0)
        {
            throw new ServiceException("床位已被占用，请刷新后重试");
        }

        BedAssignRecord record = new BedAssignRecord();
        record.setBedId(bedId);
        record.setElderId(elderId);
        record.setAssignTime(DateUtils.getNowDate());
        record.setStatus(0);
        record.setRemark("档案分配床位");
        recordMapper.insertRecord(record);
    }

    private void releaseBed(Long bedId)
    {
        bedMapper.freeBed(bedId);
        recordMapper.closeRecordByBedId(bedId);
    }

    private boolean equals(Long a, Long b)
    {
        return a == null ? b == null : a.equals(b);
    }
}
