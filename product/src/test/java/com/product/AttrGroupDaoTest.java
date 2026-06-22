package com.product;

import com.product.dao.AttrGroupDao;
import com.product.vo.SkuItemVo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

@RunWith(SpringRunner.class)
@SpringBootTest
public class AttrGroupDaoTest {

    @Autowired
    private AttrGroupDao attrGroupDao;

    @Test
    public void testGetAttrGroupWithAttrsBySpuId() {
        Long spuId = 11L;       // 换成你数据库里存在的 SPU_ID
        Long catalogId = 225L;

        List<SkuItemVo.SpuItemAttrGroupVo> result = attrGroupDao.getAttrGroupWithAttrsBySpuId(spuId, catalogId);

        System.out.println("查到 " + result.size() + " 个属性分组：");
        result.forEach(group -> {
            System.out.println("【" + group.getGroupName() + "】");
            group.getAttrs().forEach(attr ->
                System.out.println("   " + attr.getAttrName() + " : " + attr.getAttrValue())
            );
        });
    }
}