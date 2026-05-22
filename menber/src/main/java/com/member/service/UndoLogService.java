package com.member.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.utils.PageUtils;
import com.member.entity.UndoLogEntity;

import java.util.Map;

/**
 * 
 *
 * @author LiXuan
 * @email niceseason@example.com
 * @date 2026-05-22 16:58:28
 */
public interface UndoLogService extends IService<UndoLogEntity> {

    PageUtils queryPage(Map<String, Object> params);
}

