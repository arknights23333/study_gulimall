package com.product;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.product.entity.BrandEntity;
import com.product.service.BrandService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;


@RunWith(SpringRunner.class)
@SpringBootTest
public class ProductApplicationTests {

    @Autowired
    BrandService brandService;
    @Test
    public void contextLoads() {
//        BrandEntity b=new BrandEntity();
//        b.setBrandId(30L);
//        b.setDescript("华为啊啊啊！");
//        brandService.updateById(b);
//        System.out.println("成功!");
        List<BrandEntity> list = brandService.list(new QueryWrapper<BrandEntity>().eq("brand_id", 30L));
        list.forEach((item) -> {
            System.out.println(item);
        });

    }

}
