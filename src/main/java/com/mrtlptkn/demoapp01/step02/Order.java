package com.mrtlptkn.demoapp01.step02;

import java.math.BigDecimal;
import java.time.LocalDate;

// runDate Job çalıştırma tarihimiz.
// Veritabanı için bu nesneyi kullanacağız.
// Write işlemi yapılrken (Veritabanına yazarken Order formatına dönüşmüş olmak lazım.)

public record Order(Long order_id, String customer, BigDecimal amount, LocalDate orderDate, LocalDate runDate) {

    // veritabanından çekip yüklenen kayıutları okuyup 3.stepde archieve dosyasına ekleyeceğimiz için csv formatına veriyi çeviren bir method tanımı yapalım
    public String toCsv(){
        return  String.join(",",order_id.toString(),customer, amount.toPlainString(),orderDate.toString(),runDate.toString());
    }

}
