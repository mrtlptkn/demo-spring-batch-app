package com.mrtlptkn.demoapp01.step05.seed;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/orderseed")
public class MockOrderController {

    private final MockOrderSeed orderSeed;

    public MockOrderController(MockOrderSeed orderSeed){
        this.orderSeed = orderSeed;
    }

    @PostMapping
    public String run(@RequestParam("count") int count){
       int results =   orderSeed.seed(count);
       return results > 0 ? "İşlem Yapıldı":"Başarız";
    }

}
