package com.mrtlptkn.demoapp01.step05.seed;

import com.mrtlptkn.demoapp01.step05.partition.OrderRangePartition;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.function.EntityResponse;

import java.util.Map;

@RestController
@RequestMapping("api/orderseed")
public class MockOrderController {

    private final MockOrderSeed orderSeed;
    private  final OrderRangePartition orderRangePartition;

    public MockOrderController(MockOrderSeed orderSeed, OrderRangePartition orderRangePartition){
        this.orderSeed = orderSeed;
        this.orderRangePartition = orderRangePartition;
    }

    @PostMapping("partitions")
    public ResponseEntity<Map<String, ExecutionContext>> partitions(){

        return new ResponseEntity<>(orderRangePartition.partition(10), HttpStatus.OK);

    }


    @PostMapping
    public String run(@RequestParam("count") int count){
       int results =   orderSeed.seed(count);
       return results > 0 ? "İşlem Yapıldı":"Başarız";
    }

}
