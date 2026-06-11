package com.product;

import com.product.entity.CategoryEntity;
import com.product.service.CategoryService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Arrays;


@RunWith(SpringRunner.class)
@SpringBootTest
public class CategoryServiceTest {

    private static final Logger log = LoggerFactory.getLogger(CategoryServiceTest.class);

    @Autowired
    CategoryService categoryService;

    /**
     * 测试 findCategortyPath：
     * 假设数据库中有分类层级：1 → 225 → 226
     * catId=226 应该返回 [1, 225, 226]
     */
    @Test
    public void testFindCategortyPath() {
        // 先查一下库里有哪些数据，选一个三级分类来测
        CategoryEntity cat = categoryService.getById(226L);
        if (cat == null) {
            log.warn("库里没有 catId=226，请换成你库里实际存在的分类ID");
            return;
        }

        log.info("被测分类: name={}, catId={}, parentCid={}", cat.getName(), cat.getCatId(), cat.getParentCid());

        Long[] path = categoryService.findCategortyPath(226L);

        log.info("完整路径: {}", Arrays.toString(path));

        // 验证返回的数组不为空
        assert path != null : "路径不应该为 null";
        assert path.length >= 1 : "路径至少包含自身";
        assert path[path.length - 1].equals(226L) : "路径最后一个元素应该是自身 catId";

        // 打印每一级的名字
        for (int i = 0; i < path.length; i++) {
            CategoryEntity c = categoryService.getById(path[i]);
            log.debug("  [{}] catId={} → {}", i, path[i], c.getName());
        }
    }

    /**
     * 测试一级分类（没有父级）
     */
    @Test
    public void testFindCategortyPath_TopLevel() {
        // 先查一个 parentCid=0 的分类
        CategoryEntity top = categoryService.list().stream()
                .filter(c -> c.getParentCid() == 0)
                .findFirst()
                .orElse(null);

        if (top == null) {
            log.warn("库里没有一级分类");
            return;
        }

        log.info("被测一级分类: name={}, catId={}", top.getName(), top.getCatId());

        Long[] path = categoryService.findCategortyPath(top.getCatId());

        log.info("完整路径: {}", Arrays.toString(path));

        // 一级分类路径应该只有自己
        assert path.length == 1 : "一级分类的路径长度应该为1";
        assert path[0].equals(top.getCatId()) : "路径元素应该是自身";
    }
}
