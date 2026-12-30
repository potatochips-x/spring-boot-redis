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
import com.zzyl.nursing.domain.Elder;
import com.zzyl.nursing.domain.ElderFamily;
import com.zzyl.nursing.service.IElderService;

/**
 * 老人档案（信息 + 健康档案 + 家属）
 */
@RestController
@RequestMapping("/elder")
public class ElderController extends BaseController
{
    @Autowired
    private IElderService elderService;

    /** 老人列表 */
    @PreAuthorize("@ss.hasPermi('elder:info:list')")
    @GetMapping("/info/list")
    public TableDataInfo list(Elder elder)
    {
        startPage();
        List<Elder> list = elderService.selectElderList(elder);
        return getDataTable(list);
    }

    /** 老人详情 */
    @PreAuthorize("@ss.hasPermi('elder:info:query')")
    @GetMapping("/info/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(elderService.selectElderById(id));
    }

    /** 新增老人 */
    @PreAuthorize("@ss.hasPermi('elder:info:add')")
    @PostMapping("/info")
    public AjaxResult add(@RequestBody Elder elder)
    {
        return toAjax(elderService.insertElder(elder));
    }

    /** 修改老人 */
    @PreAuthorize("@ss.hasPermi('elder:info:edit')")
    @PutMapping("/info")
    public AjaxResult edit(@RequestBody Elder elder)
    {
        return toAjax(elderService.updateElder(elder));
    }

    /** 删除老人 */
    @PreAuthorize("@ss.hasPermi('elder:info:remove')")
    @DeleteMapping("/info/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(elderService.deleteElderByIds(ids));
    }

    /** 更新健康档案 */
    @PreAuthorize("@ss.hasPermi('elder:info:edit')")
    @PutMapping("/info/health")
    public AjaxResult updateHealth(@RequestBody Elder elder)
    {
        return toAjax(elderService.updateHealth(elder));
    }

    /** 家属列表 */
    @PreAuthorize("@ss.hasPermi('elder:info:query')")
    @GetMapping("/family/list")
    public AjaxResult familyList(@RequestParam Long elderId)
    {
        return success(elderService.selectFamilyByElderId(elderId));
    }

    /** 新增家属 */
    @PreAuthorize("@ss.hasPermi('elder:info:add')")
    @PostMapping("/family")
    public AjaxResult addFamily(@RequestBody ElderFamily family)
    {
        return toAjax(elderService.insertFamily(family));
    }

    /** 修改家属 */
    @PreAuthorize("@ss.hasPermi('elder:info:edit')")
    @PutMapping("/family")
    public AjaxResult editFamily(@RequestBody ElderFamily family)
    {
        return toAjax(elderService.updateFamily(family));
    }

    /** 删除家属 */
    @PreAuthorize("@ss.hasPermi('elder:info:remove')")
    @DeleteMapping("/family/{ids}")
    public AjaxResult removeFamily(@PathVariable Long[] ids)
    {
        return toAjax(elderService.deleteFamilyByIds(ids));
    }
}
