package com.mrtlptkn.demoapp01.step02;

// csv filedaki verileri okuyup attığımız nesne

record RawOrder(String order_id, String customer, String amount, String orderDate) {
    public String toCsv(){
        return  String.join(",",order_id,customer,amount,orderDate);
    }
}
