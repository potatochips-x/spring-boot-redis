package com.zzyl.nursing.controller;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.zzyl.common.core.controller.BaseController;
import com.zzyl.common.core.domain.AjaxResult;
import com.zzyl.common.core.page.TableDataInfo;
import com.zzyl.nursing.domain.Bed;
import com.zzyl.nursing.domain.BedAssignRecord;
import com.zzyl.nursing.service.IBedService;

/**
 * 床位管理
 */
@RestController
@RequestMapping("/elder/bed")
public class BedController extends BaseController
{
    @Autowired
    private IBedService bedService;

    /** 床位列表 */
    @PreAuthorize("@ss.hasPermi('elder:bed:list')")
    @GetMapping("/list")
    public TableDataInfo list(Bed bed)
    {
        startPage();
        List<Bed> list = bedService.selectBedList(bed);
        return getDataTable(list);
    }

    /** 空闲床位（下拉） */
    @PreAuthorize("@ss.hasPermi('elder:bed:list')")
    @GetMapping("/free")
    public AjaxResult free()
    {
        return success(bedService.selectFreeBeds());
    }

    /** 新增床位 */
    @PreAuthorize("@ss.hasPermi('elder:bed:add')")
    @PostMapping
    public AjaxResult add(@RequestBody Bed bed)
    {
        return toAjax(bedService.insertBed(bed));
    }

    /** 修改床位 */
    @PreAuthorize("@ss.hasPermi('elder:bed:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody Bed bed)
    {
        return toAjax(bedService.updateBed(bed));
    }

    /** 删除床位 */
    @PreAuthorize("@ss.hasPermi('elder:bed:remove')")
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(bedService.deleteBedByIds(ids));
    }

    /** 分配床位 */
    @PreAuthorize("@ss.hasPermi('elder:bed:edit')")
    @PostMapping("/assign")
    public AjaxResult assign(@RequestParam Long bedId, @RequestParam Long elderId)
    {
        bedService.assign(bedId, elderId);
        return success();
    }

    /** 释放床位（退住） */
    @PreAuthorize("@ss.hasPermi('elder:bed:edit')")
    @PostMapping("/release")
    public AjaxResult release(@RequestParam Long bedId)
    {
        bedService.release(bedId);
        return success();
    }

    /** 标记待退 */
    @PreAuthorize("@ss.hasPermi('elder:bed:edit')")
    @PostMapping("/pending")
    public AjaxResult pending(@RequestParam Long bedId)
    {
        bedService.markPending(bedId);
        return success();
    }

    /** 床位分配记录 */
    @PreAuthorize("@ss.hasPermi('elder:bed:query')")
    @GetMapping("/records")
    public TableDataInfo records(BedAssignRecord query)
    {
        startPage();
        return getDataTable(bedService.selectRecordList(query));
    }
}
