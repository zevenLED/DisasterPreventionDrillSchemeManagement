package com.ruoyi.system.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.mapper.SysRoleMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.ruoyi.common.utils.PageUtils.startPage;

@RestController
@RequestMapping("/system/sys")
public class sysRole extends BaseController {
    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysUserMapper userMapper;

    @GetMapping("/getRoleID")
    public String getRoleID()
    {
        String roleID = "";
        String ID = SecurityUtils.getUserId().toString();
        long lID = Long.parseLong(ID);
        List<Long> longs = roleMapper.selectRoleListByUserId(lID);
        roleID = longs.get(0).toString();
        return roleID;
    }

    @GetMapping("/userCount")
    public Integer userCount()
    {
        return userMapper.userCount();
    }

    @GetMapping("/userListByPost")
    public TableDataInfo list(SysUser sysUser)
    {
        startPage();
        List<SysUser> list = userMapper.selectUserListByPost(sysUser);
        return getDataTable(list);
    }
}
